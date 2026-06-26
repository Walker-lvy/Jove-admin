package com.jove.message.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.common.utils.SecurityUtils;
import com.jove.message.domain.SysMessage;
import com.jove.message.domain.SysMessageReceiver;
import com.jove.message.domain.dto.MessageDetailVo;
import com.jove.message.domain.dto.ReceiverDetailVo;
import com.jove.message.domain.dto.SendMessageForm;
import com.jove.message.domain.dto.query.MessageQuery;
import com.jove.message.domain.enums.PushStatus;
import com.jove.message.domain.enums.ReceiverType;
import com.jove.message.domain.enums.SendStatus;
import com.jove.message.domain.enums.SendType;
import com.jove.message.mapper.SysMessageMapper;
import com.jove.message.mapper.SysMessageReceiverMapper;
import com.jove.message.service.receiver.ReceiverResolver;
import com.jove.message.service.receiver.ReceiverResolverFactory;
import com.jove.system.api.IUserLookup;
import com.jove.message.service.receiver.UserLookupGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysMessageService {

    private final SysMessageMapper sysMessageMapper;
    private final SysMessageReceiverMapper sysMessageReceiverMapper;
    private final ReceiverResolverFactory resolverFactory;
    private final MessagePushService messagePushService;
    private final UserLookupGateway userLookup;

    @Value("${jove.message.offline.limit:3}")
    private int offlineLimit;

    // ============== 创建 ==============

    /**
     * 创建并发送消息
     */
    @Transactional(rollbackFor = Exception.class)
    public Long send(SendMessageForm form) {
        validateSendForm(form);
        SysMessage msg = buildMessage(form, SendStatus.PENDING);

        // 解析接收人
        List<Long> userIds = resolveReceivers(msg);
        if (userIds.isEmpty()) {
            throw new ServiceException("未解析到任何接收人");
        }
        msg.setReceiverSnapshot(toJsonArray(userIds));
        sysMessageMapper.insert(msg);

        // 批量插入 receiver(全部 PENDING)
        batchInsertReceivers(msg.getId(), userIds);

        if (msg.getSendType() == SendType.INSTANT) {
            pushAfterCommit(msg.getId());
        }
        return msg.getId();
    }

    /**
     * 保存草稿。草稿只保存消息内容和接收人快照,不生成接收人明细。
     */
    @Transactional(rollbackFor = Exception.class)
    public Long saveDraft(SendMessageForm form) {
        validateDraftForm(form);
        SysMessage msg = buildMessage(form, SendStatus.DRAFT);
        msg.setReceiverSnapshot(toJsonArray(resolveReceivers(msg)));
        sysMessageMapper.insert(msg);
        return msg.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDraft(Long messageId, SendMessageForm form) {
        validateDraftForm(form);
        SysMessage current = sysMessageMapper.selectById(messageId);
        if (current == null) {
            throw new ServiceException("消息不存在");
        }
        if (current.getSendStatus() != SendStatus.DRAFT) {
            throw new ServiceException("只有草稿状态可编辑");
        }
        SysMessage next = buildMessage(form, SendStatus.DRAFT);
        next.setId(messageId);
        next.setSenderId(current.getSenderId());
        next.setSenderName(current.getSenderName());
        next.setCreateTime(current.getCreateTime());
        next.setReceiverSnapshot(toJsonArray(resolveReceivers(next)));
        sysMessageMapper.update(null, new LambdaUpdateWrapper<SysMessage>()
                .eq(SysMessage::getId, messageId)
                .set(SysMessage::getTitle, next.getTitle())
                .set(SysMessage::getContent, next.getContent())
                .set(SysMessage::getMsgCategory, next.getMsgCategory())
                .set(SysMessage::getLink, next.getLink())
                .set(SysMessage::getReceiverType, next.getReceiverType())
                .set(SysMessage::getReceiverValue, next.getReceiverValue())
                .set(SysMessage::getReceiverSnapshot, next.getReceiverSnapshot())
                .set(SysMessage::getSendType, next.getSendType())
                .set(SysMessage::getScheduledTime, next.getScheduledTime())
                .set(SysMessage::getUpdateTime, LocalDateTime.now()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void sendDraft(Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null) {
            throw new ServiceException("消息不存在");
        }
        if (msg.getSendStatus() != SendStatus.DRAFT) {
            throw new ServiceException("只有草稿状态可发送");
        }
        validateMessageForSend(msg);

        List<Long> userIds = parseLongArray(msg.getReceiverSnapshot());
        if (userIds.isEmpty()) {
            userIds = resolveReceivers(msg);
        }
        if (userIds.isEmpty()) {
            throw new ServiceException("未解析到任何接收人");
        }

        sysMessageReceiverMapper.delete(
                new LambdaQueryWrapper<SysMessageReceiver>().eq(SysMessageReceiver::getMessageId, messageId));
        batchInsertReceivers(messageId, userIds);
        sysMessageMapper.update(null, new LambdaUpdateWrapper<SysMessage>()
                .eq(SysMessage::getId, messageId)
                .set(SysMessage::getReceiverSnapshot, toJsonArray(userIds))
                .set(SysMessage::getSendStatus, SendStatus.PENDING)
                .set(SysMessage::getUpdateTime, LocalDateTime.now()));

        if (msg.getSendType() == SendType.INSTANT) {
            pushAfterCommit(messageId);
        }
    }

    private void pushAfterCommit(Long messageId) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            messagePushService.push(messageId);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                messagePushService.push(messageId);
            }
        });
    }

    private SysMessage buildMessage(SendMessageForm form, SendStatus status) {
        LocalDateTime now = LocalDateTime.now();
        SysMessage msg = new SysMessage();
        msg.setTitle(form.getTitle().trim());
        msg.setContent(form.getContent().trim());
        msg.setMsgCategory(form.getMsgCategory() != null ? form.getMsgCategory() : "notification");
        msg.setSenderId(SecurityUtils.getUserId());
        msg.setSenderName(SecurityUtils.getUsername());
        msg.setLink(form.getLink());
        msg.setReceiverType(form.getReceiverType() != null ? form.getReceiverType() : ReceiverType.USER);
        msg.setReceiverValue(toJsonArray(form.getReceiverIds()));
        msg.setSendType(form.getSendType() != null ? form.getSendType() : SendType.INSTANT);
        msg.setScheduledTime(msg.getSendType() == SendType.SCHEDULED ? form.getScheduledTime() : null);
        msg.setSendStatus(status);
        msg.setCreateTime(now);
        msg.setUpdateTime(now);
        return msg;
    }

    private void validateDraftForm(SendMessageForm form) {
        if (form == null || form.getTitle() == null || form.getTitle().isBlank()) {
            throw new ServiceException("消息标题不能为空");
        }
        if (form.getContent() == null || form.getContent().isBlank()) {
            throw new ServiceException("消息内容不能为空");
        }
    }

    private void validateSendForm(SendMessageForm form) {
        validateDraftForm(form);
        SysMessage msg = buildMessage(form, SendStatus.PENDING);
        validateMessageForSend(msg);
    }

    private void validateMessageForSend(SysMessage msg) {
        if (msg.getSendType() == SendType.SCHEDULED) {
            if (msg.getScheduledTime() == null) {
                throw new ServiceException("请选择定时发送时间");
            }
            if (!msg.getScheduledTime().isAfter(LocalDateTime.now())) {
                throw new ServiceException("定时发送时间必须晚于当前时间");
            }
        }
    }

    private List<Long> resolveReceivers(SysMessage msg) {
        ReceiverResolver resolver = resolverFactory.get(msg.getReceiverType());
        if (resolver == null) {
            throw new ServiceException("不支持的接收方类型: " + msg.getReceiverType());
        }
        return resolver.resolve(msg);
    }

    private void batchInsertReceivers(Long messageId, List<Long> userIds) {
        if (userIds.isEmpty()) {
            return;
        }
        List<SysMessageReceiver> rows = new ArrayList<>(userIds.size());
        for (Long uid : userIds) {
            SysMessageReceiver r = new SysMessageReceiver();
            r.setMessageId(messageId);
            r.setUserId(uid);
            r.setPushStatus(PushStatus.PENDING);
            r.setPushChannel("websocket");
            r.setIsRead(0);
            r.setIsRevoked(0);
            r.setCreateTime(LocalDateTime.now());
            rows.add(r);
        }
        sysMessageReceiverMapper.insert(rows);
    }

    // ============== ACK 处理 ==============

    public void handleAck(Long messageId, Long userId, String status) {
        if ("received".equals(status)) {
            messagePushService.markReceiverSuccess(messageId, userId);
        } else if ("rejected".equals(status)) {
            messagePushService.markReceiverFailed(messageId, userId);
        }
    }

    // ============== 管理端查询 ==============

    public PageResult<MessageDetailVo> manageList(MessageQuery query, int pageNum, int pageSize) {
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        if (query.getSenderId() != null) {
            wrapper.eq(SysMessage::getSenderId, query.getSenderId());
        }
        if (query.getTitle() != null && !query.getTitle().isBlank()) {
            wrapper.like(SysMessage::getTitle, query.getTitle());
        }
        if (query.getMsgCategory() != null && !query.getMsgCategory().isBlank()) {
            wrapper.eq(SysMessage::getMsgCategory, query.getMsgCategory());
        }
        if (query.getSendType() != null && !query.getSendType().isBlank()) {
            wrapper.eq(SysMessage::getSendType, query.getSendType());
        }
        if (query.getSendStatus() != null && !query.getSendStatus().isBlank()) {
            wrapper.eq(SysMessage::getSendStatus, query.getSendStatus());
        }
        wrapper.orderByDesc(SysMessage::getCreateTime);

        var page = sysMessageMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);

        return PageResult.of(page.getRecords().stream().map(this::toDetailVo).toList(), page.getTotal());
    }
    public MessageDetailVo manageDetail(Long id) {
        SysMessage msg = sysMessageMapper.selectById(id);
        if (msg == null) {
            throw new ServiceException("消息不存在");
        }
        return toDetailVo(msg);
    }

    private MessageDetailVo toDetailVo(SysMessage msg) {
        MessageDetailVo vo = new MessageDetailVo();
        vo.setId(msg.getId());
        vo.setTitle(msg.getTitle());
        vo.setContent(msg.getContent());
        vo.setMsgCategory(msg.getMsgCategory());
        vo.setSenderId(msg.getSenderId());
        vo.setSenderName(msg.getSenderName());
        vo.setLink(msg.getLink());
        vo.setReceiverType(msg.getReceiverType());
        vo.setReceiverIds(parseLongArray(msg.getReceiverValue()));
        vo.setSendType(msg.getSendType());
        vo.setScheduledTime(msg.getScheduledTime());
        vo.setCreateTime(msg.getCreateTime());
        vo.setUpdateTime(msg.getUpdateTime());

        // 统计
        List<SysMessageReceiver> receivers = sysMessageReceiverMapper.selectList(
                new LambdaQueryWrapper<SysMessageReceiver>().eq(SysMessageReceiver::getMessageId, msg.getId()));
        int receiverCount = receivers.isEmpty()
                ? parseLongArray(msg.getReceiverSnapshot()).size()
                : receivers.size();
        vo.setSendStatus(resolveEffectiveSendStatus(msg, receivers));
        vo.setReceiverCount(receiverCount);
        vo.setPushSuccess((int) receivers.stream().filter(r -> r.getPushStatus() == PushStatus.SUCCESS).count());
        vo.setPushPending((int) receivers.stream().filter(r -> r.getPushStatus() == PushStatus.PENDING).count());
        vo.setPushFailed((int) receivers.stream().filter(r -> r.getPushStatus() == PushStatus.FAILED).count());
        vo.setRevokedCount((int) receivers.stream().filter(r -> r.getIsRevoked() != null && r.getIsRevoked() == 1).count());
        vo.setReadCount((int) receivers.stream().filter(r -> r.getIsRead() != null && r.getIsRead() == 1).count());
        return vo;
    }

    private SendStatus resolveEffectiveSendStatus(SysMessage msg, List<SysMessageReceiver> receivers) {
        SendStatus current = msg.getSendStatus();
        if (receivers.isEmpty() || current == SendStatus.DRAFT || current == SendStatus.CANCELLED) {
            return current;
        }
        boolean hasSuccess = receivers.stream().anyMatch(r -> r.getPushStatus() == PushStatus.SUCCESS);
        boolean allFailed = receivers.stream().allMatch(r -> r.getPushStatus() == PushStatus.FAILED);
        SendStatus effective = current;
        if (hasSuccess) {
            effective = SendStatus.SENT;
        } else if (allFailed) {
            effective = SendStatus.FAILED;
        }
        if (effective != current) {
            sysMessageMapper.update(null, new LambdaUpdateWrapper<SysMessage>()
                    .eq(SysMessage::getId, msg.getId())
                    .set(SysMessage::getSendStatus, effective)
                    .set(SysMessage::getUpdateTime, LocalDateTime.now()));
        }
        return effective;
    }

    public PageResult<ReceiverDetailVo> manageReceivers(Long messageId, int pageNum, int pageSize) {
        List<SysMessageReceiver> receivers = sysMessageReceiverMapper.selectList(
                new LambdaQueryWrapper<SysMessageReceiver>().eq(SysMessageReceiver::getMessageId, messageId));
        if (receivers.isEmpty()) {
            return PageResult.of(List.of(), 0);
        }

        List<Long> userIds = receivers.stream().map(SysMessageReceiver::getUserId).toList();
        Map<Long, IUserLookup.UserSimple> userMap = userLookup.batchUserInfo(userIds).stream()
                .collect(Collectors.toMap(IUserLookup.UserSimple::getUserId, u -> u));

        List<ReceiverDetailVo> all = receivers.stream().map(r -> {
            ReceiverDetailVo v = new ReceiverDetailVo();
            v.setId(r.getId());
            v.setMessageId(r.getMessageId());
            v.setUserId(r.getUserId());
            fillMessageFields(v, r.getMessageId());
            IUserLookup.UserSimple u = userMap.get(r.getUserId());
            if (u != null) {
                v.setUsername(u.getUsername());
                v.setNickname(u.getNickname());
                v.setDeptId(u.getDeptId());
                v.setDeptName(u.getDeptName());
            }
            v.setPushStatus(r.getPushStatus());
            v.setPushChannel(r.getPushChannel());
            v.setPushTime(r.getPushTime());
            v.setIsRead(r.getIsRead());
            v.setReadTime(r.getReadTime());
            v.setIsRevoked(r.getIsRevoked());
            v.setRevokeTime(r.getRevokeTime());
            return v;
        }).toList();

        int from = Math.min((pageNum - 1) * pageSize, all.size());
        int to = Math.min(from + pageSize, all.size());
        return PageResult.of(all.subList(from, to), all.size());
    }

    // ============== 收件人端 ==============

    public PageResult<ReceiverDetailVo> inboxList(MessageQuery query, int pageNum, int pageSize, boolean isOfflinePull) {
        Long userId = SecurityUtils.getUserId();

        if (isOfflinePull) {
            return offlinePull(userId);
        }

        // 普通分页查询（保留能力，目前前端铃铛未使用）
        if (query == null) {
            query = new MessageQuery();
        }

        // 先查询匹配条件的消息ID列表（防止SQL注入）
        List<Long> filteredMsgIds = null;
        if ((query.getMsgCategory() != null && !query.getMsgCategory().isBlank())
                || (query.getTitle() != null && !query.getTitle().isBlank())) {
            LambdaQueryWrapper<SysMessage> msgWrapper = new LambdaQueryWrapper<>();
            if (query.getMsgCategory() != null && !query.getMsgCategory().isBlank()) {
                msgWrapper.eq(SysMessage::getMsgCategory, query.getMsgCategory());
            }
            if (query.getTitle() != null && !query.getTitle().isBlank()) {
                msgWrapper.like(SysMessage::getTitle, query.getTitle());
            }
            msgWrapper.select(SysMessage::getId);
            List<SysMessage> msgs = sysMessageMapper.selectList(msgWrapper);
            filteredMsgIds = msgs.stream().map(SysMessage::getId).toList();
            if (filteredMsgIds.isEmpty()) {
                return PageResult.of(List.of(), 0);
            }
        }

        LambdaQueryWrapper<SysMessageReceiver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessageReceiver::getUserId, userId);
        wrapper.eq(SysMessageReceiver::getIsRevoked, 0);
        if (query.getIsRead() != null) {
            wrapper.eq(SysMessageReceiver::getIsRead, query.getIsRead());
        }
        if (filteredMsgIds != null) {
            wrapper.in(SysMessageReceiver::getMessageId, filteredMsgIds);
        }
        wrapper.orderByDesc(SysMessageReceiver::getCreateTime);

        var page = sysMessageReceiverMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), wrapper);

        return PageResult.of(page.getRecords().stream().map(this::toInboxVo).toList(), page.getTotal());
    }

    private PageResult<ReceiverDetailVo> offlinePull(Long userId) {
        List<SysMessageReceiver> pending = sysMessageReceiverMapper.selectList(
                new LambdaQueryWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getUserId, userId)
                        .eq(SysMessageReceiver::getPushStatus, PushStatus.PENDING)
                        .eq(SysMessageReceiver::getIsRevoked, 0)
                        .orderByDesc(SysMessageReceiver::getCreateTime)
                        .last("LIMIT " + Math.max(0, offlineLimit)));

        if (pending.isEmpty()) {
            return PageResult.of(List.of(), 0);
        }

        // 立即标 success
        List<Long> ids = pending.stream().map(SysMessageReceiver::getId).toList();
        sysMessageReceiverMapper.update(null, new LambdaUpdateWrapper<SysMessageReceiver>()
                .in(SysMessageReceiver::getId, ids)
                .set(SysMessageReceiver::getPushStatus, PushStatus.SUCCESS)
                .set(SysMessageReceiver::getPushTime, LocalDateTime.now()));
        pending.stream()
                .map(SysMessageReceiver::getMessageId)
                .distinct()
                .forEach(messagePushService::refreshSendStatus);

        return PageResult.of(pending.stream().map(this::toInboxVo).toList(), pending.size());
    }

    private ReceiverDetailVo toInboxVo(SysMessageReceiver r) {
        ReceiverDetailVo v = new ReceiverDetailVo();
        v.setId(r.getId());
        v.setMessageId(r.getMessageId());
        v.setUserId(r.getUserId());
        fillMessageFields(v, r.getMessageId());
        v.setPushStatus(r.getPushStatus());
        v.setPushChannel(r.getPushChannel());
        v.setPushTime(r.getPushTime());
        v.setIsRead(r.getIsRead());
        v.setReadTime(r.getReadTime());
        v.setIsRevoked(r.getIsRevoked());
        v.setRevokeTime(r.getRevokeTime());
        return v;
    }

    public ReceiverDetailVo inboxDetail(Long receiverId) {
        Long userId = SecurityUtils.getUserId();
        SysMessageReceiver r = sysMessageReceiverMapper.selectOne(
                new LambdaQueryWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getId, receiverId)
                        .eq(SysMessageReceiver::getUserId, userId));
        if (r == null) throw new ServiceException("消息不存在或无权访问");
        return toInboxVo(r);
    }

    public long countUnread() {
        Long userId = SecurityUtils.getUserId();
        return sysMessageReceiverMapper.selectCount(
                new LambdaQueryWrapper<SysMessageReceiver>()
                        .eq(SysMessageReceiver::getUserId, userId)
                        .eq(SysMessageReceiver::getIsRead, 0)
                        .eq(SysMessageReceiver::getIsRevoked, 0));
    }

    @Transactional
    public void markRead(Long receiverId) {
        Long userId = SecurityUtils.getUserId();
        sysMessageReceiverMapper.update(null, new LambdaUpdateWrapper<SysMessageReceiver>()
                .eq(SysMessageReceiver::getId, receiverId)
                .eq(SysMessageReceiver::getUserId, userId)
                .set(SysMessageReceiver::getIsRead, 1)
                .set(SysMessageReceiver::getReadTime, LocalDateTime.now()));
    }

    @Transactional
    public void markAllRead() {
        Long userId = SecurityUtils.getUserId();
        sysMessageReceiverMapper.update(null, new LambdaUpdateWrapper<SysMessageReceiver>()
                .eq(SysMessageReceiver::getUserId, userId)
                .eq(SysMessageReceiver::getIsRead, 0)
                .set(SysMessageReceiver::getIsRead, 1)
                .set(SysMessageReceiver::getReadTime, LocalDateTime.now()));
    }

    // ============== 操作 ==============

    @Transactional
    public void cancel(Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null) throw new ServiceException("消息不存在");
        if (msg.getSendType() != SendType.SCHEDULED || msg.getSendStatus() != SendStatus.PENDING) {
            throw new ServiceException("只有待发送的定时消息可取消");
        }
        sysMessageMapper.update(null, new LambdaUpdateWrapper<SysMessage>()
                .eq(SysMessage::getId, messageId)
                .set(SysMessage::getSendStatus, SendStatus.CANCELLED)
                .set(SysMessage::getUpdateTime, LocalDateTime.now()));
    }

    @Transactional
    public void revoke(Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null) {
            throw new ServiceException("消息不存在");
        }
        if (msg.getSendStatus() != SendStatus.SENT) {
            throw new ServiceException("只有已发送消息可撤回");
        }
        sysMessageReceiverMapper.update(null, new LambdaUpdateWrapper<SysMessageReceiver>()
                .eq(SysMessageReceiver::getMessageId, messageId)
                .set(SysMessageReceiver::getIsRevoked, 1)
                .set(SysMessageReceiver::getRevokeTime, LocalDateTime.now()));
    }

    @Transactional
    public void delete(Long messageId) {
        sysMessageReceiverMapper.delete(
                new LambdaQueryWrapper<SysMessageReceiver>().eq(SysMessageReceiver::getMessageId, messageId));
        sysMessageMapper.deleteById(messageId);
    }


    private String toJsonArray(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return ids.stream().map(String::valueOf).collect(Collectors.joining(",", "[", "]"));
    }

    private List<Long> parseLongArray(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        String text = json.trim();
        if (!text.startsWith("[") || !text.endsWith("]")) {
            try {
                return List.of(Long.parseLong(text));
            } catch (NumberFormatException e) {
                return List.of();
            }
        }
        String inner = text.substring(1, text.length() - 1).trim();
        if (inner.isEmpty()) {
            return List.of();
        }
        try {
            return java.util.Arrays.stream(inner.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    private void fillMessageFields(ReceiverDetailVo vo, Long messageId) {
        SysMessage msg = sysMessageMapper.selectById(messageId);
        if (msg == null) {
            return;
        }
        vo.setTitle(msg.getTitle());
        vo.setContent(msg.getContent());
        vo.setMsgCategory(msg.getMsgCategory());
        vo.setLink(msg.getLink());
    }
}
