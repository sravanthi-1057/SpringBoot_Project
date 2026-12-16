
import { Client } from "@stomp/stompjs";

export function connectToDocument(documentId, onMessage, onStatus) {
  const token = localStorage.getItem("token");

  if (!token) {
    throw new Error("Please log in first.");
  }

  const client = new Client({
    brokerURL: "ws://localhost:8080/ws",

    connectHeaders: {
      Authorization: `Bearer ${token}`,
    },

    reconnectDelay: 5000,

    onConnect: () => {
      console.log("WebSocket connected!");
      onStatus?.("Connected");

      client.subscribe(
        `/topic/document/${documentId}`,
        (message) => {
          const data = JSON.parse(message.body);
          onMessage(data);
        }
      );
    },

    onDisconnect: () => {
      console.log("WebSocket disconnected!");
      onStatus?.("Disconnected");
    },

    onStompError: (frame) => {
      console.error("STOMP error:", frame.headers.message);
      onStatus?.("Connection error");
    },

    onWebSocketError: (error) => {
      console.error("WebSocket connection error:", error);
      onStatus?.("Connection error");
    },

    onWebSocketClose: () => {
      onStatus?.("Disconnected");
    },
  });

  client.activate();
  return client;
}

// Existing text messaging — kept for compatibility
export function sendDocumentMessage(client, documentId, content) {
  if (!client || !client.connected) {
    console.error("WebSocket is not connected.");
    return;
  }

  client.publish({
    destination: `/app/document/${documentId}`,
    body: JSON.stringify({ content }),
  });
}

// New Yjs update messaging
export function sendYjsUpdate(client, documentId, updateData) {
  if (!client || !client.connected) {
    console.error("WebSocket is not connected.");
    return;
  }

  client.publish({
    destination: `/app/document/${documentId}`,
    body: JSON.stringify({ updateData }),
  });
}
