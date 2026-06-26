package com.jove.common.constants;

/**
 * 定时任务常量
 *
 * @author jove
 */
public interface ScheduleConstants {

    /** Quartz Job 唯一标识前缀 */
    String TASK_CLASS_NAME = "JOVE_TASK_";

    /** JobDataMap 中存储的任务属性 Key */
    String TASK_PROPERTIES = "TASK_PROPERTIES";

    /** 默认任务组 */
    String DEFAULT_JOB_GROUP = "DEFAULT";

    /** 允许并发 */
    int CONCURRENT_YES = 1;

    /** 禁止并发 */
    int CONCURRENT_NO = 0;
}
