
import React from "react";

export default function PlaceholderComponent({
  title = "Coming Soon",
  description = "This feature is currently under development."
}) {
  return (
    <main className="main-content">
      <div className="empty-state">
        <div style={{ fontSize: 42, marginBottom: 15 }}>
          ✧
        </div>

        <h2>{title}</h2>
        <p style={{ marginTop: 10 }}>{description}</p>
      </div>
    </main>
  );
}

