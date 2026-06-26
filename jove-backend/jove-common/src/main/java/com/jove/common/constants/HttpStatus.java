package com.jove.common.constants;

/**
 * 自定义 HTTP 状态码常量
 * <p>
 * 与标准 HTTP 状态码不完全一致，用于业务层面的统一响应码。
 * </p>
 *
 * @author jove
 */
public interface HttpStatus {

    /**
     * 操作成功
     */
    int SUCCESS = 200;

    /**
     * 对象创建成功
     */
    int CREATED = 201;

    /**
     * 请求已被接受
     */
    int ACCEPTED = 202;

    /**
     * 操作成功，无返回数据
     */
    int NO_CONTENT = 204;

    /**
     * 资源已被移除
     */
    int MOVED_PERM = 301;

    /**
     * 参数列表错误（缺少，格式不匹配）
     */
    int BAD_REQUEST = 400;

    /**
     * 未授权（未登录或 Token 过期）
     */
    int UNAUTHORIZED = 401;

    /**
     * 访问受限（权限不足）
     */
    int FORBIDDEN = 403;

    /**
     * 账号已锁定（登录失败次数过多）
     */
    int ACCOUNT_LOCKED = 423;

    /**
     * 须先修改密码（首次登录等）
     */
    int PASSWORD_CHANGE_REQUIRED = 428;

    /**
     * 资源、服务未找到
     */
    int NOT_FOUND = 404;

    /**
     * 系统内部错误
     */
    int ERROR = 500;

    /**
     * 接口限流
     */
    int TOO_MANY_REQUESTS = 429;

    /**
     * 警告消息
     */
    int WARN = 601;
}
