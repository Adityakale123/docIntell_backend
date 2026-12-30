
import React from "react";
import ChatInterface from "../components/ChatInterface";

export default function Chat({ documents = [] }) {
  return (
    <main className="workspace">
      <div className="page-heading" style={{ padding: "25px 30px 0" }}>
        <div>
          <div className="eyebrow">AI POWERED DOCUMENT INTELLIGENCE</div>
          <h1>AI Assistant</h1>
          <p>
            Ask questions and receive answers grounded in your documents.
          </p>
        </div>
      </div>

      <ChatInterface documents={documents} />
    </main>
  );
}
