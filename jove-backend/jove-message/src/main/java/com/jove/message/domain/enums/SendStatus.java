package com.jove.message.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SendStatus {

    DRAFT("draft", "草稿"),
    PENDING("pending", "待发送"),
    SENDING("sending", "发送中"),
    SENT("sent", "已发送"),
    CANCELLED("cancelled", "已取消"),
    FAILED("failed", "失败");

    private final String code;
    private final String desc;
}
