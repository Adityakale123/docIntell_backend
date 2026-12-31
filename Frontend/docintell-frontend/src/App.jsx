
import React, { useState, useEffect } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from "react-router-dom";

import { Toaster } from "react-hot-toast";

import { useDocumentStore } from './store/documentStore.jsx';
import { useConversationStore } from './store/conversationStore.jsx';
import { useAuthStore } from './store/authStore.jsx';

import Navbar from './components/Navbar.jsx';
import Sidebar from './components/Sidebar.jsx';
import ChatView from './components/ChatView.jsx';
import SearchView from './components/SearchView.jsx';
import ChunksView from './components/ChunksView.jsx';
import UploadDialog from './components/UploadDialog.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { ErrorBoundary } from './components/ErrorBoundary.jsx';

import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';

const Dashboard = () => {
  const { activeTab, fetchDocuments } = useDocumentStore();
  const { loadChats } = useConversationStore();

  const token = useAuthStore((state) => state.token);
  const user = useAuthStore((state) => state.user);

  const [isUploadOpen, setIsUploadOpen] = useState(false);

  useEffect(() => {
    if (token && user) {
      fetchDocuments();
      loadChats();
    }
  }, [token, user, fetchDocuments, loadChats]);

  return (
    <div className="flex flex-col h-screen overflow-hidden bg-[#0f172a]">
      <Navbar
        onUploadClick={() => setIsUploadOpen(true)}
      />

      <div className="flex flex-1 overflow-hidden">
        <Sidebar
          onUploadClick={() => setIsUploadOpen(true)}
        />

        {/* Main content */}
        <main className="flex-1 overflow-hidden">
          {activeTab === "chat" && <ChatView />}
          {activeTab === "search" && <SearchView />}
          {activeTab === "chunks" && <ChunksView />}
        </main>
      </div>

      <UploadDialog
        isOpen={isUploadOpen}
        onClose={() => setIsUploadOpen(false)}
      />
    </div>
  );
};

const App = () => {
  return (
    <ErrorBoundary>
      <BrowserRouter>
        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* Protected Application Routes */}
          <Route element={<ProtectedRoute />}>
            <Route path="/" element={<Dashboard />} />
            <Route
              path="/*"
              element={<Navigate to="/" replace />}
            />
          </Route>
        </Routes>

        <Toaster
          position="bottom-right"
          toastOptions={{
            style: {
              background: "#1e293b",
              color: "#f1f5f9",
              border: "1px solid #334155",
              borderRadius: "12px",
              fontSize: "14px"
            },
            success: {
              iconTheme: {
                primary: "#22c55e",
                secondary: "#1e293b"
              }
            },
            error: {
              iconTheme: {
                primary: "#ef4444",
                secondary: "#1e293b"
              }
            }
          }}
        />
      </BrowserRouter>
    </ErrorBoundary>
  );
};

export default App;
