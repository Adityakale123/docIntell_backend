package com.docIntell.backend.service;

import com.docIntell.backend.config.AppProperties;
import com.docIntell.backend.dto.*;
import com.docIntell.backend.entity.Conversations;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.repository.ConversationRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class RagService {
    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final VectorStore vectorStore;
    private final AppProperties appProperties;
    private final ChatClient chatClient;
    private final ConversationRepository conversationRepository;

    public SearchResultDto searchSimilarChunks(SearchRequestDto request, User user) {

        List<Document>matchedDocs=retriveRelevantDocuments(
                request.getQuery(),
                request.getDocumentId(),
                request.getTopK(),
                request.getSimilaritySearch(),
                user
        );
        List<CitationDto> citations = matchedDocs.stream()
                .map(this::mapToCitation)
                .toList();


        return SearchResultDto.builder()
                .query(request.getQuery())
                .totalMatches(citations.size())
                .matches(citations)
                .build();
    }

    private CitationDto mapToCitation(Document document) {

        Map<String,Object> meta = document.getMetadata();
        UUID docId = null;
        if(meta.get("documentId")!=null){
            try {
                docId = UUID.fromString(meta.get("documentId").toString());
            }catch (Exception ignore){

            }
        }

        Integer chunkIndex = null;
        if(meta.get("chunkIndex") instanceof Number n){
            chunkIndex = n.intValue();
        }

        Integer pageNumber = null;
        if(meta.get("pageNumber") instanceof Number n){
            pageNumber = n.intValue();
        }else  if(meta.get("pageNumber") instanceof Number n){
            pageNumber = n.intValue();
        }

        Double score = null;
        if(meta.get("score") instanceof Number n){
            score = 1.0-n.doubleValue();
        }


        return CitationDto.builder()
                .documentid(docId)
                .fileName(meta.get("fileName")!=null?meta.get("fileName").toString():"Unknown")
                .chunkIndex(chunkIndex)
                .pageNumber(pageNumber)
                .snippet(document.getText())
                .similarityScore(score)
                .metadata(meta)
                .build();
    }

    private List<Document> retriveRelevantDocuments(@NotBlank(message = "Query cannot be blank") String query, UUID documentId, Integer topK, Double similaritySearch,User user) {

        int effectiveTopK = (topK != null && topK > 0) ? topK : appProperties.getRag().getTopK();
        double effectiveSimilarity = (similaritySearch != null) ? similaritySearch : appProperties.getRag().getSimilarityThreshold();

        SearchRequest.Builder searchRequestBuilder=SearchRequest
                .builder()
                .query(query)
                .topK(effectiveTopK);

        if(effectiveSimilarity>0.0){
            searchRequestBuilder.similarityThreshold(effectiveSimilarity);
        }

        FilterExpressionBuilder b= new FilterExpressionBuilder();
        Filter.Expression filterExpression;
        if(documentId!=null){

            filterExpression =
                    b.and(
                            b.eq("userId", user.getId().toString()),
                            b.eq("documentId", documentId.toString())

                    ).build();
            searchRequestBuilder.filterExpression(b.eq("documentId",documentId.toString()).build());
        }else {
            filterExpression = b.eq("userId", user.getId().toString()).build();

        }

        searchRequestBuilder.filterExpression(filterExpression);

        try {
            List<Document> documents = vectorStore.similaritySearch(searchRequestBuilder.build());
            log.info("Retrieved {} documents for query: {}", documents.size(), query);
            return documents;
        } catch (Exception e) {
            log.error("Similarity search failed for query: '{}'", query, e);
            return Collections.emptyList();
        }

    }

    public ChatResponseDto askQuestion(ChatRequestDto request,User user) {

        long startTime = System.currentTimeMillis();

        String conversationId = request.getConversationId()!=null?request.getConversationId():UUID.randomUUID().toString();

        ensureConversationExists(conversationId,user,request.getQuestion());

        log.info("Processing query: '{}' for documentId: {}", request.getQuestion(), request.getDocumentId());

        List<Document> similarDocuments=this.retriveRelevantDocuments(
                request.getQuestion(),
                request.getDocumentId(),
                request.getTopK(),
                request.getMinSimilarityScore(),
                user
        );

        List<CitationDto> citationsDto = similarDocuments.stream()
                .map(this::mapToCitation)
                .toList();

        String contextText = buildContextString(similarDocuments);

       // String prompt = buildPrompt(request.getQuestion(),contextText);

        String answer = this.chatClient.prompt()
                .system(system->system.param("doc_context",contextText))
                .user(request.getQuestion())
                .advisors(a->a.param(ChatMemory.CONVERSATION_ID,request.getConversationId()))
                .call()
                .content();
        long responseTime = System.currentTimeMillis() - startTime;
        log.info("Query processed in {} ms. Answer: {}", responseTime, answer);

        return ChatResponseDto.builder()
                .answer(answer)
                .conversationId(request.getConversationId()!=null?request.getConversationId():UUID.randomUUID().toString())
                .citations(citationsDto)
                .responseTimeMs(responseTime)
                .build();

    }

    private void ensureConversationExists(String conversationId, User user, @NotBlank(message = "Question cannot be blank") String question) {

        conversationRepository.findByIdAndUser(conversationId, user)
                .orElseGet(() -> {
                    log.info("Conversation {} not found for user {}, creating new conversation.", conversationId, user.getUsername());
                    return conversationRepository.save(
                            Conversations.builder()
                                    .id(conversationId)
                                    .title(question.length() > 50 ? question.substring(0, 47) + "....." : question)
                                    .user(user)
                                    .createdAt(java.time.LocalDateTime.now())
                                    .updatedAt(java.time.LocalDateTime.now())
                                    .build()
                    );
                });

    }

//    public Flux<String> streamQuestionAnswer(ChatRequestDto request,User user) {
//
//        long startTime = System.currentTimeMillis();
//        log.info("Streaming query: '{}'", request.getQuestion());
//
//        String conversationId = request.getConversationId()!=null?request.getConversationId():UUID.randomUUID().toString();
//        request.setConversationId(conversationId);
//        ensureConversationExists(conversationId,user,request.getQuestion());
//
//        List<Document> similarDocuments=this.retriveRelevantDocuments(
//                request.getQuestion(),
//                request.getDocumentId(),
//                request.getTopK(),
//                request.getMinSimilarityScore(),
//                user
//        );
//
//
//        String contextText = buildContextString(similarDocuments);
//
//     //  String prompt = buildPrompt(request.getQuestion(),contextText);
//
//        return chatClient.prompt()
//                .system(system->system.param("doc_context",contextText))
//                .user(request.getQuestion())
//                .advisors(a->a.param(ChatMemory.CONVERSATION_ID,request.getConversationId()))
//                .stream()
//                .content();
//
//    }
public Flux<String> streamQuestionAnswer(ChatRequestDto request, User user) {

    return Flux.defer(() -> {

        long startTime = System.currentTimeMillis();

        log.info("========== STREAM START ==========");

        String conversationId = request.getConversationId() != null
                ? request.getConversationId()
                : UUID.randomUUID().toString();

        request.setConversationId(conversationId);

        long dbStart = System.currentTimeMillis();

        ensureConversationExists(
                conversationId,
                user,
                request.getQuestion()
        );

        log.info("Conversation check took: {} ms",
                System.currentTimeMillis() - dbStart);

        long searchStart = System.currentTimeMillis();

        List<Document> similarDocuments = retriveRelevantDocuments(
                request.getQuestion(),
                request.getDocumentId(),
                request.getTopK(),
                request.getMinSimilarityScore(),
                user
        );

        log.info("Vector search took: {} ms",
                System.currentTimeMillis() - searchStart);

        String contextText = buildContextString(similarDocuments);

        log.info("Retrieved {} documents", similarDocuments.size());

        long aiStart = System.currentTimeMillis();

        return chatClient.prompt()
                .system(system -> system.param("doc_context", contextText))
                .user(request.getQuestion())
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .stream()
                .content()
                .doOnNext(token -> {
                    // Log only when the first token arrives
                    if (System.currentTimeMillis() - aiStart < 10000) {
                        log.debug("AI streaming token received");
                    }
                })
                .doOnComplete(() -> {
                    log.info("AI streaming completed in {} ms",
                            System.currentTimeMillis() - aiStart);

                    log.info("Total request time: {} ms",
                            System.currentTimeMillis() - startTime);
                })
                .doOnError(error ->
                        log.error("AI streaming failed", error)
                );
    });
}



//    private String buildPrompt(@NotBlank(message = "Question cannot be blank") String question, String contextText) {
//
//        if(contextText!=null&&!contextText.isBlank()){
//            return String.format("""
//                Document Context:
//                --------------------
//                %s
//                --------------------
//
//                User Message / Question: %s
//
//                Instructions:
//                - If the user's question relates to the document context above, prioritize answering using that context and reference key sections.
//                - If the user is asking a general question, greeting, or discussing topics beyond the document context, respond helpfully and conversationally using your general knowledge while weaving in relevant document context if applicable.
//                """,contextText,question);
//        }else{
//            return String.format("""
//                User Message / Question: %s
//                Instructions:
//                  - Respond helpfully, accurately,and conversationally to the user's message using your broad knowledge base.
//                    """,question);
//        }

  //  }

    private String buildContextString(List<Document> similarDocuments){

        if(similarDocuments == null || similarDocuments.isEmpty()){
            return "";
        }
        return similarDocuments.stream()
                .map(docs->{
                    String fileName = docs.getMetadata().get("fileName")!=null?docs.getMetadata().get("fileName").toString():"Unknown File";
                    Object page = docs.getMetadata().getOrDefault("pageNumber","N/A");
                    return String.format("[Source : %s | Page : %s]\n%s",fileName,page,docs.getText());
                })
                .collect(Collectors.joining("\n\n---\n\n"));

    }

}
