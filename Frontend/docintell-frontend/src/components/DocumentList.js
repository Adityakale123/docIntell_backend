
import React from "react";

export default function DocumentList({
  documents = [],
  onOpen,
  loading = false
}) {
  if (loading) {
    return <div className="empty-state">Loading documents...</div>;
  }

  if (!documents.length) {
    return (
      <div className="empty-state">
        <div style={{ fontSize: 35 }}>▤</div>
        <h3>No documents uploaded yet</h3>
        <p>Upload a document to start building your knowledge base.</p>
      </div>
    );
  }

  return (
    <div className="documents-grid">
      {documents.map((doc) => (
        <article className="document-card" key={doc.id}>
          <div className="document-card-top">
            <div className="file-icon">▤</div>

            <span className="status">
              <i />
              {doc.status || "UNKNOWN"}
            </span>
          </div>

          <h3>{doc.fileName}</h3>

          <p>
            {doc.contentType || "Document"}
          </p>

          <div className="document-meta">
            <span>
              {doc.fileSize != null
                ? `${(doc.fileSize / 1024).toFixed(1)} KB`
                : "N/A"}
            </span>

            <span>{doc.totalChunks ?? 0} chunks</span>

            <span>{doc.totalPages ?? 0} pages</span>
          </div>

          <button
            className="card-link"
            onClick={() => onOpen(doc)}
          >
            View Details →
          </button>
        </article>
      ))}
    </div>
  );
}

