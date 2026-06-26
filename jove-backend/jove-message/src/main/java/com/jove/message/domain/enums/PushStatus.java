package com.jove.message.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PushStatus {

    PENDING("pending", "待推送"),
    SUCCESS("success", "已送达"),
    FAILED("failed", "已拒绝");

    private final String code;
    private final String desc;
}
