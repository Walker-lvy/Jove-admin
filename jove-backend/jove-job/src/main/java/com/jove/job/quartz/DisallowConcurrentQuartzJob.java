package com.jove.job.quartz;

import org.quartz.DisallowConcurrentExecution;

/**
 * 禁止并发的 Quartz Job
 *
 * @author jove
 */
@DisallowConcurrentExecution
public class DisallowConcurrentQuartzJob extends AbstractQuartzJob {
}
