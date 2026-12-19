package com.docIntell.backend.controller;

import com.docIntell.backend.dto.*;
import com.docIntell.backend.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(
        name = "Chat Management",
        description = "Endpoints for managing chat interactions with the AI model."
)
@RequiredArgsConstructor
public class ChatController {

    private final RagService ragService;


    @PostMapping("/query")
    public ResponseEntity<ApiResponse<ChatResponseDto>> askQuestion(@Valid @RequestBody ChatRequestDto chatRequestDto) {

        ChatResponseDto chatResponseDto = ragService.askQuestion(chatRequestDto);
        return  ResponseEntity.ok(
                ApiResponse.<ChatResponseDto>
                        builder()
                        .success(true)
                        .message("null")
                        .data(chatResponseDto)
                        .timestamp(java.time.LocalDateTime.now())
                        .build()
        );
    }

    @PostMapping("/stream")
    @Operation(summary = "Stream real-time Q/A answer token via sever-sent events (SSE)", description = "Streams the answer to a question in real-time using server-sent events (SSE).")
    public Flux<String> streamQuestion(@Valid @RequestBody ChatRequestDto chatRequestDto) {

        return ragService.streamQuestionAnswer(chatRequestDto);
    }

    @PostMapping("/search/similarity")
    @Operation(summary = "Search for similar chunks of text based on a query",
            description = "Searches for chunks of text that are similar to the provided query, optionally filtered by document ID and other criteria."
    )
    public ResponseEntity<ApiResponse<SearchResultDto>> searchSimilar(@Valid @RequestBody SearchRequestDto searchRequestDto) {
        SearchResultDto resultDto = ragService.searchSimilarChunks(searchRequestDto);
        return ResponseEntity.ok(
                ApiResponse.<SearchResultDto>
                        builder()
                .success(true)
                .message("null")
                .data(resultDto)
                .timestamp(java.time.LocalDateTime.now())
                .build());
    }

}
