package com.jove.message.websocket;

import com.jove.message.domain.dto.MessagePushPayload;
import com.jove.message.event.MessageAckEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 接收客户端 ACK / 其他业务消息
 * 服务端 → 客户端见 MessageWebSocketHandler.pushToUser
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageClientHandler extends TextWebSocketHandler {

    private static final long HEARTBEAT_TIMEOUT_MS = 60_000L;
    private static final Map<String, ClientSession> USER_SESSIONS = new ConcurrentHashMap<>();

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = extractUserId(session);
        if (userId != null) {
            ClientSession old = USER_SESSIONS.put(userId, new ClientSession(session));
            if (old != null && old.session().isOpen()) {
                closeQuietly(old.session());
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = extractUserId(session);
        if (userId != null) {
            ClientSession current = USER_SESSIONS.get(userId);
            if (current != null && current.session().getId().equals(session.getId())) {
                USER_SESSIONS.remove(userId);
            }
        }
    }

    public boolean isOnline(Long userId) {
        ClientSession client = USER_SESSIONS.get(userId.toString());
        return client != null && client.session().isOpen();
    }

    public void pushToUser(Long userId, MessagePushPayload payload) {
        String key = userId.toString();
        ClientSession client = USER_SESSIONS.get(key);
        if (client == null) {
            return;
        }
        sendToSession(key, client, toJson(payload));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String userId = extractUserId(session);
        if (userId == null) {
            return;
        }
        String body = message.getPayload();
        try {
            touchSession(userId, session.getId());
            String type = extract(body, "type");
            if ("ping".equalsIgnoreCase(type)) {
                sendText(session, pongJson(extract(body, "ts")));
            } else if ("message.ack".equals(type)) {
                Long messageId = Long.parseLong(extract(body, "messageId"));
                String status = extract(body, "status");
                if ("received".equals(status) || "rejected".equals(status)) {
                    eventPublisher.publishEvent(new MessageAckEvent(this, messageId,
                            Long.parseLong(userId), status));
                }
            }
        } catch (Exception e) {
            log.warn("解析客户端消息失败: {}", body, e);
        }
    }

    @Scheduled(fixedDelay = 30_000L)
    public void closeStaleSessions() {
        long deadline = System.currentTimeMillis() - HEARTBEAT_TIMEOUT_MS;
        USER_SESSIONS.forEach((userId, client) -> {
            if (!client.session().isOpen() || client.lastHeartbeat() < deadline) {
                closeQuietly(client.session());
                USER_SESSIONS.remove(userId);
            }
        });
    }

    private String extractUserId(WebSocketSession session) {
        Object u = session.getAttributes().get("userId");
        return u == null ? null : u.toString();
    }

    private void removeSession(String userId, WebSocketSession session) {
        ClientSession current = USER_SESSIONS.get(userId);
        if (current != null && current.session().getId().equals(session.getId())) {
            USER_SESSIONS.remove(userId);
        }
    }

    private void touchSession(String userId, String sessionId) {
        ClientSession client = USER_SESSIONS.get(userId);
        if (client != null && client.session().getId().equals(sessionId)) {
            client.touch();
        }
    }

    private void sendToSession(String userId, ClientSession client, String payload) {
        WebSocketSession session = client.session();
        if (!session.isOpen()) {
            removeSession(userId, session);
            return;
        }
        try {
            sendText(session, payload);
        } catch (IOException e) {
            log.warn("WebSocket push failed: userId={}, sessionId={}", userId, session.getId(), e);
            closeQuietly(session);
            removeSession(userId, session);
        }
    }

    private void sendText(WebSocketSession session, String payload) throws IOException {
        synchronized (session) {
            session.sendMessage(new TextMessage(payload));
        }
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            session.close();
        } catch (IOException e) {
            log.debug("关闭 WebSocket 连接失败", e);
        }
    }

    private String pongJson(String ts) {
        String value = ts == null || ts.isBlank() ? String.valueOf(System.currentTimeMillis()) : ts;
        return "{\"type\":\"pong\",\"ts\":" + value + "}";
    }

    private String extract(String json, String key) {
        String pattern = "\"" + key + "\"";
        int i = json.indexOf(pattern);
        if (i < 0) return null;
        int colon = json.indexOf(":", i + pattern.length());
        if (colon < 0) return null;
        int s = colon + 1;
        while (s < json.length() && Character.isWhitespace(json.charAt(s))) s++;
        if (s >= json.length()) return null;
        char c = json.charAt(s);
        if (c == '"') {
            int e = json.indexOf('"', s + 1);
            return e < 0 ? null : json.substring(s + 1, e);
        }
        int e = s;
        while (e < json.length() && "0123456789-.".indexOf(json.charAt(e)) >= 0) e++;
        return json.substring(s, e);
    }

    private String toJson(MessagePushPayload p) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"type\":").append(jsonString(p.getType())).append(",");
        sb.append("\"messageId\":").append(p.getMessageId()).append(",");
        sb.append("\"receiverId\":").append(p.getReceiverId() == null ? "null" : p.getReceiverId()).append(",");
        sb.append("\"title\":").append(jsonString(p.getTitle())).append(",");
        sb.append("\"content\":").append(jsonString(p.getContent())).append(",");
        sb.append("\"msgCategory\":").append(jsonString(p.getMsgCategory())).append(",");
        sb.append("\"link\":").append(jsonString(p.getLink())).append(",");
        sb.append("\"senderId\":").append(p.getSenderId() == null ? "null" : p.getSenderId()).append(",");
        sb.append("\"senderName\":").append(jsonString(p.getSenderName())).append(",");
        sb.append("\"createTime\":").append(jsonString(p.getCreateTime() == null ? null : p.getCreateTime().toString()));
        sb.append("}");
        return sb.toString();
    }

    private String jsonString(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    private static final class ClientSession {
        private final WebSocketSession session;
        private volatile long lastHeartbeat;

        private ClientSession(WebSocketSession session) {
            this.session = session;
            touch();
        }

        private WebSocketSession session() {
            return session;
        }

        private long lastHeartbeat() {
            return lastHeartbeat;
        }

        private void touch() {
            lastHeartbeat = System.currentTimeMillis();
        }
    }
}
