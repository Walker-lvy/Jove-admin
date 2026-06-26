package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用是否枚举
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum YesNoEnum {

    /** 是 */
    YES("Y", "是"),

    /** 否 */
    NO("N", "否");

    /** 编码 */
    private final String code;

    /** 描述 */
    private final String description;

    /**
     * 判断是否为"是"
     *
     * @param code 编码
     * @return true=是
     */
    public static boolean isYes(String code) {
        return YES.getCode().equals(code);
    }
}
