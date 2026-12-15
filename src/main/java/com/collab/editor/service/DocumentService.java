
package com.collab.editor.service;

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

@Service
@Transactional
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public DocumentService(
            DocumentRepository documentRepository,
            UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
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
        Document document = getOwnedDocument(id, user);

        return convertToResponse(document);
    }

    public DocumentResponse updateDocument(
            Long id, DocumentRequest request, String email) {

        User user = getUser(email);
        Document document = getOwnedDocument(id, user);

        document.setTitle(request.getTitle());
        document.setContent(request.getContent());

        Document updated = documentRepository.save(document);

        return convertToResponse(updated);
    }

    public void deleteDocument(Long id, String email) {

        User user = getUser(email);
        Document document = getOwnedDocument(id, user);

        documentRepository.delete(document);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private Document getOwnedDocument(Long id, User user) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document not found"));

        if (!document.getCreatedBy().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to access this document");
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
}
