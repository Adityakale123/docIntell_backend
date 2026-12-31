package com.docIntell.backend.controller;

import com.docIntell.backend.dto.*;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public ResponseEntity<ApiResponse<ChatResponseDto>> askQuestion(@Valid @RequestBody ChatRequestDto chatRequestDto, Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        ChatResponseDto chatResponseDto = ragService.askQuestion(chatRequestDto,user);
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

    @PostMapping(value = "/stream",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream real-time Q/A answer token via sever-sent events (SSE)", description = "Streams the answer to a question in real-time using server-sent events (SSE).")
    public Flux<String> streamQuestion(@Valid @RequestBody ChatRequestDto chatRequestDto,Authentication authentication) {

        User user = (User) authentication.getPrincipal();
        return ragService.streamQuestionAnswer(chatRequestDto,user);
    }

    @PostMapping("/search/similarity")
    @Operation(summary = "Search for similar chunks of text based on a query",
            description = "Searches for chunks of text that are similar to the provided query, optionally filtered by document ID and other criteria."
    )
    public ResponseEntity<ApiResponse<SearchResultDto>> searchSimilar(@Valid @RequestBody SearchRequestDto searchRequestDto, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        SearchResultDto resultDto = ragService.searchSimilarChunks(searchRequestDto, user);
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
