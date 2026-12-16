
package com.collab.editor.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.collab.editor.dto.ShareDocumentRequest;
import com.collab.editor.dto.DocumentPermissionResponse;
import com.collab.editor.dto.DocumentRequest;
import com.collab.editor.dto.DocumentResponse;
import com.collab.editor.service.DocumentService;
import com.collab.editor.dto.SharedDocumentResponse;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }
    
    
    // Create a document
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @RequestBody DocumentRequest request,
            Authentication authentication) {

        DocumentResponse response = documentService.createDocument(
                request, authentication.getName());

        return ResponseEntity.ok(response);
    }

    // Get all documents created by the logged-in user
    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getMyDocuments(
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getMyDocuments(authentication.getName()));
    }

    // Get one document
    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getDocument(id, authentication.getName()));
    }

    // Update a document
    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable Long id,
            @RequestBody DocumentRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.updateDocument(
                        id, request, authentication.getName()));
    }

    // Delete a document
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            Authentication authentication) {

        documentService.deleteDocument(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

@PostMapping("/{id}/share")
public ResponseEntity<DocumentPermissionResponse> shareDocument(
        @PathVariable Long id,
        @RequestBody ShareDocumentRequest request,
        Authentication authentication) {

    return ResponseEntity.ok(
            documentService.shareDocument(
                    id, request, authentication.getName()));
}

@GetMapping("/{id}/shares")
public ResponseEntity<List<DocumentPermissionResponse>> getDocumentShares(
        @PathVariable Long id,
        Authentication authentication) {

    return ResponseEntity.ok(
            documentService.getDocumentShares(
                    id, authentication.getName()));
}


@GetMapping("/shared-with-me")
public ResponseEntity<List<SharedDocumentResponse>> getSharedDocuments(
        Authentication authentication) {

    return ResponseEntity.ok(
            documentService.getSharedDocuments(authentication.getName())
    );
}

}
