package com.jove.common.exception;

import com.jove.common.constants.HttpStatus;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常
 * <p>
 * 在业务逻辑中主动抛出，由 GlobalExceptionHandler 统一捕获并返回结构化错误响应。
 * </p>
 *
 * @author jove
 */
@Getter
public class ServiceException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 默认错误消息 */
    public static final String DEFAULT_MESSAGE = "操作失败";

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    /**
     * 详细信息
     */
    private String detailMessage;

    public ServiceException() {
        this(HttpStatus.ERROR, DEFAULT_MESSAGE);
    }

    public ServiceException(String message) {
        this(HttpStatus.ERROR, message);
    }

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ServiceException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    public ServiceException setDetailMessage(String detailMessage) {
        this.detailMessage = detailMessage;
        return this;
    }
}
