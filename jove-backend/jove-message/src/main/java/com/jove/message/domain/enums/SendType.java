package com.jove.message.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SendType {

    INSTANT("instant", "立即发送"),
    SCHEDULED("scheduled", "定时发送");

    private final String code;
    private final String desc;
}
