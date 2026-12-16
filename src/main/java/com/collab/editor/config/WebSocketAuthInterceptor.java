
package com.collab.editor.config;

import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import com.collab.editor.service.JwtService;
import com.collab.editor.service.DocumentAccessService;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final DocumentAccessService accessService;

    private static final Pattern SUBSCRIBE_PATTERN =
            Pattern.compile("^/topic/document/(\\d+)$");

    private static final Pattern SEND_PATTERN =
            Pattern.compile("^/app/document/(\\d+)$");

    public WebSocketAuthInterceptor(
            JwtService jwtService,
            DocumentAccessService accessService) {

        this.jwtService = jwtService;
        this.accessService = accessService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message, StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        // 1. Authenticate the user when connecting
        if (StompCommand.CONNECT.equals(command)) {

            String authHeader =
                    accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new AccessDeniedException("Missing JWT token");
            }

            String token = authHeader.substring(7);

            try {
                String email = jwtService.extractUsername(token);

                if (!jwtService.isTokenValid(token, email)) {
                    throw new AccessDeniedException("Invalid JWT token");
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email, null, Collections.emptyList());

                accessor.setUser(authentication);

            } catch (AccessDeniedException e) {
                throw e;
            } catch (Exception e) {
                throw new AccessDeniedException("Invalid JWT token");
            }
        }

        // 2. Check permission before subscribing to a document
        if (StompCommand.SUBSCRIBE.equals(command)) {

            String destination = accessor.getDestination();
            Matcher matcher = destination == null
                    ? null : SUBSCRIBE_PATTERN.matcher(destination);

            if (matcher == null || !matcher.matches()) {
                throw new AccessDeniedException(
                        "Subscription destination not allowed");
            }

            String email = getAuthenticatedEmail(accessor);
            Long documentId = Long.parseLong(matcher.group(1));

            accessService.checkViewPermission(documentId, email);
        }

        // 3. Allow sending only to the application document endpoint
        if (StompCommand.SEND.equals(command)) {

            String destination = accessor.getDestination();
            Matcher matcher = destination == null
                    ? null : SEND_PATTERN.matcher(destination);

            if (matcher == null || !matcher.matches()) {
                throw new AccessDeniedException(
                        "Message destination not allowed");
            }

            String email = getAuthenticatedEmail(accessor);
            Long documentId = Long.parseLong(matcher.group(1));

            accessService.checkEditPermission(documentId, email);
        }

        return message;
    }

    private String getAuthenticatedEmail(StompHeaderAccessor accessor) {

        if (accessor.getUser() == null) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return accessor.getUser().getName();
    }
}
