
package com.docIntell.backend.service;

import com.docIntell.backend.entity.ChatMessage;
import com.docIntell.backend.entity.Conversations;
import com.docIntell.backend.entity.MessageType;
import com.docIntell.backend.repository.ChatMessageRepository;
import com.docIntell.backend.repository.ConversationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JpaChatMemory implements ChatMemory {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Override
    @Transactional
    public void add(String conversationId, List<Message> messages) {

        if (messages == null || messages.isEmpty()) {
            log.warn("No messages to add for conversationId: {}", conversationId);
            return;
        }

        Conversations conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new IllegalStateException(
                        "Conversation not found: " + conversationId
                ));

        for (Message msg : messages) {

            MessageType messageType = switch (msg.getMessageType()) {
                case USER -> MessageType.USER;
                case ASSISTANT -> MessageType.ASSISTANT;
                case SYSTEM -> MessageType.SYSTEM;
                default -> MessageType.USER;
            };

            ChatMessage chatMessage = ChatMessage.builder()
                    .conversation(conversation)
                    .messageType(messageType)
                    .content(msg.getText())
                    .createdAt(LocalDateTime.now())
                    .build();

            chatMessageRepository.save(chatMessage);
        }

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        log.info(
                "Saved {} messages for conversation {}",
                messages.size(),
                conversationId
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> get(String conversationId) {

        List<ChatMessage> messages =
                chatMessageRepository
                        .findByConversation_idOrderByCreatedAtAsc(conversationId);

        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }

        List<Message> springAiMessages = new ArrayList<>();

        for (ChatMessage chatMessage : messages) {

            switch (chatMessage.getMessageType()) {

                case USER ->
                        springAiMessages.add(
                                new UserMessage(chatMessage.getContent())
                        );

                case ASSISTANT ->
                        springAiMessages.add(
                                new AssistantMessage(chatMessage.getContent())
                        );

                case SYSTEM ->
                        springAiMessages.add(
                                new SystemMessage(chatMessage.getContent())
                        );
            }
        }

        return springAiMessages;
    }

    @Override
    @Transactional
    public void clear(String conversationId) {

        chatMessageRepository.deleteByConversation_id(conversationId);

        log.info("Cleared messages for conversation {}", conversationId);
    }
}
