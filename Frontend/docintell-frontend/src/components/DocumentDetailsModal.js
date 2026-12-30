
import React, { useEffect, useState } from "react";
import { documentAPI } from "../services/api";

export default function DocumentDetailsModal({
  document: doc,
  onClose,
  onDeleted
}) {
  const [details, setDetails] = useState(doc);
  const [loading, setLoading] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!doc?.id) return;

    setDetails(doc);
    setLoading(true);
    setError("");

    documentAPI.getById(doc.id)
      .then((response) => {
        if (response.success) {
          setDetails(response.data);
        }
      })
      .catch((err) => {
        setError(
          err.response?.data?.message ||
          "Unable to retrieve document details."
        );
      })
      .finally(() => setLoading(false));
  }, [doc?.id]);

  if (!doc) return null;

  const handleDelete = async () => {
    if (!window.confirm(`Delete ${doc.fileName}?`)) return;

    setDeleting(true);
    setError("");

    try {
      await documentAPI.delete(doc.id);
      await onDeleted?.();
      onClose();
    } catch (err) {
      setError(
        err.response?.data?.message || "Delete failed."
      );
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="modal-overlay" onMouseDown={onClose}>
      <div
        className="modal document-modal"
        onMouseDown={(e) => e.stopPropagation()}
      >
        <div className="modal-header">
          <div className="modal-title">
            <div className="file-icon">▤</div>
            <div>
              <h2>{details?.fileName}</h2>
              <span className="status">
                <i /> {details?.status}
              </span>
            </div>
          </div>

          <button className="icon-button" onClick={onClose}>
            ×
          </button>
        </div>

        {loading && <p style={{ padding: 20 }}>Loading...</p>}

        <div className="modal-stats">
          <div>
            <span>File Size</span>
            <strong>
              {details?.fileSize != null
                ? `${(details.fileSize / 1024).toFixed(1)} KB`
                : "N/A"}
            </strong>
          </div>

          <div>
            <span>Vector Chunks</span>
            <strong>{details?.totalChunks ?? 0}</strong>
          </div>

          <div>
            <span>Total Pages</span>
            <strong>{details?.totalPages ?? 0}</strong>
          </div>

          <div>
            <span>Status</span>
            <strong>{details?.status || "N/A"}</strong>
          </div>
        </div>

        <div style={{ padding: 30 }}>
          <h3>DOCUMENT INFORMATION</h3>

          <p style={{ marginTop: 15 }}>
            Content type: {details?.contentType || "N/A"}
          </p>

          <p style={{ marginTop: 12 }}>
            Uploaded: {details?.createdAt
              ? new Date(details.createdAt).toLocaleString()
              : "N/A"}
          </p>

          {details?.errorMessage && (
            <p style={{ color: "#e11d48", marginTop: 12 }}>
              {details.errorMessage}
            </p>
          )}

          {error && (
            <p style={{ color: "#e11d48", marginTop: 12 }}>
              {error}
            </p>
          )}
        </div>

        <div className="modal-footer">
          <button
            className="danger-button"
            onClick={handleDelete}
            disabled={deleting}
          >
            {deleting ? "Deleting..." : "Delete Document"}
          </button>

          <button className="outline-button" onClick={onClose}>
            Close
          </button>
        </div>
      </div>
    </div>
  );
}

