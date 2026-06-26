package com.jove.message.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jove.message.domain.SysMessage;
import com.jove.message.domain.enums.SendStatus;
import com.jove.message.domain.enums.SendType;
import com.jove.message.mapper.SysMessageMapper;
import com.jove.message.service.MessagePushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Component("scheduledMessageTask")
@RequiredArgsConstructor
public class ScheduledMessageTask {

    private final SysMessageMapper sysMessageMapper;
    private final MessagePushService messagePushService;
    public void run() {
        List<SysMessage> pending = sysMessageMapper.selectList(
                new LambdaQueryWrapper<SysMessage>()
                        .select(SysMessage::getId)
                        .eq(SysMessage::getSendType, SendType.SCHEDULED)
                        .eq(SysMessage::getSendStatus, SendStatus.PENDING)
                        .le(SysMessage::getScheduledTime, LocalDateTime.now())
                        .orderByAsc(SysMessage::getScheduledTime)
        );
        if (pending.isEmpty()) {
            return;
        }
        log.info("定时消息扫描触发: {} 条", pending.size());
        for (SysMessage msg : pending) {
            try {
                messagePushService.push(msg.getId());
            } catch (Exception e) {
                log.error("定时消息推送失败: id={}", msg.getId(), e);
            }
        }
    }
}
