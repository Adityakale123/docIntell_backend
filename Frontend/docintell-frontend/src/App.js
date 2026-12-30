
import React, { useCallback, useEffect, useState } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  useLocation
} from "react-router-dom";

import "./App.css";

import Sidebar from "./components/Sidebar";
import Header from "./components/Header";
import DocumentDetailsModal from "./components/DocumentDetailsModal";
import VectorSearchModal from "./components/VectorSearchModal";

import Dashboard from "./pages/Dashboard";
import Documents from "./pages/Documents";
import Chat from "./pages/Chat";

import { documentAPI } from "./services/api";

function AppLayout() {
  const location = useLocation();

  const [documents, setDocuments] = useState([]);
  const [loadingDocuments, setLoadingDocuments] = useState(true);
  const [documentError, setDocumentError] = useState("");

  const [selectedDoc, setSelectedDoc] = useState(null);
  const [searchOpen, setSearchOpen] = useState(false);
  const [theme, setTheme] = useState("dark");

  const loadDocuments = useCallback(async () => {
    try {
      setDocumentError("");

      const response = await documentAPI.getAll();

      if (response.success) {
        setDocuments(response.data || []);
      } else {
        throw new Error(
          response.message || "Unable to retrieve documents"
        );
      }
    } catch (error) {
      setDocumentError(
        error.response?.data?.message ||
        error.message ||
        "Backend connection failed"
      );
    } finally {
      setLoadingDocuments(false);
    }
  }, []);

  useEffect(() => {
    loadDocuments();
  }, [loadDocuments]);

  useEffect(() => {
    const handleKeyDown = (event) => {
      if (
        (event.ctrlKey || event.metaKey) &&
        event.key.toLowerCase() === "k"
      ) {
        event.preventDefault();
        setSearchOpen(true);
      }

      if (event.key === "Escape") {
        setSearchOpen(false);
        setSelectedDoc(null);
      }
    };

    window.addEventListener("keydown", handleKeyDown);

    return () => {
      window.removeEventListener("keydown", handleKeyDown);
    };
  }, []);

  const toggleTheme = () => {
    setTheme((current) =>
      current === "dark" ? "light" : "dark"
    );
  };

  return (
    <div className={`app-shell ${theme === "light" ? "light-theme" : ""}`}>
      <Sidebar
        count={documents.length}
        onUploaded={loadDocuments}
      />

      <div className="workspace">
        <Header
          onSearch={() => setSearchOpen(true)}
          theme={theme}
          onToggleTheme={toggleTheme}
        />

        {documentError && (
          <div
            style={{
              margin: 15,
              padding: 12,
              color: "#ff647c",
              background: "#351724",
              borderRadius: 8
            }}
          >
            {documentError}
          </div>
        )}

        <Routes>
          <Route
            path="/"
            element={
              <Dashboard
                documents={documents}
                onOpen={setSelectedDoc}
                onSearch={() => setSearchOpen(true)}
                loading={loadingDocuments}
              />
            }
          />

          <Route
            path="/documents"
            element={
              <Documents
                documents={documents}
                onOpen={setSelectedDoc}
                loading={loadingDocuments}
              />
            }
          />

          <Route
            path="/chat"
            element={<Chat documents={documents} />}
          />
        </Routes>
      </div>

      <DocumentDetailsModal
        document={selectedDoc}
        onClose={() => setSelectedDoc(null)}
        onDeleted={loadDocuments}
      />

      <VectorSearchModal
        open={searchOpen}
        onClose={() => setSearchOpen(false)}
        documents={documents}
      />
    </div>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AppLayout />
    </BrowserRouter>
  );
}
