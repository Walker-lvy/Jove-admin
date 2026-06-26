package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 定时任务错失执行策略
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum JobMisfirePolicyEnum {

    /** 立即触发执行 */
    IGNORE_MISFIRES(1, "立即执行"),

    /** 触发一次执行 */
    FIRE_AND_PROCEED(2, "执行一次"),

    /** 不触发立即执行 */
    DO_NOTHING(3, "放弃执行");

    private final int code;
    private final String description;
}
