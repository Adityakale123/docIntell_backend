
package com.docIntell.backend.controller;

import com.docIntell.backend.entity.User;

import com.docIntell.backend.service.intefaces.ConversationServiceImpl;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationServiceImpl conversationService;

    @GetMapping
    public ResponseEntity<List<ConversationServiceImpl.ConversationDto>> getAllConversations(
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                conversationService.getAllConversations(user)
        );
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<ConversationServiceImpl.MessageDto>> getConversationMessages(
            @PathVariable String conversationId,
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                conversationService.getConversationMessages(
                        conversationId,
                        user
                )
        );
    }

    @PostMapping
    public ResponseEntity<ConversationServiceImpl.ConversationDto> createConversation(
            @RequestBody CreateConversationRequest request,
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        ConversationServiceImpl.ConversationDto conversation =
                conversationService.createConversation(
                        request.id(),
                        request.title(),
                        user
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(conversation);
    }

    @PutMapping("/{conversationId}")
    public ResponseEntity<ConversationServiceImpl.ConversationDto> renameConversation(
            @PathVariable String conversationId,
            @RequestBody RenameConversationRequest request,
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                conversationService.renameConversation(
                        conversationId,
                        request.title(),
                        user
                )
        );
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable String conversationId,
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        conversationService.deleteConversation(conversationId, user);

        return ResponseEntity.noContent().build();
    }

    public record CreateConversationRequest(
            String id,
            String title
    ) {}

    public record RenameConversationRequest(
            String title
    ) {}
}
