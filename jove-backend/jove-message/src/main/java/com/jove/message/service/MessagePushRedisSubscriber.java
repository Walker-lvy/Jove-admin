package com.jove.message.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessagePushRedisSubscriber implements MessageListener {

    public static final String CHANNEL = "jove:message:push";

    private final MessagePushService messagePushService;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            messagePushService.deliverLocal(Long.parseLong(body));
        } catch (Exception e) {
            log.warn("处理消息推送 Redis 事件失败: {}", body, e);
        }
    }
}
