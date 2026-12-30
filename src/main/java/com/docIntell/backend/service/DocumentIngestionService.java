package com.docIntell.backend.service;

import com.docIntell.backend.entity.DocumentStatus;
import com.docIntell.backend.config.AppProperties;
import com.docIntell.backend.entity.DocumentMetaData;
import com.docIntell.backend.exception.DocumentProcessException;
import com.docIntell.backend.repository.DocumentMetaDataRespository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DocumentIngestionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final VectorStore vectorStore;
    private final DocumentMetaDataRespository documentMetaDataRespository;
    private final AppProperties appProperties;

    public int ingest(DocumentMetaData documentMetaData, List<Document> parsedDocuments) {
        log.info("Ingesting document [id={}, name={}, pages={}]", documentMetaData.getId(), documentMetaData.getFileName(),documentMetaData.getFileSize());

        try {
            documentMetaData.setStatus(DocumentStatus.PROCESSING);
            documentMetaData.setTotalPages(parsedDocuments.size());

            //Text chunking using tokentextsplitter


            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(appProperties.getRag().getChunkSize())
                    .withMinChunkSizeChars(appProperties.getRag().getMinCHunkSizeChars())
                    .withMinChunkLengthToEmbed(appProperties.getRag().getMinChunkLengthToEmbed())
                    .withMaxNumChunks(appProperties.getRag().getMaxNumChunks())
                    .withKeepSeparator(true)
                    .build();

            List<Document> chunks = splitter.apply(parsedDocuments);

            if(chunks.isEmpty()){
                documentMetaData.setStatus(DocumentStatus.FAILED);
                documentMetaData.setErrorMessage("Document appersa to be empty or unscanable");
                documentMetaDataRespository.save(documentMetaData);
                return 0;
            }

            //Metadata enrichment on each chunk

            List<Document> enrichedChunks = new ArrayList<>();
            for(int i=0;i<chunks.size();i++){
                Document chunk = chunks.get(i);
                Map<String, Object> enrichedMetadata = new HashMap<>(chunk.getMetadata());
                enrichedMetadata.put("documentId",documentMetaData.getId().toString());
                enrichedMetadata.put("chunkIndex",i);
                enrichedMetadata.put("userId",documentMetaData.getUser().getId().toString());
                enrichedMetadata.put("fileName",documentMetaData.getFileName());
                enrichedMetadata.put("contentType",documentMetaData.getContentType());

                Object pageNumber = chunk.getMetadata().get("page_number");
                if(pageNumber == null){
                    pageNumber=chunk.getMetadata().get("pageNumber");
                }

                if(pageNumber != null){
                    enrichedMetadata.put("pageNumber",pageNumber);
                }

                Document enrichedDoc = new Document(chunk.getText(),enrichedMetadata);
                enrichedChunks.add(enrichedDoc);
            }

            // write chunks and embedings to pg vector

            log.info("Writing {} vector chunks to PgVectorStore for Document: {}", enrichedChunks.size(), documentMetaData.getFileName());
            vectorStore.add(enrichedChunks);

            documentMetaData.setStatus(DocumentStatus.INDEXED);
            documentMetaData.setTotalChunks(enrichedChunks.size());
            documentMetaData.setErrorMessage(null);

            documentMetaDataRespository.save(documentMetaData);

            log.info("Successfully indexed document [id={}, name={}, pages={}, chunks={}]", documentMetaData.getId(), documentMetaData.getFileName(),documentMetaData.getTotalPages(), enrichedChunks.size());
            return enrichedChunks.size();


        }catch (Exception ex){

            log.error("FAILED to ingest document into vector store [id={}, name={}]: {}", documentMetaData.getId(), documentMetaData.getFileName(), ex.getMessage(), ex);
            documentMetaData.setStatus(DocumentStatus.FAILED);
            documentMetaData.setErrorMessage("FAILED to ingest document into vector store: "+ex.getMessage());
            documentMetaDataRespository.save(documentMetaData);
            throw new DocumentProcessException("FAILED to index document: "+ex.getMessage(),ex);

        }


    }
}
