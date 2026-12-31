
import api from './api';

export const conversationApi = {
  // Get all conversations for the logged-in user
  list: async () => {
    const response = await api.get('/conversations');
    return response.data;
  },

  // Get all messages for a conversation
  getMessages: async (conversationId) => {
    const response = await api.get(
      `/conversations/${conversationId}/messages`
    );
    return response.data;
  },

  // Create a new conversation
  create: async (conversation) => {
    const response = await api.post('/conversations', {
      id: conversation.id,
      title: conversation.title,
    });
    return response.data;
  },

  // Rename a conversation
  rename: async (conversationId, title) => {
    const response = await api.put(
      `/conversations/${conversationId}`,
      { title }
    );
    return response.data;
  },

  // Delete a conversation
  remove: async (conversationId) => {
    await api.delete(`/conversations/${conversationId}`);
  },
};
