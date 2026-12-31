
import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

import { authApi } from '../services/authApi';
import { conversationApi } from '../services/conversationApi';
import { useDocumentStore } from './documentStore';
import { useConversationStore } from './conversationStore';

export const useAuthStore = create(
  persist(
    (set, get) => ({
      user: null,
      token: null,
      isLoading: false,
      isHydrated: false,

      setHydrated: () => {
        set({ isHydrated: true });
      },

      login: async (username, password) => {
        set({ isLoading: true });

        try {
          const response = await authApi.login({
            username,
            password,
          });

          set({
            user: response.user,
            token: response.accessToken,
            isLoading: false,
          });

          return response;
        } catch (error) {
          set({ isLoading: false });
          throw error;
        }
      },

      register: async (username, email, password) => {
        set({ isLoading: true });

        try {
          const userDto = await authApi.register({
            username,
            email,
            password,
          });

          set({ isLoading: false });

          return userDto;
        } catch (error) {
          set({ isLoading: false });
          throw error;
        }
      },

      logout: () => {
        const currentUser = get().user;

        if (currentUser?.id) {
          conversationApi.clearUserData(currentUser.id);
        }

        // Clear DocIntell-related localStorage keys.
        try {
          const keysToRemove = [];

          for (let i = 0; i < localStorage.length; i++) {
            const key = localStorage.key(i);

            if (
              key &&
              (
                key.startsWith('docintell:') ||
                key.startsWith('docintell-chats-') ||
                key.startsWith('docintell-pref-')
              )
            ) {
              keysToRemove.push(key);
            }
          }

          keysToRemove.forEach((key) => {
            localStorage.removeItem(key);
          });
        } catch (error) {
          console.error(
            'Error clearing localStorage on logout',
            error
          );
        }

        // Reset other stores.
        useDocumentStore.getState().reset();
        useConversationStore.getState().reset();

        set({
          user: null,
          token: null,
          isLoading: false,
        });
      },
    }),
    {
      name: 'docintell-auth',

      storage: createJSONStorage(() => localStorage),

      partialize: (state) => ({
        user: state.user,
        token: state.token,
      }),

      onRehydrateStorage: () => (state, error) => {
        if (error) {
          console.error('Auth hydration failed:', error);
        }

        state?.setHydrated();
      },
    }
  )
);
