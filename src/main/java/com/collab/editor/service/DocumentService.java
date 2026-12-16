
package com.collab.editor.service;

import com.collab.editor.entity.DocumentPermission;
import com.collab.editor.repository.DocumentPermissionRepository;
import com.collab.editor.dto.ShareDocumentRequest;
import com.collab.editor.dto.DocumentPermissionResponse;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.collab.editor.entity.Document;
import com.collab.editor.entity.User;
import com.collab.editor.repository.DocumentRepository;
import com.collab.editor.repository.UserRepository;
import com.collab.editor.dto.DocumentRequest;
import com.collab.editor.dto.DocumentResponse;
import com.collab.editor.dto.SharedDocumentResponse;

@Service
@Transactional
public class DocumentService {
	private final DocumentPermissionRepository permissionRepository;

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public DocumentService(
            DocumentRepository documentRepository,
            UserRepository userRepository,
            DocumentPermissionRepository permissionRepository) {

        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
    }

    public DocumentResponse createDocument(
            DocumentRequest request, String email) {

        User user = getUser(email);

        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setContent(request.getContent());
        document.setCreatedBy(user);

        Document saved = documentRepository.save(document);

        return convertToResponse(saved);
    }

    public List<DocumentResponse> getMyDocuments(String email) {

        User user = getUser(email);

        return documentRepository.findByCreatedBy(user)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public DocumentResponse getDocument(Long id, String email) {
        User user = getUser(email);
        Document document = getAccessibleDocument(id, user);
        return convertToResponse(document);
    }
    public DocumentResponse updateDocument(
            Long id, DocumentRequest request, String email) {

        User user = getUser(email);
        Document document = getEditableDocument(id, user);

        document.setTitle(request.getTitle());
        document.setContent(request.getContent());

        Document updated = documentRepository.save(document);
        return convertToResponse(updated);
    }

    public void deleteDocument(Long id, String email) {

        User user = getUser(email);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document not found"));

        if (!document.getCreatedBy().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the owner can delete this document");
        }

        documentRepository.delete(document);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }


private Document getAccessibleDocument(Long id, User user) {

    Document document = documentRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Document not found"));

    boolean isOwner =
            document.getCreatedBy().getId().equals(user.getId());

    boolean hasPermission =
            permissionRepository.existsByDocument_IdAndUser_Id(
                    id, user.getId());

    if (!isOwner && !hasPermission) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You do not have permission to access this document");
    }

    return document;
}

private Document getEditableDocument(Long id, User user) {

    Document document = getAccessibleDocument(id, user);

    boolean isOwner =
            document.getCreatedBy().getId().equals(user.getId());

    if (isOwner) {
        return document;
    }

    DocumentPermission permission =
            permissionRepository
                    .findByDocument_IdAndUser_Id(id, user.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "You do not have edit permission"));

    if (!"EDIT".equals(permission.getPermission())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You have view-only permission");
    }

    return document;
}

    private DocumentResponse convertToResponse(Document document) {

        return new DocumentResponse(
                document.getId(),
                document.getTitle(),
                document.getContent(),
                document.getCreatedBy().getName(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

public DocumentPermissionResponse shareDocument(
        Long documentId,
        ShareDocumentRequest request,
        String ownerEmail) {

    User owner = getUser(ownerEmail);

    // Only the document owner can share it
    Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Document not found"));

    if (!document.getCreatedBy().getId().equals(owner.getId())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only the document owner can share this document");
    }

    // Validate permission
    String permission = request.getPermission();

    if (permission == null ||
            (!permission.equalsIgnoreCase("VIEW")
            && !permission.equalsIgnoreCase("EDIT"))) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Permission must be VIEW or EDIT");
    }

    // Find recipient
    User recipient = getUser(request.getEmail());

    if (recipient.getId().equals(owner.getId())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "You cannot share a document with yourself");
    }

    // Check if permission already exists
    DocumentPermission docPermission =
            permissionRepository
                    .findByDocument_IdAndUser_Id(
                            documentId, recipient.getId())
                    .orElse(new DocumentPermission());

    docPermission.setDocument(document);
    docPermission.setUser(recipient);
    docPermission.setPermission(permission.toUpperCase());

    DocumentPermission saved =
            permissionRepository.save(docPermission);

    return convertPermissionToResponse(saved);
}

public List<DocumentPermissionResponse> getDocumentShares(
        Long documentId, String ownerEmail) {

    User owner = getUser(ownerEmail);

    Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Document not found"));

    if (!document.getCreatedBy().getId().equals(owner.getId())) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only the document owner can view sharing details");
    }

    return permissionRepository.findByDocument_Id(documentId)
            .stream()
            .map(this::convertPermissionToResponse)
            .toList();
}



public List<SharedDocumentResponse> getSharedDocuments(String email) {

    User user = getUser(email);

    return permissionRepository.findByUser_Id(user.getId())
            .stream()
            .map(permission -> {

                Document document = permission.getDocument();

                return new SharedDocumentResponse(
                        document.getId(),
                        document.getTitle(),
                        document.getContent(),
                        permission.getPermission(),
                        document.getCreatedBy().getEmail(),
                        document.getCreatedAt(),
                        document.getUpdatedAt()
                );
            })
            .toList();
}


private DocumentPermissionResponse convertPermissionToResponse(
        DocumentPermission permission) {

    return new DocumentPermissionResponse(
            permission.getId(),
            permission.getDocument().getId(),
            permission.getDocument().getTitle(),
            permission.getUser().getName(),
            permission.getUser().getEmail(),
            permission.getPermission(),
            permission.getSharedAt()
    );
}
public void updateContentFromWebSocket(Long documentId, String content) {
    Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Document not found"));
    document.setContent(content);
    documentRepository.save(document);
}


}
