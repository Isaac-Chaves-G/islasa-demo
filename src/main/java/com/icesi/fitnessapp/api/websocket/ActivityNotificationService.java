package com.icesi.fitnessapp.api.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icesi.fitnessapp.api.dto.ActivityMessageDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Service
@RequiredArgsConstructor
public class ActivityNotificationService {

    private final ObjectMapper objectMapper;
    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ConcurrentHashMap<String, Set<WebSocketSession>> sessionsByEmail = new ConcurrentHashMap<>();

    public void register(WebSocketSession session, String email) {
        session.getAttributes().put("email", email);
        sessions.add(session);
        sessionsByEmail
                .computeIfAbsent(email, ignored -> new CopyOnWriteArraySet<>())
                .add(session);
    }

    public void unregister(WebSocketSession session) {
        sessions.remove(session);
        Object email = session.getAttributes().get("email");
        if (email instanceof String emailValue) {
            Set<WebSocketSession> userSessions = sessionsByEmail.get(emailValue);
            if (userSessions != null) {
                userSessions.remove(session);
                if (userSessions.isEmpty()) {
                    sessionsByEmail.remove(emailValue);
                }
            }
        }
    }

    public void broadcast(String type, String message) {
        ActivityMessageDTO payload = new ActivityMessageDTO(
                type,
                message,
                Instant.now().toString());
        sendToSessions(sessions, payload);
    }

    public void sendToUser(String email, String type, String message) {
        Set<WebSocketSession> userSessions = sessionsByEmail.get(email);
        if (userSessions == null || userSessions.isEmpty()) {
            return;
        }
        ActivityMessageDTO payload = new ActivityMessageDTO(
                type,
                message,
                Instant.now().toString());
        sendToSessions(userSessions, payload);
    }

    private void sendToSessions(Set<WebSocketSession> targetSessions, ActivityMessageDTO payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            return;
        }

        TextMessage textMessage = new TextMessage(json);
        for (WebSocketSession session : targetSessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException ignored) {
                    // session will be cleaned up on close
                }
            }
        }
    }
}
