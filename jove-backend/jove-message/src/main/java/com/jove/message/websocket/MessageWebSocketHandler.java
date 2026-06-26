package com.jove.message.websocket;

import com.jove.message.domain.dto.MessagePushPayload;
import com.jove.message.service.SysMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private static final Map<String, WebSocketSession> USER_SESSIONS = new ConcurrentHashMap<>();

    private final SysMessageService sysMessageService;

    public MessageWebSocketHandler(@Lazy SysMessageService sysMessageService) {
        this.sysMessageService = sysMessageService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = extractUserId(session);
        if (userId != null) {
            USER_SESSIONS.put(userId, session);
            log.debug("WebSocket 连接建立: userId={}", userId);
        } else {
            try {
                session.close();
            } catch (IOException e) {
                log.warn("关闭无效 WebSocket 连接失败", e);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = extractUserId(session);
        if (userId != null) {
            USER_SESSIONS.remove(userId);
            log.debug("WebSocket 连接关闭: userId={}", userId);
        }
    }

    public void pushToUser(Long userId, MessagePushPayload payload) {
        WebSocketSession session = USER_SESSIONS.get(userId.toString());
        if (session == null || !session.isOpen()) {
            log.debug("用户 {} 不在线,跳过 WS 推送", userId);
            return;
        }
        try {
            String json = "{\"type\":\"message.push\",\"data\":" +
                    toJson(payload) + "}";
            session.sendMessage(new TextMessage(json));
        } catch (IOException e) {
            log.warn("WebSocket 推送失败: userId={}", userId, e);
            throw new RuntimeException("WebSocket push failed", e);
        }
    }

    public boolean isOnline(Long userId) {
        WebSocketSession s = USER_SESSIONS.get(userId.toString());
        return s != null && s.isOpen();
    }

    @EventListener
    public void onReceiverAck(com.jove.message.event.MessageAckEvent event) {
        // 客户端 ACK:更新 receiver pushStatus
        sysMessageService.handleAck(event.getMessageId(), event.getUserId(), event.getStatus());
    }

    private String extractUserId(WebSocketSession session) {
        Object userId = session.getAttributes().get("userId");
        return userId != null ? userId.toString() : null;
    }

    private String toJson(MessagePushPayload p) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"messageId\":").append(p.getMessageId()).append(",");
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

    private String jsonString(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        sb.append("\"");
        return sb.toString();
    }
}
