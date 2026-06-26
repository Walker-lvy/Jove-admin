package com.jove.message.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

/**
 * 消息通知事件
 * <p>
 * 发送站内信后发布此事件，用于 WebSocket 推送等异步处理。
 * </p>
 *
 * @author jove
 */
@Getter
public class MessageEvent extends ApplicationEvent {

    private final Long messageId;
    private final List<Long> userIds;
    private final String title;

    public MessageEvent(Object source, Long messageId, List<Long> userIds, String title) {
        super(source);
        this.messageId = messageId;
        this.userIds = userIds;
        this.title = title;
    }
}
