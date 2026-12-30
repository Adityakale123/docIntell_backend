
import React, { useState } from "react";
import { chatAPI } from "../services/api";

export default function ChatInterface({ documents = [] }) {
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      content:
        "Hello! 😊 Welcome to DocMind. Ask me anything about your uploaded documents."
    }
  ]);

  const [question, setQuestion] = useState("");
  const [loading, setLoading] = useState(false);
  const [conversationId, setConversationId] = useState(null);
  const [documentId, setDocumentId] = useState("");
  const [error, setError] = useState("");

  const sendMessage = async (e) => {
    e.preventDefault();

    if (!question.trim() || loading) return;

    const currentQuestion = question.trim();

    setMessages((prev) => [
      ...prev,
      { role: "user", content: currentQuestion }
    ]);

    setQuestion("");
    setLoading(true);
    setError("");

    try {
      const response = await chatAPI.ask({
        question: currentQuestion,
        documentId: documentId || null,
        topK: 5,
        minSimilarityScore: 0.7,
        conversationId
      });

      if (!response.success) {
        throw new Error(response.message || "Chat request failed");
      }

      const result = response.data;

      setConversationId(result.conversationId || conversationId);

      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          content: result.answer,
          citations: result.citations || [],
          responseTimeMs: result.responseTimeMs
        }
      ]);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Unable to connect to AI service."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="chat-page">
      <div className="chat-context">
        <span className="connection-dot" />
        Context: <strong>Knowledge Base</strong>

        <select
          value={documentId}
          onChange={(e) => setDocumentId(e.target.value)}
        >
          <option value="">All Documents</option>

          {documents.map((doc) => (
            <option key={doc.id} value={doc.id}>
              {doc.fileName}
            </option>
          ))}
        </select>
      </div>

      <div className="chat-messages">
        {messages.map((message, index) => (
          <div
            className={`message ${message.role}`}
            key={index}
          >
            <div className="message-avatar">
              {message.role === "assistant" ? "✧" : "◉"}
            </div>

            <div className="message-bubble">
              <div style={{ whiteSpace: "pre-wrap" }}>
                {message.content}
              </div>

              {message.citations?.length > 0 && (
                <div style={{ marginTop: 18 }}>
                  <strong>Sources and Citations</strong>

                  {message.citations.map((citation, i) => (
                    <div
                      key={i}
                      style={{
                        padding: 12,
                        marginTop: 10,
                        border: "1px solid #29384f",
                        borderRadius: 9
                      }}
                    >
                      <strong>{citation.fileName}</strong>

                      <p style={{ fontSize: 12, marginTop: 7 }}>
                        {citation.snippet}
                      </p>

                      <small>
                        Chunk #{citation.chunkIndex}
                        {" • "}
                        Page {citation.pageNumber ?? "N/A"}
                        {" • "}
                        Similarity: {
                          citation.similarityScore != null
                            ? `${(citation.similarityScore * 100).toFixed(1)}%`
                            : "N/A"
                        }
                      </small>
                    </div>
                  ))}
                </div>
              )}

              {message.responseTimeMs != null && (
                <small style={{ display: "block", marginTop: 12 }}>
                  Response time: {message.responseTimeMs} ms
                </small>
              )}
            </div>
          </div>
        ))}

        {loading && (
          <div className="message assistant">
            <div className="message-avatar">✧</div>
            <div className="message-bubble">
              Generating answer...
            </div>
          </div>
        )}

        {error && (
          <p style={{ color: "#ff647c", margin: 15 }}>
            {error}
          </p>
        )}
      </div>

      <form className="chat-composer" onSubmit={sendMessage}>
        <input
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="Ask a question across all documents..."
          disabled={loading}
        />

        <button type="submit" disabled={loading}>
          ➤
        </button>

        <small>
          Press Enter to send. Answers are generated using grounded RAG.
        </small>
      </form>
    </div>
  );
}

