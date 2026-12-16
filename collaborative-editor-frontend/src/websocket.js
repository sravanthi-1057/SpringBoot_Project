
import { Client } from "@stomp/stompjs";

export function connectToDocument(
  documentId,
  onMessage,
  onStatus,
  onConnected
) {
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
          onMessage(JSON.parse(message.body));
        }
      );

      onConnected?.();
    },

    onDisconnect: () => onStatus?.("Disconnected"),

    onStompError: (frame) => {
      console.error("STOMP error:", frame.headers.message);
      onStatus?.("Connection error");
    },

    onWebSocketError: (error) => {
      console.error("WebSocket error:", error);
      onStatus?.("Connection error");
    },

    onWebSocketClose: () => onStatus?.("Disconnected"),
  });

  client.activate();
  return client;
}

export function sendDocumentMessage(client, documentId, content) {
  if (!client || !client.connected) return;

  client.publish({
    destination: `/app/document/${documentId}`,
    body: JSON.stringify({ content }),
  });
}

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
