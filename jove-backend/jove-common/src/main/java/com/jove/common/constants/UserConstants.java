package com.jove.common.constants;

/**
 * 用户相关常量
 *
 * @author jove
 */
public interface UserConstants {

    /**
     * 平台内系统用户的唯一标识（超级管理员）
     */
    String SUPER_ADMIN = "admin";

    /**
     * 超级管理员角色 Key
     */
    String SUPER_ADMIN_ROLE_KEY = "admin";

    /**
     * 正常状态
     */
    String NORMAL = "0";

    /**
     * 停用状态
     */
    String DISABLE = "1";

    /**
     * 须修改密码
     */
    int MUST_CHANGE_PWD_YES = 1;

    /**
     * 无需修改密码
     */
    int MUST_CHANGE_PWD_NO = 0;

    /**
     * 删除标志（0=存在, 2=删除）
     */
    String DEL_FLAG_NORMAL = "0";
    String DEL_FLAG_DELETED = "2";

    /**
     * 是否菜单外链（0=是, 1=否）
     */
    String LINK_YES = "0";
    String LINK_NO = "1";

    /**
     * 菜单类型（M=目录, C=菜单, F=按钮）
     */
    String MENU_TYPE_DIR = "M";
    String MENU_TYPE_MENU = "C";
    String MENU_TYPE_BUTTON = "F";

    /**
     * 是否显示菜单（0=显示, 1=隐藏）
     */
    String MENU_VISIBLE = "0";
    String MENU_HIDDEN = "1";

    /**
     * 默认密码
     */
    String DEFAULT_PASSWORD = "admin123";

    /**
     * 用户名长度限制
     */
    int USERNAME_MIN_LENGTH = 2;
    int USERNAME_MAX_LENGTH = 20;

    /**
     * 密码长度限制
     */
    int PASSWORD_MIN_LENGTH = 5;
    int PASSWORD_MAX_LENGTH = 20;
}
