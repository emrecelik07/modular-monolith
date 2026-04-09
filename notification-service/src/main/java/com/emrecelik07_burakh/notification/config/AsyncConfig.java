package com.emrecelik07_burakh.notification.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync
public class AsyncConfig {
    // Default SimpleAsyncTaskExecutor is used.
    // For production, configure a ThreadPoolTaskExecutor bean here.
}
