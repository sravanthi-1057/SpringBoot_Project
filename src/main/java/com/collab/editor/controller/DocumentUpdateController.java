
package com.collab.editor.controller;

import com.collab.editor.entity.DocumentUpdate;
import com.collab.editor.service.DocumentAccessService;
import com.collab.editor.service.DocumentUpdateService;

import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentUpdateController {

    private final DocumentUpdateService updateService;
    private final DocumentAccessService accessService;

    public DocumentUpdateController(
            DocumentUpdateService updateService,
            DocumentAccessService accessService) {
        this.updateService = updateService;
        this.accessService = accessService;
    }

    @PostMapping("/{documentId}/updates")
    public void saveUpdate(
            @PathVariable Long documentId,
            @RequestBody UpdateRequest request,
            Principal principal) {

        accessService.checkEditPermission(documentId, principal.getName());
        updateService.saveUpdate(documentId, request.getUpdateData());
    }

    @GetMapping("/{documentId}/updates")
    public List<DocumentUpdate> getUpdates(
            @PathVariable Long documentId,
            Principal principal) {

        accessService.checkViewPermission(documentId, principal.getName());
        return updateService.getUpdates(documentId);
    }

    public static class UpdateRequest {
        private String updateData;

        public String getUpdateData() {
            return updateData;
        }

        public void setUpdateData(String updateData) {
            this.updateData = updateData;
        }
    }
}
