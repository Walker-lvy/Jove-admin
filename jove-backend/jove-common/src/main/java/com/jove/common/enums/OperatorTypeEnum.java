package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作者类型枚举
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum OperatorTypeEnum {

    /** 后台用户 */
    MANAGE(1, "后台用户"),

    /** 手机端用户 */
    MOBILE(2, "手机端用户");

    /** 编码 */
    private final int code;

    /** 描述 */
    private final String description;
}
