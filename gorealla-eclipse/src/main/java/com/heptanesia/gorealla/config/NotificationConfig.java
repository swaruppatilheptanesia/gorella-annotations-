package com.heptanesia.gorealla.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ApplicationEventMulticaster;
import org.springframework.context.event.SimpleApplicationEventMulticaster;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableScheduling
@EnableAsync
public class NotificationConfig {
    
    @Value("${spring.task.execution.pool.core-size:5}")
    private int corePoolSize;
    
    @Value("${spring.task.execution.pool.max-size:10}")
    private int maxPoolSize;
    
    @Value("${spring.task.execution.pool.queue-capacity:100}")
    private int queueCapacity;
    
    @Value("${spring.task.execution.thread-name-prefix:notification-}")
    private String threadNamePrefix;
    
    /**
     * Task executor for notification processing
     */
    @Bean(name = "taskExecutor")
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        
        // Rejection policy for when queue is full
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        
        executor.initialize();
        
        return executor;
    }
    
    /**
     * Task executor specifically for high priority notifications
     */
    @Bean(name = "highPriorityTaskExecutor")
    public TaskExecutor highPriorityTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // Smaller pool for immediate processing
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("high-priority-notification-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        
        // High priority - fail fast if overloaded
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.AbortPolicy());
        
        executor.initialize();
        
        return executor;
    }
    
    /**
     * Application event multicaster with async support
     */
    @Bean(name = "applicationEventMulticaster")
    public ApplicationEventMulticaster simpleApplicationEventMulticaster() {
        SimpleApplicationEventMulticaster eventMulticaster = new SimpleApplicationEventMulticaster();
        eventMulticaster.setTaskExecutor(taskExecutor());
        return eventMulticaster;
    }
    
    /**
     * Configuration properties bean for notification system
     */
    @Bean
    public NotificationProperties notificationProperties(
            @Value("${notification.processing.enabled:true}") boolean processingEnabled,
            @Value("${notification.batch.size:100}") int batchSize,
            @Value("${notification.retry.max-attempts:3}") int maxRetryAttempts,
            @Value("${notification.retry.delay-minutes:5}") int retryDelayMinutes,
            @Value("${notification.rate-limit.enabled:true}") boolean rateLimitEnabled,
            @Value("${notification.rate-limit.per-user-per-minute:10}") int rateLimitPerMinute,
            @Value("${notification.rate-limit.per-user-per-hour:100}") int rateLimitPerHour,
            @Value("${notification.cleanup.enabled:true}") boolean cleanupEnabled,
            @Value("${notification.cleanup.retention-days:90}") int cleanupRetentionDays,
            @Value("${notification.device-token.cleanup.enabled:true}") boolean deviceTokenCleanupEnabled,
            @Value("${notification.device-token.inactive-days:30}") int deviceTokenInactiveDays,
            @Value("${notification.device-token.max-per-user:10}") int maxDeviceTokensPerUser) {
        
        return new NotificationProperties(
            processingEnabled, batchSize, maxRetryAttempts, retryDelayMinutes,
            rateLimitEnabled, rateLimitPerMinute, rateLimitPerHour,
            cleanupEnabled, cleanupRetentionDays,
            deviceTokenCleanupEnabled, deviceTokenInactiveDays, maxDeviceTokensPerUser
        );
    }
    
    /**
     * Notification system configuration properties
     */
    public static class NotificationProperties {
        private final boolean processingEnabled;
        private final int batchSize;
        private final int maxRetryAttempts;
        private final int retryDelayMinutes;
        private final boolean rateLimitEnabled;
        private final int rateLimitPerMinute;
        private final int rateLimitPerHour;
        private final boolean cleanupEnabled;
        private final int cleanupRetentionDays;
        private final boolean deviceTokenCleanupEnabled;
        private final int deviceTokenInactiveDays;
        private final int maxDeviceTokensPerUser;
        
        public NotificationProperties(boolean processingEnabled, int batchSize, int maxRetryAttempts,
                                    int retryDelayMinutes, boolean rateLimitEnabled, int rateLimitPerMinute,
                                    int rateLimitPerHour, boolean cleanupEnabled, int cleanupRetentionDays,
                                    boolean deviceTokenCleanupEnabled, int deviceTokenInactiveDays,
                                    int maxDeviceTokensPerUser) {
            this.processingEnabled = processingEnabled;
            this.batchSize = batchSize;
            this.maxRetryAttempts = maxRetryAttempts;
            this.retryDelayMinutes = retryDelayMinutes;
            this.rateLimitEnabled = rateLimitEnabled;
            this.rateLimitPerMinute = rateLimitPerMinute;
            this.rateLimitPerHour = rateLimitPerHour;
            this.cleanupEnabled = cleanupEnabled;
            this.cleanupRetentionDays = cleanupRetentionDays;
            this.deviceTokenCleanupEnabled = deviceTokenCleanupEnabled;
            this.deviceTokenInactiveDays = deviceTokenInactiveDays;
            this.maxDeviceTokensPerUser = maxDeviceTokensPerUser;
        }
        
        // Getters
        public boolean isProcessingEnabled() { return processingEnabled; }
        public int getBatchSize() { return batchSize; }
        public int getMaxRetryAttempts() { return maxRetryAttempts; }
        public int getRetryDelayMinutes() { return retryDelayMinutes; }
        public boolean isRateLimitEnabled() { return rateLimitEnabled; }
        public int getRateLimitPerMinute() { return rateLimitPerMinute; }
        public int getRateLimitPerHour() { return rateLimitPerHour; }
        public boolean isCleanupEnabled() { return cleanupEnabled; }
        public int getCleanupRetentionDays() { return cleanupRetentionDays; }
        public boolean isDeviceTokenCleanupEnabled() { return deviceTokenCleanupEnabled; }
        public int getDeviceTokenInactiveDays() { return deviceTokenInactiveDays; }
        public int getMaxDeviceTokensPerUser() { return maxDeviceTokensPerUser; }
        
        @Override
        public String toString() {
            return String.format("NotificationProperties{processingEnabled=%s, batchSize=%d, maxRetryAttempts=%d, " +
                               "retryDelayMinutes=%d, rateLimitEnabled=%s, rateLimitPerMinute=%d, rateLimitPerHour=%d}",
                               processingEnabled, batchSize, maxRetryAttempts, retryDelayMinutes,
                               rateLimitEnabled, rateLimitPerMinute, rateLimitPerHour);
        }
    }
}