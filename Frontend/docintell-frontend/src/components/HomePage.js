
import React from "react";
import { useNavigate } from "react-router-dom";

export default function HomePage({ documents = [], onSearch }) {
  const navigate = useNavigate();

  return (
    <main className="main-content">
      <section className="welcome-section">
        <div className="welcome-icon">✧</div>

        <div className="eyebrow">
          YOUR INTELLIGENT WORKSPACE
        </div>

        <h1>DocMind AI Document Assistant</h1>

        <p>
          Upload documents and chat naturally with grounded facts,
          semantic search and AI-powered insights.
        </p>

        <div className="welcome-actions">
          <button
            className="primary-button"
            onClick={() => navigate("/chat")}
          >
            ◉ Start AI Chat
          </button>

          <button
            className="outline-button"
            onClick={onSearch}
          >
            ⌕ Search Documents
          </button>
        </div>
      </section>

      <div className="stats-grid">
        <div className="stat-card">
          <span>▤ Total Documents</span>
          <strong>{documents.length}</strong>
          <small>Available in workspace</small>
        </div>

        <div className="stat-card">
          <span>▧ Vector Chunks</span>
          <strong>
            {documents.reduce(
              (total, doc) => total + (doc.totalChunks || 0),
              0
            )}
          </strong>
          <small>Indexed content chunks</small>
        </div>

        <div className="stat-card">
          <span>✧ AI Engine</span>
          <strong>RAG</strong>
          <small>Grounded document retrieval</small>
        </div>
      </div>

      <section>
        <div className="section-title">
          <div>
            <h2>Explore capabilities</h2>
            <p>Everything you need to work with your documents.</p>
          </div>
        </div>

        <div className="quick-grid">
          {[
            {
              icon: "▤",
              color: "blue",
              title: "Document Intelligence",
              description: "Upload and process your documents."
            },
            {
              icon: "⌕",
              color: "purple",
              title: "Semantic Search",
              description: "Find information using vector similarity."
            },
            {
              icon: "◉",
              color: "green",
              title: "AI Conversations",
              description: "Ask questions using grounded RAG."
            },
            {
              icon: "✧",
              color: "orange",
              title: "Source Citations",
              description: "Get answers with supporting document sources."
            }
          ].map((item) => (
            <div className="quick-card" key={item.title}>
              <div className={`quick-icon ${item.color}`}>
                {item.icon}
              </div>

              <strong>{item.title}</strong>
              <small>{item.description}</small>
            </div>
          ))}
        </div>
      </section>
    </main>
  );
}

