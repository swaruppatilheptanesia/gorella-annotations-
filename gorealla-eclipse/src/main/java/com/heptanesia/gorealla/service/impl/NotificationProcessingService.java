package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.NotificationProcessor;
import com.heptanesia.gorealla.repository.NotificationQueueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationProcessingService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationProcessingService.class);
    
    @Autowired
    private NotificationQueueRepository queueRepository;
    
    @Autowired
    private List<NotificationProcessor> processors;
    
    @Value("${notification.processing.enabled:true}")
    private boolean processingEnabled;
    
    @Value("${notification.batch.size:100}")
    private int batchSize;
    
    @Value("${notification.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    @Value("${notification.retry.delay-minutes:5}")
    private int retryDelayMinutes;
    
    // Map processors by channel for quick lookup
    private Map<NotificationEnums.NotificationChannel, NotificationProcessor> processorMap;
    
    /**
     * Initialize processor map after dependency injection
     */
    @jakarta.annotation.PostConstruct
    public void initializeProcessors() {
        processorMap = processors.stream()
                .collect(Collectors.toMap(
                    NotificationProcessor::getSupportedChannel,
                    Function.identity()
                ));
        
        logger.info("Initialized {} notification processors: {}", 
                   processorMap.size(), 
                   processorMap.keySet().stream()
                           .map(Enum::name)
                           .collect(Collectors.joining(", ")));
    }
    
    /**
     * Process all pending notifications (called by scheduler)
     */
    @Transactional
    public void processPendingNotifications() {
        if (!processingEnabled) {
            logger.debug("Notification processing is disabled");
            return;
        }
        
        logger.debug("Starting batch processing of pending notifications");
        
        // Get pending notifications ready to send
        Pageable pageable = PageRequest.of(0, batchSize);
        List<NotificationQueue> pendingNotifications = queueRepository.findPendingNotificationsReadyToSend(pageable);
        
        if (pendingNotifications.isEmpty()) {
            logger.debug("No pending notifications to process");
            return;
        }
        
        logger.info("Processing {} pending notifications", pendingNotifications.size());
        
        int successCount = 0;
        int failureCount = 0;
        
        for (NotificationQueue notification : pendingNotifications) {
            try {
                if (processNotification(notification)) {
                    successCount++;
                } else {
                    failureCount++;
                }
            } catch (Exception e) {
                logger.error("Unexpected error processing notification {}: {}", notification.getRecCode(), e.getMessage());
                markNotificationFailed(notification, "Unexpected error: " + e.getMessage());
                failureCount++;
            }
        }
        
        logger.info("Batch processing completed: {} successful, {} failed", successCount, failureCount);
    }
    
    /**
     * Process high priority notifications immediately (called by event listener)
     */
    @Transactional
    public void processHighPriorityNotifications() {
        if (!processingEnabled) {
            return;
        }
        
        logger.debug("Processing high priority notifications");
        
        List<NotificationQueue> highPriorityNotifications = queueRepository.findHighPriorityPendingNotifications();
        
        if (highPriorityNotifications.isEmpty()) {
            logger.debug("No high priority notifications to process");
            return;
        }
        
        logger.info("Processing {} high priority notifications immediately", highPriorityNotifications.size());
        
        for (NotificationQueue notification : highPriorityNotifications) {
            try {
                processNotification(notification);
            } catch (Exception e) {
                logger.error("Error processing high priority notification {}: {}", notification.getRecCode(), e.getMessage());
                markNotificationFailed(notification, "Error: " + e.getMessage());
            }
        }
    }
    
    /**
     * Process failed notifications for retry
     */
    @Transactional
    public void processFailedNotifications() {
        if (!processingEnabled) {
            return;
        }
        
        logger.debug("Processing failed notifications for retry");
        
        // Get failed notifications eligible for retry
        Pageable pageable = PageRequest.of(0, batchSize / 2); // Process fewer failed notifications
        List<NotificationQueue> failedNotifications = queueRepository.findFailedNotificationsForRetry(pageable);
        
        if (failedNotifications.isEmpty()) {
            logger.debug("No failed notifications to retry");
            return;
        }
        
        logger.info("Retrying {} failed notifications", failedNotifications.size());
        
        int retrySuccessCount = 0;
        int retryFailureCount = 0;
        
        for (NotificationQueue notification : failedNotifications) {
            try {
                // Check if enough time has passed since last attempt
                if (notification.getUpdateDate().plusMinutes(retryDelayMinutes).isAfter(LocalDateTime.now())) {
                    continue; // Skip, not enough time passed
                }
                
                if (processNotification(notification)) {
                    retrySuccessCount++;
                } else {
                    retryFailureCount++;
                }
            } catch (Exception e) {
                logger.error("Error retrying notification {}: {}", notification.getRecCode(), e.getMessage());
                markNotificationFailed(notification, "Retry error: " + e.getMessage());
                retryFailureCount++;
            }
        }
        
        logger.info("Retry processing completed: {} successful, {} failed", retrySuccessCount, retryFailureCount);
    }
    
    /**
     * Process a single notification
     */
    public boolean processNotification(NotificationQueue notification) {
        logger.debug("Processing notification: {} - Channel: {}", 
                    notification.getRecCode(), notification.getNotificationChannel());
        
        // Get appropriate processor
        NotificationProcessor processor = processorMap.get(notification.getNotificationChannel());
        if (processor == null) {
            logger.error("No processor found for channel: {}", notification.getNotificationChannel());
            markNotificationFailed(notification, "No processor available for channel: " + notification.getNotificationChannel());
            return false;
        }
        
        // Check if processor is healthy
        if (!processor.isHealthy()) {
            logger.warn("Processor for channel {} is not healthy: {}", 
                       notification.getNotificationChannel(), processor.getProcessorStatus());
            markNotificationFailed(notification, "Processor not healthy: " + processor.getProcessorStatus());
            return false;
        }
        
        // Process the notification
        boolean success = processor.processNotification(notification);
        
        if (success) {
            markNotificationSent(notification);
            logger.debug("Notification processed successfully: {}", notification.getRecCode());
        } else {
            markNotificationFailed(notification, "Processor returned false");
            logger.warn("Notification processing failed: {}", notification.getRecCode());
        }
        
        return success;
    }
    
    /**
     * Mark notification as sent successfully
     */
    private void markNotificationSent(NotificationQueue notification) {
        try {
            notification.markAsSent();
            notification.setUpdateUser("SYSTEM");
            notification.setUpdateDate(LocalDateTime.now());
            queueRepository.save(notification);
            
            logger.debug("Marked notification as sent: {}", notification.getRecCode());
        } catch (Exception e) {
            logger.error("Error marking notification as sent {}: {}", notification.getRecCode(), e.getMessage());
        }
    }
    
    /**
     * Mark notification as failed
     */
    private void markNotificationFailed(NotificationQueue notification, String errorMessage) {
        try {
            notification.markAsFailed(errorMessage);
            notification.setUpdateUser("SYSTEM");
            notification.setUpdateDate(LocalDateTime.now());
            
            // If max attempts reached, mark as permanently failed
            if (notification.getAttemptCount() >= notification.getMaxAttempts()) {
                notification.setStatus(NotificationEnums.NotificationStatus.Failed);
                logger.warn("Notification permanently failed after {} attempts: {}", 
                           notification.getAttemptCount(), notification.getRecCode());
            }
            
            queueRepository.save(notification);
            
            logger.debug("Marked notification as failed: {} - {}", notification.getRecCode(), errorMessage);
        } catch (Exception e) {
            logger.error("Error marking notification as failed {}: {}", notification.getRecCode(), e.getMessage());
        }
    }
    
    /**
     * Process expired notifications
     */
    @Transactional
    public void processExpiredNotifications() {
        if (!processingEnabled) {
            return;
        }
        
        logger.debug("Processing expired notifications");
        
        try {
            int expiredCount = queueRepository.markExpiredNotifications();
            
            if (expiredCount > 0) {
                logger.info("Marked {} notifications as expired", expiredCount);
            }
        } catch (Exception e) {
            logger.error("Error processing expired notifications: {}", e.getMessage());
        }
    }
    
    /**
     * Get processing statistics
     */
    public ProcessingStatistics getProcessingStatistics() {
        List<Object[]> statusCounts = queueRepository.countNotificationsByStatus();
        List<Object[]> channelCounts = queueRepository.countNotificationsByChannel();
        List<Object[]> healthMetrics = queueRepository.getQueueHealthMetrics();
        
        ProcessingStatistics stats = new ProcessingStatistics();
        
        // Process status counts
        for (Object[] statusCount : statusCounts) {
            String status = statusCount[0].toString();
            Long count = (Long) statusCount[1];
            stats.addStatusCount(status, count);
        }
        
        // Process channel counts
        for (Object[] channelCount : channelCounts) {
            String channel = channelCount[0].toString();
            Long count = (Long) channelCount[1];
            stats.addChannelCount(channel, count);
        }
        
        // Process health metrics
        if (!healthMetrics.isEmpty()) {
            Object[] metrics = healthMetrics.get(0);
            stats.setPendingCount((Long) metrics[0]);
            stats.setSentCount((Long) metrics[1]);
            stats.setFailedCount((Long) metrics[2]);
            stats.setExpiredCount((Long) metrics[3]);
            stats.setAverageAttempts(((Number) metrics[4]).doubleValue());
        }
        
        // Add processor status
        for (NotificationProcessor processor : processors) {
            stats.addProcessorStatus(processor.getSupportedChannel().name(), processor.getProcessorStatus());
        }
        
        return stats;
    }
    
    /**
     * Statistics container class
     */
    public static class ProcessingStatistics {
        private final Map<String, Long> statusCounts = new java.util.HashMap<>();
        private final Map<String, Long> channelCounts = new java.util.HashMap<>();
        private final Map<String, String> processorStatuses = new java.util.HashMap<>();
        
        private Long pendingCount = 0L;
        private Long sentCount = 0L;
        private Long failedCount = 0L;
        private Long expiredCount = 0L;
        private Double averageAttempts = 0.0;
        
        // Methods to add data
        public void addStatusCount(String status, Long count) { statusCounts.put(status, count); }
        public void addChannelCount(String channel, Long count) { channelCounts.put(channel, count); }
        public void addProcessorStatus(String channel, String status) { processorStatuses.put(channel, status); }
        
        // Getters
        public Map<String, Long> getStatusCounts() { return statusCounts; }
        public Map<String, Long> getChannelCounts() { return channelCounts; }
        public Map<String, String> getProcessorStatuses() { return processorStatuses; }
        
        public Long getPendingCount() { return pendingCount; }
        public void setPendingCount(Long pendingCount) { this.pendingCount = pendingCount; }
        
        public Long getSentCount() { return sentCount; }
        public void setSentCount(Long sentCount) { this.sentCount = sentCount; }
        
        public Long getFailedCount() { return failedCount; }
        public void setFailedCount(Long failedCount) { this.failedCount = failedCount; }
        
        public Long getExpiredCount() { return expiredCount; }
        public void setExpiredCount(Long expiredCount) { this.expiredCount = expiredCount; }
        
        public Double getAverageAttempts() { return averageAttempts; }
        public void setAverageAttempts(Double averageAttempts) { this.averageAttempts = averageAttempts; }
    }
}