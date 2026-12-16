
import { useEffect, useState } from "react";
import api from "./api";
import "./App.css";

function App() {
  const [page, setPage] = useState("login");
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [loggedInEmail, setLoggedInEmail] = useState(
    localStorage.getItem("userEmail") || ""
  );

  const [documents, setDocuments] = useState([]);
  const [sharedDocuments, setSharedDocuments] = useState([]);
  const [shareEmail, setShareEmail] = useState("");
  const [sharePermission, setSharePermission] = useState("VIEW");
  const [sharingDocumentId, setSharingDocumentId] = useState(null);
  const [documentShares, setDocumentShares] = useState({});
  const [activeShareDocumentId, setActiveShareDocumentId] = useState(null);
  const [title, setTitle] = useState("");
  const [content, setContent] = useState("");
  const [editingId, setEditingId] = useState(null);

  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const isLoggedIn = Boolean(
    loggedInEmail && localStorage.getItem("token")
  );

  useEffect(() => {
    if (isLoggedIn) {
      loadDocuments();
      loadSharedDocuments();
    }
  }, [isLoggedIn]);

  function showError(err, fallback) {
    const data = err.response?.data;
    const detail =
      typeof data === "string"
        ? data
        : data?.message || data?.error;

    setError(detail || fallback);
  }

  async function handleRegister(event) {
    event.preventDefault();
    setMessage("");
    setError("");
    setLoading(true);

    try {
      await api.post("/users/register", {
        name,
        email,
        password,
      });

      setMessage("Registration successful. Please log in.");
      setPage("login");
      setPassword("");
    } catch (err) {
      showError(err, "Registration failed.");
    } finally {
      setLoading(false);
    }
  }

  async function handleLogin(event) {
    event.preventDefault();
    setMessage("");
    setError("");
    setLoading(true);

    try {
      const response = await api.post("/users/login", {
        email,
        password,
      });

      const token = response.data.token;

      if (!token) {
        throw new Error("Login response did not contain a token.");
      }

      localStorage.setItem("token", token);
      localStorage.setItem("userEmail", email);
      setLoggedInEmail(email);
      setMessage("Login successful.");
      setPassword("");
    } catch (err) {
      showError(err, err.message || "Login failed.");
    } finally {
      setLoading(false);
    }
  }

  async function loadDocuments() {
    setError("");

    try {
      const response = await api.get("/documents");
      setDocuments(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      showError(err, "Could not load documents.");
    }
  }
  
  async function loadSharedDocuments() {
    try {
      const response = await api.get("/documents/shared-with-me");
      setSharedDocuments(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      showError(err, "Could not load documents shared with you.");
    }
  }

  async function shareDocument(documentId) {
    if (!shareEmail.trim()) {
      setError("Enter the email address of the person you want to share with.");
      return;
    }

    setMessage("");
    setError("");
    setSharingDocumentId(documentId);

    try {
      await api.post(`/documents/${documentId}/share`, {
        email: shareEmail.trim(),
        permission: sharePermission,
      });

      setMessage(`Document shared successfully with ${shareEmail}.`);
      setShareEmail("");
      await loadDocumentShares(documentId);
    } catch (err) {
      showError(err, "Could not share the document.");
    } finally {
      setSharingDocumentId(null);
    }
  }

  async function loadDocumentShares(documentId) {
    try {
      const response = await api.get(`/documents/${documentId}/shares`);

      setDocumentShares((previous) => ({
        ...previous,
        [documentId]: Array.isArray(response.data) ? response.data : [],
      }));

      setActiveShareDocumentId(documentId);
    } catch (err) {
      showError(err, "Could not load sharing details.");
    }
  }


  async function handleSaveDocument(event) {
    event.preventDefault();
    setMessage("");
    setError("");
    setLoading(true);

    try {
      const documentData = { title, content };

      if (editingId !== null) {
        await api.put(`/documents/${editingId}`, documentData);
        setMessage("Document updated successfully.");
      } else {
        await api.post("/documents", documentData);
        setMessage("Document created successfully.");
      }

      setTitle("");
      setContent("");
      setEditingId(null);
      await loadDocuments();
    } catch (err) {
      showError(err, "Could not save the document.");
    } finally {
      setLoading(false);
    }
  }

  function startEditing(document) {
    setEditingId(document.id);
    setTitle(document.title || "");
    setContent(document.content || "");
    setMessage("");
    setError("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function cancelEditing() {
    setEditingId(null);
    setTitle("");
    setContent("");
    setMessage("");
    setError("");
  }

  async function deleteDocument(id) {
    const confirmed = window.confirm(
      "Are you sure you want to delete this document?"
    );

    if (!confirmed) return;

    setMessage("");
    setError("");

    try {
      await api.delete(`/documents/${id}`);
      setMessage("Document deleted successfully.");

      if (editingId === id) {
        cancelEditing();
      }

      await loadDocuments();
    } catch (err) {
      showError(err, "Could not delete the document.");
    }
  }

  function handleLogout() {
    localStorage.removeItem("token");
    localStorage.removeItem("userEmail");

    setLoggedInEmail("");
    setDocuments([]);
    setTitle("");
    setContent("");
    setEditingId(null);
    setMessage("You have logged out.");
    setError("");
    setPage("login");
  }

  if (isLoggedIn) {
    return (
      <div className="app">
        <header className="header dashboard-header">
          <div>
            <h1>Smart Collaborative Workspace</h1>
            <p>Your documents, all in one place.</p>
          </div>

          <div className="account-area">
            <span>{loggedInEmail}</span>
            <button className="logout-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </header>

        <main className="dashboard">
          <section className="document-form">
            <h2>
              {editingId !== null ? "Edit Document" : "Create New Document"}
            </h2>

            <form onSubmit={handleSaveDocument}>
              <input
                type="text"
                placeholder="Document title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
              />

              <textarea
                placeholder="Write your document content here..."
                value={content}
                onChange={(e) => setContent(e.target.value)}
                rows="8"
              />

              <div className="form-actions">
                <button className="primary-button" disabled={loading}>
                  {loading
                    ? "Saving..."
                    : editingId !== null
                      ? "Update Document"
                      : "Create Document"}
                </button>

                {editingId !== null && (
                  <button
                    type="button"
                    className="secondary-button"
                    onClick={cancelEditing}
                  >
                    Cancel
                  </button>
                )}
              </div>
            </form>
          </section>

          {message && <p className="success">{message}</p>}
          {error && <p className="error">{error}</p>}
			
		  
		  <section className="documents-section">
		    <h2>My Documents</h2>

		    {documents.length === 0 ? (
		      <p className="empty-message">
		        You haven't created any documents yet.
		      </p>
		    ) : (
		      <div className="document-list">
		        {documents.map((document) => (
		          <article className="document-card" key={document.id}>
		            <h3>{document.title}</h3>

		            <p className="document-content">
		              {document.content || "No content yet."}
		            </p>

		            <div className="form-actions">
		              <button
		                className="primary-button"
		                onClick={() => startEditing(document)}
		              >
		                Edit
		              </button>

		              <button
		                className="secondary-button"
		                onClick={() => deleteDocument(document.id)}
		              >
		                Delete
		              </button>
		            </div>

		            <div className="share-panel">
		              <h4>Share Document</h4>

		              <input
		                type="email"
		                placeholder="Enter user's email"
		                value={shareEmail}
		                onChange={(e) => setShareEmail(e.target.value)}
		              />

		              <select
		                value={sharePermission}
		                onChange={(e) => setSharePermission(e.target.value)}
		              >
		                <option value="VIEW">VIEW</option>
		                <option value="EDIT">EDIT</option>
		              </select>

		              <button
		                className="primary-button"
		                onClick={() => shareDocument(document.id)}
		              >
		                Share Document
		              </button>

		              <button
		                className="secondary-button"
		                onClick={() => loadDocumentShares(document.id)}
		              >
		                View Shared Users
		              </button>

		              {activeShareDocumentId === document.id &&
		                documentShares[document.id] && (
		                  <div>
		                    <h4>Shared Users</h4>
		                    {documentShares[document.id].map((share) => (
		                      <p key={share.id}>
		                        {share.userEmail} — {share.permission}
		                      </p>
		                    ))}
		                  </div>
		                )}
		            </div>
		          </article>
		        ))}
		      </div>
		    )}
		  </section>

		  <section className="documents-section shared-section">
		    <h2>Documents Shared With Me</h2>

		    {sharedDocuments.length === 0 ? (
		      <p className="empty-message">
		        No documents have been shared with you yet.
		      </p>
		    ) : (
		      <div className="document-list">
		        {sharedDocuments.map((document) => (
		          <article className="document-card" key={document.id}>
		            <h3>{document.title}</h3>

		            <p className="document-content">
		              {document.content || "No content yet."}
		            </p>

		            <p className="document-date">
		              Owner: {document.ownerEmail}
		            </p>

		            <p>
		              Permission: <strong>{document.permission}</strong>
		            </p>

		            {document.permission === "EDIT" ? (
		              <button
		                className="primary-button"
		                onClick={() => {
		                  setEditingId(document.id);
		                  setTitle(document.title || "");
		                  setContent(document.content || "");
		                  setMessage("You can edit this shared document.");
		                  setError("");
		                  window.scrollTo({ top: 0, behavior: "smooth" });
		                }}
		              >
		                Edit Shared Document
		              </button>
		            ) : (
		              <p className="view-permission">
		                You have view-only access. Editing is not allowed.
		              </p>
		            )}
		          </article>
		        ))}
		      </div>
		    )}
		  </section>

         </main>
      </div>
    );
  }

  return (
    <div className="app">
      <header className="header">
        <h1>Smart Collaborative Workspace</h1>
        <p>Work together. Create together.</p>
      </header>

      <main className="auth-container">
        <div className="tabs">
          <button
            className={page === "login" ? "active" : ""}
            onClick={() => setPage("login")}
          >
            Login
          </button>

          <button
            className={page === "register" ? "active" : ""}
            onClick={() => setPage("register")}
          >
            Register
          </button>
        </div>

        <section className="auth-card">
          {page === "login" ? (
            <>
              <h2>Welcome Back</h2>
              <p>Log in to your workspace.</p>

              <form onSubmit={handleLogin}>
                <input
                  type="email"
                  placeholder="Email address"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />

                <input
                  type="password"
                  placeholder="Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />

                <button className="primary-button" disabled={loading}>
                  {loading ? "Logging in..." : "Login"}
                </button>
              </form>
            </>
          ) : (
            <>
              <h2>Create Account</h2>
              <p>Join your collaborative workspace.</p>

              <form onSubmit={handleRegister}>
                <input
                  type="text"
                  placeholder="Full name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                />

                <input
                  type="email"
                  placeholder="Email address"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />

                <input
                  type="password"
                  placeholder="Password (at least 8 characters)"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  minLength={8}
                  required
                />

                <button className="primary-button" disabled={loading}>
                  {loading ? "Registering..." : "Register"}
                </button>
              </form>
            </>
          )}

          {message && <p className="success">{message}</p>}
          {error && <p className="error">{error}</p>}
        </section>
		
		<section className="documents-section shared-section">
		  <h2>Documents Shared With Me</h2>

		  {sharedDocuments.length === 0 ? (
		    <p className="empty-message">
		      No documents have been shared with you yet.
		    </p>
		  ) : (
		    <div className="document-list">
		      {sharedDocuments.map((document) => (
				
				<article className="document-card" key={document.id}>
				  <h3>{document.title}</h3>

				  <p className="document-content">
				    {document.content || "No content yet."}
				  </p>

				  <p className="document-date">
				    Owner: {document.ownerEmail}
				  </p>

				  <p>
				    Permission: <strong>{document.permission}</strong>
				  </p>

				  {document.permission === "EDIT" ? (
				    <button
				      className="primary-button"
				      onClick={() => {
				        setEditingId(document.id);
				        setTitle(document.title || "");
				        setContent(document.content || "");
				        setMessage("You can edit this shared document.");
				        setError("");
				        window.scrollTo({ top: 0, behavior: "smooth" });
				      }}
				    >
				      Edit Shared Document
				    </button>
				  ) : (
				    <p className="view-permission">
				      You have view-only access. Editing is not allowed.
				    </p>
				  )}
				</article>

		      ))}
		    </div>
		  )}
		</section>

      </main>
    </div>
  );
}

export default App;
