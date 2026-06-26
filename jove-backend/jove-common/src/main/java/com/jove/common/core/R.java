package com.jove.common.core;

import com.jove.common.constants.HttpStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应体
 * <p>
 * 所有 API 接口的返回包装对象，前端统一判断 code == 200 为成功。
 * </p>
 *
 * @param <T> 数据类型
 * @author jove
 */
@Data
@NoArgsConstructor
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /** 默认成功消息 */
    public static final String DEFAULT_SUCCESS_MSG = "操作成功";

    /** 默认失败消息 */
    public static final String DEFAULT_FAIL_MSG = "操作失败";

    /** 状态码 */
    private int code;

    /** 消息 */
    private String msg;

    /** 数据 */
    private T data;

    private R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public static <T> R<T> ok() {
        return new R<>(HttpStatus.SUCCESS, DEFAULT_SUCCESS_MSG, null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(HttpStatus.SUCCESS, DEFAULT_SUCCESS_MSG, data);
    }

    public static <T> R<T> ok(T data, String msg) {
        return new R<>(HttpStatus.SUCCESS, msg, data);
    }

    public static <T> R<T> ok(String msg) {
        return new R<>(HttpStatus.SUCCESS, msg, null);
    }
    public static <T> R<T> fail() {
        return new R<>(HttpStatus.ERROR, DEFAULT_FAIL_MSG, null);
    }

    public static <T> R<T> fail(String msg) {
        return new R<>(HttpStatus.ERROR, msg, null);
    }

    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }
    public static <T> R<T> warn(String msg) {
        return new R<>(HttpStatus.WARN, msg, null);
    }
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return HttpStatus.SUCCESS == this.code;
    }
}
