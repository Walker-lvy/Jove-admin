package com.jove.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据权限范围枚举
 *
 * @author jove
 */
@Getter
@AllArgsConstructor
public enum DataScopeEnum {

    /** 全部数据权限 */
    ALL("1", "全部数据权限"),

    /** 自定义数据权限 */
    CUSTOM("2", "自定义数据权限"),

    /** 本部门数据权限 */
    DEPT("3", "本部门数据权限"),

    /** 本部门及以下部门数据权限 */
    DEPT_AND_CHILD("4", "本部门及以下部门数据权限"),

    /** 仅本人数据权限 */
    SELF("5", "仅本人数据权限");

    /** 编码 */
    private final String code;

    /** 描述 */
    private final String description;

    /**
     * 根据 code 获取枚举
     *
     * @param code 编码
     * @return DataScopeEnum 或 null
     */
    public static DataScopeEnum of(String code) {
        for (DataScopeEnum scope : values()) {
            if (scope.getCode().equals(code)) {
                return scope;
            }
        }
        return null;
    }
}
