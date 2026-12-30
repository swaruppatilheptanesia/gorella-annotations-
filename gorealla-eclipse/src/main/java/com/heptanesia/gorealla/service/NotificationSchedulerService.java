package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.processor.*;
import com.heptanesia.gorealla.repository.NotificationQueueRepository;
import com.heptanesia.gorealla.config.NotificationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class NotificationSchedulerService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationSchedulerService.class);
    
    @Autowired
    private NotificationQueueRepository notificationQueueRepository;
    
    @Autowired
    private InAppNotificationProcessor inAppProcessor;
    
    @Autowired
    private EmailNotificationProcessor emailProcessor;
    
    @Autowired
    private SMSNotificationProcessor smsProcessor;
    
    @Autowired
    private PushNotificationProcessor pushProcessor;
    
    @Autowired
    private NotificationConfig.NotificationProperties notificationProperties;
    
    private final Map<NotificationEnums.NotificationChannel, NotificationProcessor> processors;
    
    public NotificationSchedulerService() {
        // Initialize processor map (will be populated after dependency injection)
        this.processors = new java.util.HashMap<>();
    }
    
    @Autowired
    private void initializeProcessors() {
        processors.put(NotificationEnums.NotificationChannel.InApp, inAppProcessor);
        processors.put(NotificationEnums.NotificationChannel.Email, emailProcessor);
        processors.put(NotificationEnums.NotificationChannel.SMS, smsProcessor);
        processors.put(NotificationEnums.NotificationChannel.Push, pushProcessor);
    }
    
    /**
     * Main scheduled task to process pending notifications
     * Runs every 30 seconds
     */
    @Scheduled(fixedDelay = 30000, initialDelay = 10000)
    @Transactional
    public void processScheduledNotifications() {
        if (!notificationProperties.isProcessingEnabled()) {
            logger.debug("Notification processing is disabled");
            return;
        }
        
        try {
            logger.debug("Starting scheduled notification processing");
            
            // Get pending notifications ready to be sent
            List<NotificationQueue> pendingNotifications = getPendingNotifications();
            
            if (pendingNotifications.isEmpty()) {
                logger.debug("No pending notifications to process");
                return;
            }
            
            logger.info("Processing {} pending notifications", pendingNotifications.size());
            
            // Group by priority for processing order
            Map<NotificationEnums.NotificationPriority, List<NotificationQueue>> groupedByPriority = 
                pendingNotifications.stream()
                    .collect(Collectors.groupingBy(n -> 
                        n.getNotificationPriority() != null ? 
                        n.getNotificationPriority() : 
                        NotificationEnums.NotificationPriority.Normal
                    ));
            
            // Process in priority order: Urgent -> High -> Normal -> Low
            processNotificationsByPriority(groupedByPriority, NotificationEnums.NotificationPriority.Urgent);
            processNotificationsByPriority(groupedByPriority, NotificationEnums.NotificationPriority.High);
            processNotificationsByPriority(groupedByPriority, NotificationEnums.NotificationPriority.Normal);
            processNotificationsByPriority(groupedByPriority, NotificationEnums.NotificationPriority.Low);
            
        } catch (Exception e) {
            logger.error("Error in scheduled notification processing: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Process notifications for a specific priority level
     */
    private void processNotificationsByPriority(
            Map<NotificationEnums.NotificationPriority, List<NotificationQueue>> groupedNotifications,
            NotificationEnums.NotificationPriority priority) {
        
        List<NotificationQueue> notifications = groupedNotifications.get(priority);
        if (notifications == null || notifications.isEmpty()) {
            return;
        }
        
        logger.debug("Processing {} notifications with priority: {}", notifications.size(), priority);
        
        for (NotificationQueue notification : notifications) {
            try {
                processNotificationAsync(notification);
            } catch (Exception e) {
                logger.error("Error processing notification {}: {}", notification.getRecCode(), e.getMessage());
            }
        }
    }
    
    /**
     * Process individual notification asynchronously
     */
    @Async("taskExecutor")
    public CompletableFuture<Void> processNotificationAsync(NotificationQueue notification) {
        try {
            processNotification(notification);
        } catch (Exception e) {
            logger.error("Error in async notification processing for {}: {}", 
                        notification.getRecCode(), e.getMessage());
        }
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Process a single notification
     */
    @Transactional
    public void processNotification(NotificationQueue notification) {
        logger.debug("Processing notification: {} - Channel: {}", 
                    notification.getRecCode(), notification.getNotificationChannel());
        
        try {
            // Get appropriate processor
            NotificationProcessor processor = processors.get(notification.getNotificationChannel());
            
            if (processor == null) {
                logger.error("No processor found for channel: {}", notification.getNotificationChannel());
                markNotificationAsFailed(notification, "No processor available for channel");
                return;
            }
            
            // Check if processor can handle this notification
            if (!processor.canProcess(notification)) {
                logger.warn("Processor cannot handle notification: {}", notification.getRecCode());
                markNotificationAsFailed(notification, "Processor cannot handle notification");
                return;
            }
            
            // Increment attempt count
            notification.incrementAttemptCount();
            notificationQueueRepository.save(notification);
            
            // Process the notification
            boolean success = processor.processNotification(notification);
            
            if (success) {
                markNotificationAsSent(notification);
                logger.info("Notification processed successfully: {}", notification.getRecCode());
            } else {
                handleFailedNotification(notification, "Processor returned false");
            }
            
        } catch (Exception e) {
            logger.error("Error processing notification {}: {}", notification.getRecCode(), e.getMessage());
            handleFailedNotification(notification, e.getMessage());
        }
    }
    
    /**
     * Get pending notifications ready to be sent
     */
    private List<NotificationQueue> getPendingNotifications() {
        org.springframework.data.domain.Pageable pageable = 
            org.springframework.data.domain.PageRequest.of(0, notificationProperties.getBatchSize());
        
        return notificationQueueRepository.findPendingNotificationsReadyToSend(pageable);
    }
    
    /**
     * Mark notification as successfully sent
     */
    private void markNotificationAsSent(NotificationQueue notification) {
        notification.markAsSent();
        notificationQueueRepository.save(notification);
    }
    
    /**
     * Handle failed notification processing
     */
    private void handleFailedNotification(NotificationQueue notification, String errorMessage) {
        if (notification.canRetry()) {
            // Schedule for retry
            LocalDateTime nextRetry = LocalDateTime.now()
                .plusMinutes(notificationProperties.getRetryDelayMinutes());
            
            notification.setScheduledSendTime(nextRetry);
            notification.setErrorMessage(errorMessage);
            
            logger.warn("Notification {} failed, scheduling retry #{} for: {}", 
                       notification.getRecCode(), notification.getAttemptCount(), nextRetry);
            
            notificationQueueRepository.save(notification);
        } else {
            // Mark as permanently failed
            markNotificationAsFailed(notification, errorMessage);
            
            logger.error("Notification {} permanently failed after {} attempts: {}", 
                        notification.getRecCode(), notification.getAttemptCount(), errorMessage);
        }
    }
    
    /**
     * Mark notification as permanently failed
     */
    private void markNotificationAsFailed(NotificationQueue notification, String errorMessage) {
        notification.markAsFailed(errorMessage);
        notificationQueueRepository.save(notification);
    }
    
    /**
     * Scheduled task to process failed notifications for retry
     * Runs every 5 minutes
     */
    @Scheduled(fixedDelay = 300000, initialDelay = 60000)
    @Transactional
    public void processRetryNotifications() {
        if (!notificationProperties.isProcessingEnabled()) {
            return;
        }
        
        try {
            org.springframework.data.domain.Pageable pageable = 
                org.springframework.data.domain.PageRequest.of(0, 50); // Limit retry batch size
            
            List<NotificationQueue> retryNotifications = notificationQueueRepository
                .findFailedNotificationsForRetry(pageable);
            
            if (!retryNotifications.isEmpty()) {
                logger.info("Processing {} notifications for retry", retryNotifications.size());
                
                for (NotificationQueue notification : retryNotifications) {
                    // Reset status to pending for retry
                    notification.setStatus(NotificationEnums.NotificationStatus.Pending);
                    processNotificationAsync(notification);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error processing retry notifications: {}", e.getMessage());
        }
    }
    
    /**
     * Cleanup old notifications
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupOldNotifications() {
        if (!notificationProperties.isCleanupEnabled()) {
            logger.debug("Notification cleanup is disabled");
            return;
        }
        
        try {
            LocalDateTime cutoffDate = LocalDateTime.now()
                .minusDays(notificationProperties.getCleanupRetentionDays());
            
            logger.info("Starting cleanup of notifications older than: {}", cutoffDate);
            
            // Get old notifications and delete them
            List<NotificationQueue> oldNotifications = notificationQueueRepository.findOldNotifications(cutoffDate);
            int deletedCount = 0;
            
            for (NotificationQueue notification : oldNotifications) {
                notificationQueueRepository.delete(notification);
                deletedCount++;
            }
            
            // Mark expired notifications
            int expiredCount = notificationQueueRepository.markExpiredNotifications();
            
            logger.info("Cleanup completed - Deleted: {}, Expired: {}", deletedCount, expiredCount);
            
        } catch (Exception e) {
            logger.error("Error during notification cleanup: {}", e.getMessage());
        }
    }
    
    /**
     * Process high priority notifications immediately
     */
    @Async("highPriorityTaskExecutor")
    public CompletableFuture<Void> processHighPriorityNotification(NotificationQueue notification) {
        logger.info("Processing high priority notification immediately: {}", notification.getRecCode());
        
        try {
            processNotification(notification);
        } catch (Exception e) {
            logger.error("Error processing high priority notification {}: {}", 
                        notification.getRecCode(), e.getMessage());
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Get processor health status
     */
    public Map<String, Object> getProcessorHealthStatus() {
        Map<String, Object> healthStatus = new java.util.HashMap<>();
        
        for (Map.Entry<NotificationEnums.NotificationChannel, NotificationProcessor> entry : processors.entrySet()) {
            NotificationProcessor processor = entry.getValue();
            Map<String, Object> processorStatus = new java.util.HashMap<>();
            
            processorStatus.put("healthy", processor.isHealthy());
            processorStatus.put("status", processor.getProcessorStatus());
            processorStatus.put("estimatedProcessingTime", processor.getEstimatedProcessingTime());
            
            healthStatus.put(entry.getKey().name(), processorStatus);
        }
        
        return healthStatus;
    }
    
    /**
     * Get processing statistics
     */
    public Map<String, Object> getProcessingStatistics() {
        Map<String, Object> stats = new java.util.HashMap<>();
        
        // Get queue statistics using available repository methods
        List<NotificationQueue> pendingNotifications = notificationQueueRepository.findByStatusAndActiveFlag(
            NotificationEnums.NotificationStatus.Pending, true);
        
        List<Object[]> statusCounts = notificationQueueRepository.countNotificationsByStatus();
        
        stats.put("pendingCount", pendingNotifications.size());
        stats.put("processingEnabled", notificationProperties.isProcessingEnabled());
        stats.put("batchSize", notificationProperties.getBatchSize());
        
        // Add status breakdown
        Map<String, Long> statusBreakdown = new java.util.HashMap<>();
        for (Object[] statusCount : statusCounts) {
            statusBreakdown.put(statusCount[0].toString(), (Long) statusCount[1]);
        }
        stats.put("statusBreakdown", statusBreakdown);
        
        // Add channel breakdown
        List<Object[]> channelCounts = notificationQueueRepository.countNotificationsByChannel();
        Map<String, Long> channelBreakdown = new java.util.HashMap<>();
        for (Object[] channelCount : channelCounts) {
            channelBreakdown.put(channelCount[0].toString(), (Long) channelCount[1]);
        }
        stats.put("channelBreakdown", channelBreakdown);
        
        return stats;
    }
}