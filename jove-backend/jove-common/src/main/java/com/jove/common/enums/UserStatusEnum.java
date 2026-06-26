package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态枚举
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum UserStatusEnum {

    /** 正常 */
    OK("0", "正常"),

    /** 停用 */
    DISABLE("1", "停用"),

    /** 删除 */
    DELETED("2", "删除");

    /** 编码 */
    private final String code;

    /** 描述 */
    private final String description;

    /**
     * 根据 code 获取枚举
     *
     * @param code 编码
     * @return UserStatusEnum 或 null
     */
    public static UserStatusEnum of(String code) {
        for (UserStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
