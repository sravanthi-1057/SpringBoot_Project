
package com.collab.editor.dto;

import java.time.LocalDateTime;

public class DocumentPermissionResponse {

    private Long id;
    private Long documentId;
    private String documentTitle;
    private String userName;
    private String userEmail;
    private String permission;
    private LocalDateTime sharedAt;

    public DocumentPermissionResponse(
            Long id,
            Long documentId,
            String documentTitle,
            String userName,
            String userEmail,
            String permission,
            LocalDateTime sharedAt) {

        this.id = id;
        this.documentId = documentId;
        this.documentTitle = documentTitle;
        this.userName = userName;
        this.userEmail = userEmail;
        this.permission = permission;
        this.sharedAt = sharedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public String getDocumentTitle() {
        return documentTitle;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getPermission() {
        return permission;
    }

    public LocalDateTime getSharedAt() {
        return sharedAt;
    }
}
