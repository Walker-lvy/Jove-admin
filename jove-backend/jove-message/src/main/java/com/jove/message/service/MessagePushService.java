package com.jove.message.service;

import com.jove.message.domain.SysMessage;
import com.jove.message.domain.SysMessageReceiver;
import com.jove.message.domain.dto.MessagePushPayload;
import com.jove.message.domain.enums.PushStatus;
import com.jove.message.domain.enums.SendStatus;
import com.jove.message.mapper.SysMessageMapper;
import com.jove.message.mapper.SysMessageReceiverMapper;
import com.jove.message.service.receiver.ReceiverResolverFactory;
import com.jove.message.websocket.MessageClientHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePushService {

    private final SysMessageMapper sysMessageMapper;
    private final SysMessageReceiverMapper sysMessageReceiverMapper;
    private final ReceiverResolverFactory resolverFactory;
    private final MessageClientHandler wsHandler;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 异步推送(由 scheduler / 立即发送调用)
     * 单次推送,不重试。客户端通过 ACK 确认。
     */
    @Async("messagePushExecutor")
    @Transactional(rollbackFor = Exception.class)
    public void push(Long messageId) {
        stringRedisTemplate.convertAndSend(MessagePushRedisSubscriber.CHANNEL, messageId.toString());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deliverLocal(Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null) {
            log.warn("消息不存在: {}", messageId);
            return;
        }
        if (msg.getSendStatus() == SendStatus.CANCELLED) {
            log.info("消息已取消,跳过推送: {}", messageId);
            return;
        }
        updateSendStatus(messageId, SendStatus.SENDING);
        List<Long> userIds = parseSnapshot(msg);
        if (userIds.isEmpty()) {
            updateSendStatus(messageId, SendStatus.FAILED);
            return;
        }
        for (Long uid : userIds) {
            if (!wsHandler.isOnline(uid)) {
                log.debug("用户 {} 离线,留 PENDING 等下次拉取", uid);
                continue;
            }
            try {
                MessagePushPayload payload = toPayload(msg);
                payload.setReceiverId(findReceiverId(messageId, uid));
                wsHandler.pushToUser(uid, payload);
            } catch (Exception e) {
                log.warn("WS 推送异常: userId={}", uid, e);
            }
        }
        updateSendStatus(messageId, SendStatus.SENT);
    }

    /**
     * 解析 snapshot 里的接收人 ID
     */
    public List<Long> parseSnapshot(SysMessage msg) {
        String snap = msg.getReceiverSnapshot();
        if (snap == null || snap.isBlank()) {
            return List.of();
        }
        String json = snap.trim();
        if (!json.startsWith("[")) {
            try {
                return List.of(Long.parseLong(json));
            } catch (NumberFormatException e) {
                return List.of();
            }
        }
        try {
            String inner = json.substring(1, json.length() - 1).trim();
            if (inner.isEmpty()) {
                return List.of();
            }
            return java.util.Arrays.stream(inner.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    public MessagePushPayload toPayload(SysMessage msg) {
        MessagePushPayload p = new MessagePushPayload();
        p.setMessageId(msg.getId());
        p.setTitle(msg.getTitle());
        p.setContent(msg.getContent());
        p.setMsgCategory(msg.getMsgCategory());
        p.setLink(msg.getLink());
        p.setSenderId(msg.getSenderId());
        p.setSenderName(msg.getSenderName());
        p.setCreateTime(msg.getCreateTime());
        return p;
    }

    private Long findReceiverId(Long messageId, Long userId) {
        SysMessageReceiver receiver = sysMessageReceiverMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getMessageId, messageId)
                        .eq(SysMessageReceiver::getUserId, userId)
                        .last("LIMIT 1"));
        return receiver == null ? null : receiver.getId();
    }

    @Transactional
    public void updateSendStatus(Long messageId, SendStatus status) {
        sysMessageMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SysMessage>()
                .eq(SysMessage::getId, messageId)
                .set(SysMessage::getSendStatus, status)
                .set(SysMessage::getUpdateTime, LocalDateTime.now()));
    }

    @Transactional
    public void markReceiverSuccess(Long messageId, Long userId) {
        sysMessageReceiverMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getMessageId, messageId)
                        .eq(SysMessageReceiver::getUserId, userId)
                        .set(SysMessageReceiver::getPushStatus, PushStatus.SUCCESS)
                        .set(SysMessageReceiver::getPushTime, LocalDateTime.now()));
        refreshSendStatus(messageId);
    }

    @Transactional
    public void markReceiverFailed(Long messageId, Long userId) {
        sysMessageReceiverMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getMessageId, messageId)
                        .eq(SysMessageReceiver::getUserId, userId)
                        .set(SysMessageReceiver::getPushStatus, PushStatus.FAILED));
        refreshSendStatus(messageId);
    }

    @Transactional
    public void refreshSendStatus(Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null || msg.getSendStatus() == SendStatus.CANCELLED || msg.getSendStatus() == SendStatus.DRAFT) {
            return;
        }
        List<SysMessageReceiver> receivers = sysMessageReceiverMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getMessageId, messageId));
        if (receivers.isEmpty()) {
            return;
        }
        boolean hasSuccess = receivers.stream().anyMatch(r -> r.getPushStatus() == PushStatus.SUCCESS);
        boolean allFailed = receivers.stream().allMatch(r -> r.getPushStatus() == PushStatus.FAILED);
        if (hasSuccess && msg.getSendStatus() != SendStatus.SENT) {
            updateSendStatus(messageId, SendStatus.SENT);
        } else if (allFailed && msg.getSendStatus() != SendStatus.FAILED) {
            updateSendStatus(messageId, SendStatus.FAILED);
        }
    }
}
