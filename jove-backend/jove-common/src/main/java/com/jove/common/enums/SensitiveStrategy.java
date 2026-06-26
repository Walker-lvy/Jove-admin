package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据脱敏策略枚举
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum SensitiveStrategy {

    /** 手机号脱敏：138****5678 */
    PHONE("手机号"),

    /** 身份证脱敏：110***********5678 */
    ID_CARD("身份证"),

    /** 邮箱脱敏：a****@gmail.com */
    EMAIL("邮箱"),

    /** 银行卡脱敏：6222 **** **** 1234 */
    BANK_CARD("银行卡"),

    /** 地址脱敏：北京市朝阳区**** */
    ADDRESS("地址"),

    /** 姓名脱敏：张*三 */
    NAME("姓名");

    /** 描述 */
    private final String description;
}
