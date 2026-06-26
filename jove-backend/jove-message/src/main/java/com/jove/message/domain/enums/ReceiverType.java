package com.jove.message.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReceiverType {

    ALL("all", "全部用户"),
    USER("user", "指定用户"),
    DEPT("dept", "指定部门");

    private final String code;
    private final String desc;
}
