package com.docIntell.backend.controller;

import com.docIntell.backend.dto.ApiResponse;
import com.docIntell.backend.dto.ChatRequestDto;
import com.docIntell.backend.dto.ChatResponseDto;
import com.docIntell.backend.service.RagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(
        name = "Chat Management",
        description = "Endpoints for managing chat interactions with the AI model."
)
@RequiredArgsConstructor
public class ChatController {

    private final RagService ragService;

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

}
