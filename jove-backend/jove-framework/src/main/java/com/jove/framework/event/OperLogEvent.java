package com.jove.framework.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

/**
 * 操作日志事件
 * <p>
 * 由 LogAspect 发布，OperLogListener 异步消费并持久化到 sys_oper_log。
 * </p>
 *
 * @author jove
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OperLogEvent extends ApplicationEvent {

    /** 模块标题 */
    private String title;

    /** 业务类型 */
    private Integer businessType;

    /** 方法名称 */
    private String method;

    /** 请求方式 */
    private String requestMethod;

    /** 操作类别（0-其它, 1-后台, 2-手机端） */
    private Integer operatorType;

    /** 操作人员 */
    private String operName;

    /** 部门名称 */
    private String deptName;

    /** 请求URL */
    private String operUrl;

    /** 操作IP */
    private String operIp;

    /** 操作地点 */
    private String operLocation;

    /** 请求参数 */
    private String operParam;

    /** 返回结果 */
    private String jsonResult;

    /** 状态（0-正常, 1-异常） */
    private Integer status;

    /** 错误消息 */
    private String errorMsg;

    /** 操作时间 */
    private LocalDateTime operTime;

    /** 消耗时间（毫秒） */
    private Long costTime;

    public OperLogEvent(Object source) {
        super(source);
    }
}
