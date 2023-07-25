package com.redxun.dmp.config;

import com.redxun.common.config.DefaultAsycTaskConfig;
import org.springframework.context.annotation.Configuration;

/**
 * @author abao
 * @Async quartz 需要使用
 * @since 2023-07-17
 * 线程池配置、启用异步
 */
@Configuration
public class AsycTaskExecutorConfig extends DefaultAsycTaskConfig {

}
