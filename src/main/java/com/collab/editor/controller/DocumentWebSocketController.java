
package com.collab.editor.controller;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.collab.editor.dto.DocumentMessage;
import com.collab.editor.service.DocumentAccessService;

@Controller
public class DocumentWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final DocumentAccessService accessService;

    public DocumentWebSocketController(
            SimpMessagingTemplate messagingTemplate,
            DocumentAccessService accessService) {

        this.messagingTemplate = messagingTemplate;
        this.accessService = accessService;
    }

    @MessageMapping("/document/{documentId}")
    public void sendMessage(
            @DestinationVariable Long documentId,
            DocumentMessage message,
            Principal principal) {

        String email = principal.getName();

        accessService.checkEditPermission(documentId, email);

        message.setDocumentId(documentId);
        message.setSender(email);

        messagingTemplate.convertAndSend(
                "/topic/document/" + documentId,
                message
        );
    }
}
