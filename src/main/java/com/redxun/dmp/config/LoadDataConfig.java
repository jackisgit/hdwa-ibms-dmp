package com.redxun.dmp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @author abao
 * @since 2023/8/8
 * 加载数据多线程配置
 */
@Configuration
public class LoadDataConfig {
    @Bean
    public TaskExecutor loadDataExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 设置核心线程数
        executor.setCorePoolSize(10);
        // 设置最大线程数
        executor.setMaxPoolSize(20);
        // 设置队列容量
        executor.setQueueCapacity(100);
        // 设置线程名前缀
        executor.setThreadNamePrefix("loadData-");
        executor.initialize();
        return executor;
    }
}
