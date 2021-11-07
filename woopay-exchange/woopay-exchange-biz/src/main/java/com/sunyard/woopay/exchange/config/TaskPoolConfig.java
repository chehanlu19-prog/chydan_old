package com.sunyard.woopay.exchange.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/25 14:29
 * @Version : 1.0
 */
@EnableAsync
@Configuration
public class TaskPoolConfig {

	@Value("${pool.size}")
	private int poolSize;

	@Value("${pool.threadName.prefix}")
	private String threadNamePrefix;

	@Value("${pool.waitTime}")
	private int waitTime;

	@Value("${pool.auto.shutdown}")
	private boolean isShutdown;

	@Bean("taskExecutor")
	public Executor taskExecutor() {
		ThreadPoolTaskScheduler executor = new ThreadPoolTaskScheduler();
		//线程池线程数量
		executor.setPoolSize(poolSize);
		executor.setThreadNamePrefix(threadNamePrefix);
		executor.setWaitForTasksToCompleteOnShutdown(isShutdown);
		executor.setAwaitTerminationSeconds(waitTime);
		return executor;
	}
}
