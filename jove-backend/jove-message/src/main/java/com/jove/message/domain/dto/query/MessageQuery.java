package com.jove.message.domain.dto.query;

import lombok.Data;

@Data
public class MessageQuery {

    private String title;

    private String msgCategory;

    private String sendType;

    private String sendStatus;

    private Integer isRead;

    private Long senderId;
}
