
import React, { useState } from "react";
import { chatAPI } from "../services/api";

export default function VectorSearchModal({
  open,
  onClose,
  documents = []
}) {
  const [query, setQuery] = useState("");
  const [documentId, setDocumentId] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  if (!open) return null;

  const handleSearch = async (e) => {
    e.preventDefault();

    if (!query.trim() || loading) return;

    setLoading(true);
    setError("");
    setResults([]);

    try {
      const response = await chatAPI.searchSimilar({
        query: query.trim(),
        documentId: documentId || null,
        topK: 5,
        similaritySearch: 0.7
      });

      if (!response.success) {
        throw new Error(response.message || "Search failed");
      }

      setResults(response.data.matches || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Vector search failed."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onMouseDown={onClose}>
      <div
        className="modal search-modal"
        onMouseDown={(e) => e.stopPropagation()}
      >
        <div className="modal-header">
          <h3>⌕ Semantic Vector Similarity Search</h3>

          <button className="icon-button" onClick={onClose}>
            ×
          </button>
        </div>

        <form className="vector-search" onSubmit={handleSearch}>
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search concepts, clauses, or facts..."
          />

          <button className="primary-button" disabled={loading}>
            {loading ? "Searching..." : "Search"}
          </button>
        </form>

        <div style={{ padding: "0 24px 15px" }}>
          <select
            value={documentId}
            onChange={(e) => setDocumentId(e.target.value)}
            style={{
              width: "100%",
              padding: 10,
              border: "1px solid #d1d5db",
              borderRadius: 8,
              color: "#334155",
              background: "white"
            }}
          >
            <option value="">Search all documents</option>

            {documents.map((doc) => (
              <option key={doc.id} value={doc.id}>
                {doc.fileName}
              </option>
            ))}
          </select>
        </div>

        <div style={{ padding: "10px 24px 25px" }}>
          {loading && (
            <div className="vector-empty">
              <div>⌕</div>
              <p>Searching indexed vector chunks...</p>
            </div>
          )}

          {error && (
            <p style={{ color: "#e11d48" }}>{error}</p>
          )}

          {!loading && !error && results.length === 0 && (
            <div className="vector-empty">
              <div>✧</div>
              <p>Enter a search term to inspect matching chunks.</p>
            </div>
          )}

          {results.length > 0 && (
            <>
              <p style={{ marginBottom: 15, color: "#64748b" }}>
                {results.length} matching chunks
              </p>

              {results.map((item, index) => (
                <div className="chunk-card" key={index}>
                  <strong>
                    {item.fileName} — Chunk #{item.chunkIndex}
                  </strong>

                  <p>{item.snippet}</p>

                  <small>
                    Page: {item.pageNumber ?? "N/A"}
                    {" • "}
                    Similarity: {
                      item.similarityScore != null
                        ? `${(item.similarityScore * 100).toFixed(1)}%`
                        : "N/A"
                    }
                  </small>
                </div>
              ))}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
