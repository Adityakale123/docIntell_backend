
import React, { useRef, useState } from "react";
import { NavLink } from "react-router-dom";
import { documentAPI } from "../services/api";

export default function Sidebar({ count = 0, onUploaded }) {
  const inputRef = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  const handleUpload = async (files) => {
    if (!files || files.length === 0) return;

    setUploading(true);
    setError("");

    try {
      const result = await documentAPI.uploadMultiple(
        Array.from(files)
      );

      if (result.success === false) {
        throw new Error(result.message || "Upload failed");
      }

      await onUploaded?.();

      inputRef.current.value = "";
    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.message ||
        "Upload failed"
      );
    } finally {
      setUploading(false);
    }
  };

  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-icon">▣</div>
        <div>
          <h2>DocMind <span>✦ AI RAG</span></h2>
          <p>Spring AI • PostgreSQL pgvector • OpenAI</p>
        </div>
      </div>

      <div className="sidebar-section">
        <div className="section-heading">
          <span>▤</span>
          <div>
            <strong>Knowledge Base</strong>
            <small>Indexed vector documents</small>
          </div>
        </div>

        <label className="upload-box">
          <input
            ref={inputRef}
            type="file"
            accept=".pdf,.doc,.docx,.md,.txt,.csv"
            multiple
            disabled={uploading}
            onChange={(e) => handleUpload(e.target.files)}
          />

          <div className="upload-icon">⇧</div>

          <strong>
            {uploading
              ? "Uploading..."
              : "Upload document or drag here"}
          </strong>

          <small>PDF, Word, Markdown, TXT, CSV (max 25MB)</small>
        </label>

        {error && (
          <p style={{ color: "#ff647c", fontSize: 11 }}>
            {error}
          </p>
        )}

        <NavLink
          to="/documents"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? "active" : ""}`
          }
        >
          <span>▤</span>
          <div>
            <strong>All Documents</strong>
            <small>Search across complete corpus</small>
          </div>
          <b>{count}</b>
        </NavLink>

        <p className="sidebar-caption">WORKSPACE</p>

        <NavLink
          to="/"
          end
          className={({ isActive }) =>
            `sidebar-link ${isActive ? "active" : ""}`
          }
        >
          <span>⌂</span>
          <div>
            <strong>Dashboard</strong>
            <small>Overview and quick actions</small>
          </div>
        </NavLink>

        <NavLink
          to="/chat"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? "active" : ""}`
          }
        >
          <span>◉</span>
          <div>
            <strong>AI Assistant</strong>
            <small>Chat with your documents</small>
          </div>
        </NavLink>
      </div>

      <div className="sidebar-bottom">
        <span className="connection-dot" />
        Backend connection managed by API
      </div>
    </aside>
  );
}
