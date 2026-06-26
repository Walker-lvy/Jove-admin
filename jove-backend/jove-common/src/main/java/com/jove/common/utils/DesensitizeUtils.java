package com.jove.common.utils;

import cn.hutool.core.util.StrUtil;
import com.jove.common.enums.SensitiveStrategy;

/**
 * 数据脱敏工具类
 * <p>
 * 根据脱敏策略对手机号、身份证、邮箱、银行卡、地址、姓名等敏感数据进行脱敏。
 * </p>
 *
 * @author jove
 */
public class DesensitizeUtils {

    private DesensitizeUtils() {
    }

    /**
     * 根据策略脱敏
     *
     * @param value    原始值
     * @param strategy 脱敏策略
     * @return 脱敏后的值
     */
    public static String desensitize(String value, SensitiveStrategy strategy) {
        if (StrUtil.isBlank(value)) {
            return value;
        }
        return switch (strategy) {
            case PHONE -> desensitizePhone(value);
            case ID_CARD -> desensitizeIdCard(value);
            case EMAIL -> desensitizeEmail(value);
            case BANK_CARD -> desensitizeBankCard(value);
            case ADDRESS -> desensitizeAddress(value);
            case NAME -> desensitizeName(value);
        };
    }

    /**
     * 手机号脱敏：138****5678
     */
    public static String desensitizePhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 身份证脱敏：110***********5678
     */
    public static String desensitizeIdCard(String idCard) {
        if (StrUtil.isBlank(idCard) || idCard.length() < 7) {
            return idCard;
        }
        return idCard.substring(0, 3) + StrUtil.repeat('*', idCard.length() - 7) + idCard.substring(idCard.length() - 4);
    }

    /**
     * 邮箱脱敏：a****@gmail.com
     */
    public static String desensitizeEmail(String email) {
        if (StrUtil.isBlank(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + StrUtil.repeat('*', atIndex - 1) + email.substring(atIndex);
    }

    /**
     * 银行卡脱敏：6222 **** **** 1234
     */
    public static String desensitizeBankCard(String bankCard) {
        if (StrUtil.isBlank(bankCard) || bankCard.length() < 8) {
            return bankCard;
        }
        String clean = bankCard.replaceAll("\\s", "");
        return clean.substring(0, 4) + " **** **** " + clean.substring(clean.length() - 4);
    }

    /**
     * 地址脱敏：北京市朝阳区****
     */
    public static String desensitizeAddress(String address) {
        if (StrUtil.isBlank(address) || address.length() <= 6) {
            return address;
        }
        return address.substring(0, address.length() - 4) + "****";
    }

    /**
     * 姓名脱敏：张*三（两字：张*，三字及以上：张*三）
     */
    public static String desensitizeName(String name) {
        if (StrUtil.isBlank(name)) {
            return name;
        }
        if (name.length() <= 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + StrUtil.repeat('*', name.length() - 2) + name.charAt(name.length() - 1);
    }
}
