package com.docIntell.backend.service;

import com.docIntell.backend.entity.ChatMessage;
import com.docIntell.backend.entity.Conversations;
import com.docIntell.backend.entity.User;
import com.docIntell.backend.repository.ChatMessageRepository;
import com.docIntell.backend.repository.ConversationRepository;
import com.docIntell.backend.service.intefaces.ConversationServiceImpl;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ConversationService implements ConversationServiceImpl {

        private final ConversationRepository conversationRepository;
        private final ChatMessageRepository chatMessageRepository;

        @Override
        @Transactional(readOnly = true)
        public List<ConversationDto> getAllConversations(User user) {

            return conversationRepository
                    .findByUserOrderByUpdatedAtDesc(user)
                    .stream()
                    .map(this::mapToConversationDto)
                    .toList();
        }

        @Override
        @Transactional(readOnly = true)
        public List<MessageDto> getConversationMessages(
                String conversationId,
                User user
        ) {

            Conversations conversation = getUserConversation(conversationId, user);

            return chatMessageRepository
                    .findByConversation_idOrderByCreatedAtAsc(conversation.getId())
                    .stream()
                    .map(this::mapToMessageDto)
                    .toList();
        }

        @Override
        public ConversationDto createConversation(
                String id,
                String title,
                User user
        ) {

            String conversationId =
                    (id == null || id.isBlank())
                            ? UUID.randomUUID().toString()
                            : id;

            if (conversationRepository.existsById(conversationId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Conversation ID already exists"
                );
            }

            LocalDateTime now = LocalDateTime.now();

            Conversations conversation = Conversations.builder()
                    .id(conversationId)
                    .user(user)
                    .title(
                            title == null || title.isBlank()
                                    ? "New Chat"
                                    : title.trim()
                    )
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            Conversations saved = conversationRepository.save(conversation);

            return mapToConversationDto(saved);
        }

        @Override
        public ConversationDto renameConversation(
                String conversationId,
                String title,
                User user
        ) {

            if (title == null || title.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Conversation title cannot be blank"
                );
            }

            Conversations conversation = getUserConversation(conversationId, user);

            conversation.setTitle(title.trim());
            conversation.setUpdatedAt(LocalDateTime.now());

            Conversations updated = conversationRepository.save(conversation);

            return mapToConversationDto(updated);
        }

        @Override
        public void deleteConversation(String conversationId, User user) {

            Conversations conversation = getUserConversation(conversationId, user);

            // Conversation entity has cascade = ALL and orphanRemoval = true.
            // Its messages will be deleted with the conversation.
            conversationRepository.delete(conversation);
        }

        private Conversations getUserConversation(
                String conversationId,
                User user
        ) {

            return conversationRepository
                    .findByIdAndUser(conversationId, user)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Conversation not found"
                    ));
        }

        private ConversationDto mapToConversationDto(Conversations conversation) {

            return new ConversationDto(
                    conversation.getId(),
                    conversation.getTitle(),
                    conversation.getCreatedAt().toString(),
                    conversation.getUpdatedAt().toString()
            );
        }

        private MessageDto mapToMessageDto(ChatMessage message) {

            return new MessageDto(
                    message.getId(),
                    message.getMessageType().name(),
                    message.getContent(),
                    message.getCreatedAt().toString()
            );
        }
    }

