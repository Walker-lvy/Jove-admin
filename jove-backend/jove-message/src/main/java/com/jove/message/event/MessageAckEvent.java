package com.jove.message.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class MessageAckEvent extends ApplicationEvent {

    private final Long messageId;
    private final Long userId;
    private final String status;

    public MessageAckEvent(Object source, Long messageId, Long userId, String status) {
        super(source);
        this.messageId = messageId;
        this.userId = userId;
        this.status = status;
    }
}
