
import React from "react";
import { useLocation } from "react-router-dom";

export default function Header({ onSearch, theme, onToggleTheme }) {
  const location = useLocation();

  const titles = {
    "/": "Dashboard",
    "/documents": "Documents",
    "/chat": "AI Assistant"
  };

  return (
    <header className="topbar">
      <div className="breadcrumb">
        Workspace / <strong>{titles[location.pathname] || "DocMind"}</strong>
      </div>

      <div className="topbar-actions">
        <button className="outline-button" onClick={onSearch}>
          ⌕ Search Chunks <kbd>Ctrl K</kbd>
        </button>

        <button
          className="icon-button"
          onClick={onToggleTheme}
          title="Toggle theme"
        >
          {theme === "dark" ? "☼" : "☾"}
        </button>
      </div>
    </header>
  );
}

