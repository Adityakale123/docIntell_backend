
import React, { useState } from "react";
import DocumentList from "../components/DocumentList";

export default function Documents({
  documents = [],
  onOpen,
  loading = false
}) {
  const [search, setSearch] = useState("");

  const filteredDocuments = documents.filter((doc) =>
    (doc.fileName || "")
      .toLowerCase()
      .includes(search.toLowerCase())
  );

  return (
    <main className="main-content">
      <div className="page-heading">
        <div>
          <div className="eyebrow">KNOWLEDGE BASE</div>
          <h1>All Documents</h1>
          <p>
            Manage, inspect and search your uploaded documents.
          </p>
        </div>

        <span className="count-pill">
          {documents.length} Documents
        </span>
      </div>

      <input
        className="search-input"
        placeholder="Search documents by filename..."
        value={search}
        onChange={(e) => setSearch(e.target.value)}
      />

      <DocumentList
        documents={filteredDocuments}
        onOpen={onOpen}
        loading={loading}
      />
    </main>
  );
}

