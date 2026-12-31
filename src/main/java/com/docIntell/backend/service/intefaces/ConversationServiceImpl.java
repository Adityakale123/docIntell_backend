package com.docIntell.backend.service.intefaces;
import com.docIntell.backend.entity.User;

import java.util.List;
public interface ConversationServiceImpl {

        List<ConversationDto> getAllConversations(User user);

        List<MessageDto> getConversationMessages(String conversationId, User user);

        ConversationDto createConversation(
                String id,
                String title,
                User user
        );

        ConversationDto renameConversation(
                String conversationId,
                String title,
                User user
        );

        void deleteConversation(String conversationId, User user);

        record ConversationDto(
                String id,
                String title,
                String createdAt,
                String updatedAt
        ) {}

        record MessageDto(
                Long id,
                String messageType,
                String content,
                String createdAt
        ) {}
    }




