
import axios from "axios";

const API_BASE_URL =
  process.env.REACT_APP_API_BASE_URL || "http://localhost:8081";

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 60000,
  headers: {
    Accept: "application/json",
  },
});

// DOCUMENT APIs
export const documentAPI = {
  getAll: async () => {
    const response = await api.get("/api/v1/documents");
    return response.data;
  },

  getById: async (id) => {
    const response = await api.get(`/api/v1/documents/${id}`);
    return response.data;
  },

  upload: async (file) => {
    const formData = new FormData();
    formData.append("file", file);

    const response = await api.post(
      "/api/v1/documents/upload",
      formData
    );

    return response.data;
  },

  uploadMultiple: async (files) => {
    const formData = new FormData();

    files.forEach((file) => {
      formData.append("files", file);
    });

    const response = await api.post(
      "/api/v1/documents/upload-multiple",
      formData
    );

    return response.data;
  },

  delete: async (id) => {
    const response = await api.delete(`/api/v1/documents/${id}`);
    return response.data;
  },
};

// CHAT APIs
export const chatAPI = {
  ask: async ({
    question,
    documentId = null,
    topK = 5,
    minSimilarityScore = 0.0,
    conversationId = null,
  }) => {
    const response = await api.post(
      "/api/v1/chat/query",
      {
        question,
        documentId,
        topK,
        minSimilarityScore,
        conversationId,
      }
    );

    return response.data;
  },

  searchSimilar: async ({
    query,
    documentId = null,
    topK = 5,
    similaritySearch = 0.0,
  }) => {
    const response = await api.post(
      "/api/v1/chat/search/similarity",
      {
        Query: query,
        documentId,
        topK,
        similaritySearch,
      }
    );

    return response.data;
  },

  stream: async (payload, signal) => {
    return fetch(
      `${API_BASE_URL}/api/v1/chat/stream`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "text/event-stream",
        },
        body: JSON.stringify(payload),
        signal,
      }
    );
  },
};

export default api;
