package com.suxiaomin.deepimagepai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 异步任务配置类
 * 用于配置 @Async 注解的线程池
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * 配置异步任务线程池
     */
    @Bean(name = "taskExecutor")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 核心线程数：线程池长期保持的线程数量
        executor.setCorePoolSize(4);

        // 最大线程数：线程池最多创建的线程数量
        executor.setMaxPoolSize(10);

        // 队列容量：当核心线程都在运行时，新任务会放入队列等待
        executor.setQueueCapacity(100);

        // 线程名称前缀：便于日志追踪
        executor.setThreadNamePrefix("async-task-");

        // 线程空闲时间：超过核心线程数的空闲线程存活时间（秒）
        executor.setKeepAliveSeconds(60);

        // 拒绝策略：当队列满了且线程数达到最大时的处理策略
        // CallerRunsPolicy：由调用线程处理该任务
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());

        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);

        // 等待时间：线程池关闭时最多等待任务完成的时间（秒）
        executor.setAwaitTerminationSeconds(60);

        executor.initialize();

        log.info("异步任务线程池初始化完成：coreSize={}, maxSize={}, queueCapacity={}",
                executor.getCorePoolSize(), executor.getMaxPoolSize(), executor.getQueueCapacity());

        return executor;
    }

    /**
     * 配置异步任务异常处理器
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) -> {
            log.error("异步任务执行异常 - 方法：{}，参数：{}，异常：{}",
                    method.getName(), params, throwable.getMessage(), throwable);

            // 这里可以添加告警通知逻辑
            // 例如：发送邮件、写入监控系统等
        };
    }
}
