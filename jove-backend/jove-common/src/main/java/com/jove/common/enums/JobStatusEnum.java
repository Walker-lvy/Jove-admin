package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 定时任务状态
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum JobStatusEnum {

    /** 正常 */
    NORMAL(0, "正常"),

    /** 暂停 */
    PAUSE(1, "暂停");

    private final int code;
    private final String description;
}
