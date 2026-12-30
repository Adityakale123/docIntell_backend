
import React from "react";
import HomePage from "../components/HomePage";
import DocumentList from "../components/DocumentList";

export default function Dashboard({
  documents = [],
  onOpen,
  onSearch,
  loading = false
}) {
  return (
    <main>
      <HomePage
        documents={documents}
        onSearch={onSearch}
      />

      <section className="main-content recent-section">
        <div className="section-title">
          <div>
            <h2>Recently uploaded documents</h2>
            <p>Your latest indexed documents.</p>
          </div>
        </div>

        <DocumentList
          documents={documents.slice(0, 4)}
          onOpen={onOpen}
          loading={loading}
        />
      </section>
    </main>
  );
}

