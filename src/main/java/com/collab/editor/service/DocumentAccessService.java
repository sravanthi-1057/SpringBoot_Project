
package com.collab.editor.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.collab.editor.entity.Document;
import com.collab.editor.entity.User;
import com.collab.editor.repository.DocumentRepository;
import com.collab.editor.repository.DocumentPermissionRepository;
import com.collab.editor.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DocumentAccessService {

    private final DocumentRepository documentRepository;
    private final DocumentPermissionRepository permissionRepository;
    private final UserRepository userRepository;

    public DocumentAccessService(
            DocumentRepository documentRepository,
            DocumentPermissionRepository permissionRepository,
            UserRepository userRepository) {

        this.documentRepository = documentRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
    }

    public void checkViewPermission(Long documentId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document not found"));

        boolean isOwner = document.getCreatedBy().getId()
                .equals(user.getId());

        boolean hasPermission =
                permissionRepository.existsByDocument_IdAndUser_Id(
                        documentId, user.getId());

        if (!isOwner && !hasPermission) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "No document access");
        }
    }

    public void checkEditPermission(Long documentId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document not found"));

        boolean isOwner = document.getCreatedBy().getId()
                .equals(user.getId());

        if (isOwner) {
            return;
        }

        String permission = permissionRepository
                .findByDocument_IdAndUser_Id(documentId, user.getId())
                .map(p -> p.getPermission())
                .orElse("");

        if (!"EDIT".equals(permission)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Edit permission required");
        }
    }
}
