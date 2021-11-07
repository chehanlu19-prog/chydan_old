package com.sunyard.woopay.service.recon.config;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @Description 异步线程配置
 * @Author daoq.c
 * @Date 2020/07/28 12:41
 * @Version 1.0
 */
//@Configuration
public class AsyncConfig {

//    @Bean(name = "taskExecutors")
    public Executor taskExecutors() {

        //通过Runtime方法来获取当前服务器cpu内核，根据cpu内核来创建核心线程数和最大线程数
//        int threadCount = Runtime.getRuntime().availableProcessors();

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);//核心池大小
        executor.setMaxPoolSize(20);//最大线程数
        executor.setQueueCapacity(1500);//队列程度
        executor.setKeepAliveSeconds(60);//线程空闲时间
        executor.setThreadNamePrefix("task-async-");//线程前缀名称

        // 增加 TaskDecorator 属性的配置
        executor.setTaskDecorator(new ContextDecorator());
        /**
         * 配置拒绝策略
         * AbortPolicy：用于被拒绝任务的处理程序，它将抛出RejectedExecutionException
         * CallerRunsPolicy：用于被拒绝任务的处理程序，它直接在execute方法的调用线程中运行被拒绝的任务。
         * DiscardOldestPolicy：用于被拒绝任务的处理程序，它放弃最旧的未处理请求，然后重试execute。
         * DiscardPolicy：用于被拒绝任务的处理程序，默认情况下它将丢弃被拒绝的任务。
         */
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
