
package com.collab.editor.controller;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.collab.editor.service.DocumentService;
import com.collab.editor.service.DocumentAccessService;
import com.collab.editor.service.DocumentUpdateService;
import com.collab.editor.dto.DocumentMessage;

@Controller
public class DocumentWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final DocumentAccessService accessService;
    private final DocumentService documentService;
    private final DocumentUpdateService updateService;

    public DocumentWebSocketController(
            SimpMessagingTemplate messagingTemplate,
            DocumentAccessService accessService,
            DocumentService documentService,
            DocumentUpdateService updateService) {

        this.messagingTemplate = messagingTemplate;
        this.accessService = accessService;
        this.documentService = documentService;
        this.updateService = updateService;
    }

    @MessageMapping("/document/{documentId}")
    public void sendMessage(
            @DestinationVariable Long documentId,
            DocumentMessage message,
            Principal principal) {

        String email = principal.getName();

        accessService.checkEditPermission(documentId, email);

        // Handle Yjs updates
        if (message.getUpdateData() != null
                && !message.getUpdateData().isBlank()) {

            updateService.saveUpdate(
                    documentId,
                    message.getUpdateData()
            );

            message.setDocumentId(documentId);
            message.setSender(email);

            messagingTemplate.convertAndSend(
                    "/topic/document/" + documentId,
                    message
            );

            return;
        }

        // Preserve existing text-based editing
        documentService.updateContentFromWebSocket(
                documentId,
                message.getContent()
        );

        message.setDocumentId(documentId);
        message.setSender(email);

        messagingTemplate.convertAndSend(
                "/topic/document/" + documentId,
                message
        );
    }
}
