package com.example.demo.config;

import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Duration;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class ThreadPoolConfig {
    @Bean("pulseAsyncExecutor")
    public ThreadPoolTaskExecutor createPulsehubAsyncExecutor(){
        ThreadPoolTaskExecutor build = new ThreadPoolTaskExecutorBuilder()
                .corePoolSize(4)
                .maxPoolSize(8)
                .queueCapacity(100)
                .keepAlive(Duration.ofSeconds(60)).build();
        build.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        build.setThreadNamePrefix("pulsehub-async");
        build.initialize();
        return build;
    }
}
