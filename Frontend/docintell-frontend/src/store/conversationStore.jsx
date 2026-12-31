
import { create } from 'zustand';
import { conversationApi } from '../services/conversationApi';
import { useAuthStore } from './authStore';

const getUserId = () => useAuthStore.getState().user?.id || 'anonymous';
const getPrefKey = (userId) => `docintell:${userId}:streamingMode`;

const initialConversationId = crypto.randomUUID();

// Convert backend MessageDto into the frontend message shape.
// Keep messageType as well, in case another component uses it.
const mapBackendMessage = (message) => ({
  ...message,
  id: message.id,
  role: message.messageType?.toLowerCase(),
  content: message.content,
  createdAt: message.createdAt,
});

export const useConversationStore = create((set, get) => ({
  conversations: [],
  activeConversationId: initialConversationId,
  messages: {},
  streamingMode: true,
  isLoadingChats: false,

  setStreamingMode: (mode) => {
    const userId = getUserId();

    if (userId !== 'anonymous') {
      localStorage.setItem(getPrefKey(userId), JSON.stringify(mode));
    }

    set({ streamingMode: mode });
  },

  // Load conversations from PostgreSQL through the backend.
  loadChats: async () => {
    const userId = getUserId();
    if (userId === 'anonymous') return;

    set({ isLoadingChats: true });

    try {
      const savedMode = localStorage.getItem(getPrefKey(userId));

      if (savedMode !== null) {
        set({ streamingMode: JSON.parse(savedMode) });
      }

      const chats = await conversationApi.list();

      const currentActiveId = get().activeConversationId;
      const activeChatExists = chats.some(
        (chat) => chat.id === currentActiveId
      );

      const activeId = activeChatExists
        ? currentActiveId
        : chats.length > 0
          ? chats[0].id
          : initialConversationId;

      set({
        conversations: chats,
        activeConversationId: activeId,
      });

      // Fetch the selected conversation's complete history.
      if (chats.length > 0 && activeId !== initialConversationId) {
        const msgs = await conversationApi.getMessages(activeId);

        set((state) => ({
          messages: {
            ...state.messages,
            [activeId]: msgs.map(mapBackendMessage),
          },
        }));
      }
    } catch (err) {
      console.error('Failed to load conversations:', err);
    } finally {
      set({ isLoadingChats: false });
    }
  },

  // Select a conversation and load its messages from the backend.
  selectChat: async (id) => {
    set({ activeConversationId: id });

    if (getUserId() === 'anonymous') return;

    try {
      const msgs = await conversationApi.getMessages(id);

      set((state) => ({
        messages: {
          ...state.messages,
          [id]: msgs.map(mapBackendMessage),
        },
      }));
    } catch (err) {
      console.error('Failed to load conversation messages:', err);
    }
  },

  // A new chat gets a temporary ID.
  // RagService creates the database conversation when the first question is sent.
  newChat: () => {
    const newId = crypto.randomUUID();

    set((state) => ({
      activeConversationId: newId,
      messages: {
        ...state.messages,
        [newId]: [],
      },
    }));
  },

  deleteChat: async (id) => {
    if (getUserId() === 'anonymous') return;

    try {
      await conversationApi.remove(id);

      set((state) => {
        const nextConversations = state.conversations.filter(
          (chat) => chat.id !== id
        );

        const nextMessages = { ...state.messages };
        delete nextMessages[id];

        let nextActiveId = state.activeConversationId;

        if (state.activeConversationId === id) {
          if (nextConversations.length > 0) {
            nextActiveId = nextConversations[0].id;
          } else {
            nextActiveId = crypto.randomUUID();
            nextMessages[nextActiveId] = [];
          }
        }

        return {
          conversations: nextConversations,
          messages: nextMessages,
          activeConversationId: nextActiveId,
        };
      });
    } catch (err) {
      console.error('Failed to delete conversation:', err);
      throw err;
    }
  },

  renameChat: async (id, newTitle) => {
    const trimmed = newTitle.trim();
    if (!trimmed || getUserId() === 'anonymous') return;

    try {
      const updatedChat = await conversationApi.rename(id, trimmed);

      set((state) => ({
        conversations: state.conversations.map((chat) =>
          chat.id === id ? updatedChat : chat
        ),
      }));
    } catch (err) {
      console.error('Failed to rename conversation:', err);
      throw err;
    }
  },

  // Update the frontend immediately.
  // ChatMemory persists the actual chat messages in PostgreSQL.
  appendMessage: (conversationId, message, customTitle) => {
    const currentMsgs = get().messages[conversationId] || [];
    const updatedMsgs = [...currentMsgs, message];

    const existingChat = get().conversations.find(
      (chat) => chat.id === conversationId
    );

    let updatedChat = existingChat;

    if (!existingChat) {
      const rawTitle = customTitle || message.content || 'New Chat';
      const title =
        rawTitle.slice(0, 45) + (rawTitle.length > 45 ? '…' : '');

      updatedChat = {
        id: conversationId,
        title: title.trim() || 'New Chat',
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
    } else {
      updatedChat = {
        ...existingChat,
        updatedAt: new Date().toISOString(),
      };
    }

    set((state) => ({
      conversations: [
        updatedChat,
        ...state.conversations.filter(
          (chat) => chat.id !== conversationId
        ),
      ],
      messages: {
        ...state.messages,
        [conversationId]: updatedMsgs,
      },
    }));
  },

  updateLastMessageContent: (
    conversationId,
    messageId,
    content,
    isStreaming = true
  ) => {
    set((state) => {
      const chatMsgs = state.messages[conversationId] || [];

      const updated = chatMsgs.map((message) =>
        message.id === messageId
          ? { ...message, content, isStreaming }
          : message
      );

      return {
        messages: {
          ...state.messages,
          [conversationId]: updated,
        },
      };
    });
  },

  // Metadata remains frontend-only for now.
  updateMessageMetadata: (conversationId, messageId, updates) => {
    set((state) => {
      const chatMsgs = state.messages[conversationId] || [];

      const updatedList = chatMsgs.map((message) =>
        message.id === messageId
          ? { ...message, ...updates }
          : message
      );

      return {
        messages: {
          ...state.messages,
          [conversationId]: updatedList,
        },
      };
    });
  },

  getActiveMessages: () => {
    const activeId = get().activeConversationId;
    return get().messages[activeId] || [];
  },

  reset: () => {
    const newId = crypto.randomUUID();

    set({
      conversations: [],
      activeConversationId: newId,
      messages: { [newId]: [] },
      isLoadingChats: false,
    });
  },
}));
