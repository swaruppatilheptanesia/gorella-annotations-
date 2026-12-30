package com.heptanesia.gorealla.service.processor;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.Notifications;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.NotificationProcessor;
import com.heptanesia.gorealla.service.RateLimitingService;
import com.heptanesia.gorealla.repository.NotificationsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class InAppNotificationProcessor implements NotificationProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(InAppNotificationProcessor.class);
    
    @Autowired
    private NotificationsRepository notificationsRepository;
    
    @Autowired
    private RateLimitingService rateLimitingService;
    
    @Value("${notification.processing.enabled:true}")
    private boolean processingEnabled;
    
    @Override
    public NotificationEnums.NotificationChannel getSupportedChannel() {
        return NotificationEnums.NotificationChannel.InApp;
    }
    
    @Override
    public boolean processNotification(NotificationQueue notification) {
        logger.info("Processing in-app notification: {}", notification.getRecCode());
        
        try {
            if (!canProcess(notification)) {
                logger.warn("Cannot process in-app notification: {}", notification.getRecCode());
                return false;
            }
            
            // Check rate limiting
            if (rateLimitingService.isRateLimitExceeded(notification.getRecipientId(), "InApp")) {
                logger.warn("Rate limit exceeded for user {} for in-app notifications", notification.getRecipientId());
                return false;
            }
            
            // Create in-app notification record
            Notifications inAppNotification = createInAppNotification(notification);
            
            // Save to database
            notificationsRepository.save(inAppNotification);
            
            // Record successful send for rate limiting
            rateLimitingService.recordNotificationSent(notification.getRecipientId(), "InApp");
            
            logger.info("In-app notification created successfully: {}", inAppNotification.getRecCode());
            
            // TODO: If you have WebSocket/Server-Sent Events, notify connected clients here
            // notifyConnectedClients(notification.getRecipientId(), inAppNotification);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error processing in-app notification {}: {}", notification.getRecCode(), e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean canProcess(NotificationQueue notification) {
        return processingEnabled && 
               notification != null && 
               NotificationEnums.NotificationChannel.InApp.equals(notification.getNotificationChannel()) &&
               validateNotification(notification);
    }
    
    @Override
    public boolean validateNotification(NotificationQueue notification) {
        if (notification == null) {
            return false;
        }
        
        // Check required fields
        if (notification.getNotificationTitle() == null || notification.getNotificationTitle().trim().isEmpty()) {
            logger.warn("In-app notification missing title: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getNotificationContent() == null || notification.getNotificationContent().trim().isEmpty()) {
            logger.warn("In-app notification missing content: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getRecipientId() == null || notification.getRecipientId().trim().isEmpty()) {
            logger.warn("In-app notification missing recipient: {}", notification.getRecCode());
            return false;
        }
        
        return true;
    }
    
    @Override
    public long getEstimatedProcessingTime() {
        return 500; // 0.5 seconds estimated for in-app processing
    }
    
    @Override
    public boolean isHealthy() {
        return processingEnabled;
    }
    
    @Override
    public String getProcessorStatus() {
        return String.format("InAppProcessor{enabled=%s, healthy=%s}", processingEnabled, isHealthy());
    }
    
    /**
     * Create in-app notification record from queue item
     */
    private Notifications createInAppNotification(NotificationQueue queueItem) {
        Notifications notification = new Notifications();
        
        // Set RecCode
        notification.setRecCode(UUID.randomUUID().toString());
        
        // Copy data from queue
        notification.setSourceType(queueItem.getSourceType());
        notification.setSourceId(queueItem.getSourceId());
        notification.setRecipientType(queueItem.getRecipientType());
        notification.setRecipientId(queueItem.getRecipientId());
        notification.setNotificationChannel(queueItem.getNotificationChannel());
        notification.setNotificationPriority(queueItem.getNotificationPriority());
        notification.setNotificationTitle(queueItem.getNotificationTitle());
        notification.setNotificationContent(queueItem.getNotificationContent());
        notification.setNotificationData(queueItem.getNotificationData());
        
        // Set timing
        notification.setScheduledTime(queueItem.getScheduledSendTime());
        notification.setSentTime(LocalDateTime.now());
        notification.setExpiryTime(queueItem.getExpiryTime());
        
        // Set status
        notification.setStatus(Notifications.NotificationStatus.SENT);
        notification.setRetryCount(0);
        notification.setMaxRetryAttempts(queueItem.getMaxAttempts());
        
        // Set read status
        notification.setIsRead(false);
        
        // Set audit fields
        notification.setInsertUser("SYSTEM");
        notification.setInsertDate(LocalDateTime.now());
        notification.setActiveFlag(true);
        
        return notification;
    }
    
    /**
     * Notify connected clients via WebSocket/SSE (placeholder)
     * TODO: Implement when WebSocket/SSE infrastructure is available
     */
    @SuppressWarnings("unused")
    private void notifyConnectedClients(String recipientId, Notifications notification) {
        logger.debug("TODO: Notify connected clients for user: {}", recipientId);
        
        // Placeholder for real-time notification delivery
        // This would typically:
        // 1. Check if user has active WebSocket connections
        // 2. Send notification data to connected clients
        // 3. Update UI notification count/indicators
        
        // Example implementation would be:
        // webSocketService.sendToUser(recipientId, "notification", notification);
        // or
        // sseService.sendEvent(recipientId, "new-notification", notification);
    }
}