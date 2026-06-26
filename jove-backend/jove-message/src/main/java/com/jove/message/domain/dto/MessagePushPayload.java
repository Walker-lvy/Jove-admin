package com.jove.message.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MessagePushPayload implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String type = "message.push";

    private Long messageId;

    private Long receiverId;

    private String title;

    private String content;

    private String msgCategory;

    private String link;

    private Long senderId;

    private String senderName;

    private LocalDateTime createTime;
}
