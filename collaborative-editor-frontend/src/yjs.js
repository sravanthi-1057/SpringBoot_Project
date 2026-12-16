
import * as Y from "yjs";

// Create a shared Yjs document
export function createYjsDocument() {
  const ydoc = new Y.Doc();
  const ytext = ydoc.getText("content");

  return { ydoc, ytext };
}

// Convert Yjs updates into Base64 for sending
export function encodeUpdate(update) {
  let binary = "";

  update.forEach((byte) => {
    binary += String.fromCharCode(byte);
  });

  return btoa(binary);
}

// Convert Base64 back into Yjs update bytes
export function decodeUpdate(encoded) {
  const binary = atob(encoded);
  const bytes = new Uint8Array(binary.length);

  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }

  return bytes;
}

// Apply an update received from another user or the database
export function applyYjsUpdate(ydoc, encodedUpdate, origin = "remote") {
  Y.applyUpdate(ydoc, decodeUpdate(encodedUpdate), origin);
}

// Get the complete current Yjs state
export function getYjsState(ydoc) {
  return encodeUpdate(Y.encodeStateAsUpdate(ydoc));
}

// Initialize Yjs content only when it is empty
export function initializeYjsContent(ytext, initialContent) {
  if (ytext.length === 0 && initialContent) {
    ytext.insert(0, initialContent);
  }
}

// Update only the changed portion of the text
export function updateYjsText(ytext, newContent) {
  const oldContent = ytext.toString();

  if (oldContent === newContent) {
    return;
  }

  let start = 0;

  while (
    start < oldContent.length &&
    start < newContent.length &&
    oldContent[start] === newContent[start]
  ) {
    start++;
  }

  let oldEnd = oldContent.length;
  let newEnd = newContent.length;

  while (
    oldEnd > start &&
    newEnd > start &&
    oldContent[oldEnd - 1] === newContent[newEnd - 1]
  ) {
    oldEnd--;
    newEnd--;
  }

  const deleteLength = oldEnd - start;
  const insertText = newContent.slice(start, newEnd);

  ytext.doc.transact(() => {
    if (deleteLength > 0) {
      ytext.delete(start, deleteLength);
    }

    if (insertText.length > 0) {
      ytext.insert(start, insertText);
    }
  }, "local");
}
