
package com.collab.editor.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.collab.editor.dto.DocumentMessage;

@Controller
public class DocumentWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public DocumentWebSocketController(
            SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/document/{documentId}")
    public void sendMessage(
            @DestinationVariable Long documentId,
            DocumentMessage message) {

        messagingTemplate.convertAndSend(
                "/topic/document/" + documentId,
                message
        );
    }
}
