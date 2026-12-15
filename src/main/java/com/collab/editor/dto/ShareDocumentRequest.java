
package com.collab.editor.dto;

public class ShareDocumentRequest {

    private String email;
    private String permission;

    public ShareDocumentRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}
