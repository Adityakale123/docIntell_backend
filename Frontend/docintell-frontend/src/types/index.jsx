// API Types matching Spring Boot backend DTOs

// JavaScript does not require TypeScript interfaces or types.
// These objects can be used as reference structures when needed.

export const createApiResponse = (success, message, data, timestamp) => ({
  success,
  message,
  data,
  timestamp,
});

export const createUserDto = (id, username, email, role) => ({
  id,
  username,
  email,
  role,
});

export const createLoginRequest = (username, password) => ({
  username,
  password,
});

export const createRegisterRequest = (username, email, password) => ({
  username,
  email,
  password,
});

export const createLoginResponse = (accessToken, user) => ({
  accessToken,
  user,
});

export const DOCUMENT_STATUS = {
  UPLOADING: 'UPLOADING',
  PROCESSING: 'PROCESSING',
  INDEXED: 'INDEXED',
  FAILED: 'FAILED',
};

export const createDocumentMetadataDto = ({
  id,
  filename,
  contentType,
  fileSize,
  totalPages = null,
  totalChunks = null,
  status,
  errorMessage = null,
  createdAt,
  updatedAt,
}) => ({
  id,
  filename,
  contentType,
  fileSize,
  totalPages,
  totalChunks,
  status,
  errorMessage,
  createdAt,
  updatedAt,
});

export const createDocumentResponseDto = ({
  id,
  fileName,
  fileSize,
  status,
  chunksCreated = null,
  message,
}) => ({
  id,
  fileName,
  fileSize,
  status,
  chunksCreated,
  message,
});

export const createCitationDto = ({
  documentId,
  fileName,
  chunkIndex,
  pageNumber = null,
  snippet,
  similarityScore,
  metadata = {},
}) => ({
  documentId,
  fileName,
  chunkIndex,
  pageNumber,
  snippet,
  similarityScore,
  metadata,
});

export const createChatRequestDto = ({
  question,
  documentId,
  topK,
  minSimilarity,
  conversationId,
}) => ({
  question,
  ...(documentId !== undefined && { documentId }),
  ...(topK !== undefined && { topK }),
  ...(minSimilarity !== undefined && { minSimilarity }),
  ...(conversationId !== undefined && { conversationId }),
});

export const createChatResponseDto = ({
  answer,
  conversationId,
  citations,
  responseTimeMs,
}) => ({
  answer,
  conversationId,
  citations,
  responseTimeMs,
});

export const createSearchRequestDto = ({
  query,
  documentId,
  topK,
  similaritySearch,
}) => ({
  query,
  ...(documentId !== undefined && { documentId }),
  ...(topK !== undefined && { topK }),
  ...(similaritySearch !== undefined && { similaritySearch }),
});

export const createSearchResultDto = ({
  query,
  totalMatches,
  matches,
}) => ({
  query,
  totalMatches,
  matches,
});

// Conversation and Message

export const createConversation = ({
  id,
  title,
  createdAt,
  updatedAt,
}) => ({
  id,
  title,
  createdAt,
  updatedAt,
});

export const createConversationMessage = ({
  id,
  messageType,
  content,
  createdAt,
  citations,
  responseTimeMs,
  isStreaming,
}) => ({
  id,
  messageType,
  content,
  createdAt,
  ...(citations !== undefined && { citations }),
  ...(responseTimeMs !== undefined && { responseTimeMs }),
  ...(isStreaming !== undefined && { isStreaming }),
});

// UI Types

export const createMessage = ({
  id,
  role,
  content,
  citations,
  responseTimeMs,
  timestamp,
  isStreaming,
}) => ({
  id,
  role,
  content,
  ...(citations !== undefined && { citations }),
  ...(responseTimeMs !== undefined && { responseTimeMs }),
  timestamp,
  ...(isStreaming !== undefined && { isStreaming }),
});

export const createUploadingFile = ({
  id,
  file,
  progress,
  status,
  error,
  result,
}) => ({
  id,
  file,
  progress,
  status,
  ...(error !== undefined && { error }),
  ...(result !== undefined && { result }),
});