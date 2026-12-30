package com.heptanesia.gorealla.service.processor;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.NotificationProcessor;
import com.heptanesia.gorealla.service.RateLimitingService;
import com.heptanesia.gorealla.service.impl.FirebaseNotificationServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PushNotificationProcessor implements NotificationProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(PushNotificationProcessor.class);
    
    @Autowired
    private FirebaseNotificationServiceImpl firebaseNotificationService;
    
    @Autowired
    private RateLimitingService rateLimitingService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${firebase.enabled:false}")
    private boolean firebaseEnabled;
    
    @Value("${app.name:Gorealla}")
    private String appName;
    
    @Override
    public NotificationEnums.NotificationChannel getSupportedChannel() {
        return NotificationEnums.NotificationChannel.Push;
    }
    
    @Override
    public boolean processNotification(NotificationQueue notification) {
        logger.info("Processing push notification: {}", notification.getRecCode());
        
        try {
            if (!canProcess(notification)) {
                logger.warn("Cannot process push notification: {}", notification.getRecCode());
                return false;
            }
            
            // Check rate limiting
            if (rateLimitingService.isRateLimitExceeded(notification.getRecipientId(), "Push")) {
                logger.warn("Rate limit exceeded for user {} for push notifications", notification.getRecipientId());
                return false;
            }
            
            // Prepare notification data
            String title = notification.getNotificationTitle();
            String body = stripHtmlTags(notification.getNotificationContent());
            Map<String, Object> customData = buildNotificationData(notification);
            
            // Send push notification using Firebase service
            boolean success = firebaseNotificationService.sendPushNotification(
                notification.getRecipientType(),
                notification.getRecipientId(),
                title,
                body,
                customData
            );
            
            if (success) {
                // Record successful send for rate limiting
                rateLimitingService.recordNotificationSent(notification.getRecipientId(), "Push");
                logger.info("Push notification sent successfully: {}", notification.getRecCode());
            } else {
                logger.warn("Push notification failed to send: {}", notification.getRecCode());
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Error processing push notification {}: {}", notification.getRecCode(), e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean canProcess(NotificationQueue notification) {
        return firebaseEnabled && 
               firebaseNotificationService.isHealthy() &&
               notification != null && 
               NotificationEnums.NotificationChannel.Push.equals(notification.getNotificationChannel()) &&
               validateNotification(notification);
    }
    
    @Override
    public boolean validateNotification(NotificationQueue notification) {
        if (notification == null) {
            return false;
        }
        
        // Check required fields
        if (notification.getNotificationTitle() == null || notification.getNotificationTitle().trim().isEmpty()) {
            logger.warn("Push notification missing title: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getNotificationContent() == null || notification.getNotificationContent().trim().isEmpty()) {
            logger.warn("Push notification missing content: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getRecipientId() == null || notification.getRecipientId().trim().isEmpty()) {
            logger.warn("Push notification missing recipient: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getRecipientType() == null) {
            logger.warn("Push notification missing recipient type: {}", notification.getRecCode());
            return false;
        }
        
        return true;
    }
    
    @Override
    public long getEstimatedProcessingTime() {
        return 1500; // 1.5 seconds estimated for push processing
    }
    
    @Override
    public boolean isHealthy() {
        return firebaseEnabled && firebaseNotificationService.isHealthy();
    }
    
    @Override
    public String getProcessorStatus() {
        return String.format("PushProcessor{enabled=%s, firebaseHealthy=%s, healthy=%s}", 
                           firebaseEnabled, 
                           firebaseNotificationService.isHealthy(), 
                           isHealthy());
    }
    
    /**
     * Build custom data payload for push notification
     */
    private Map<String, Object> buildNotificationData(NotificationQueue notification) {
        Map<String, Object> dataPayload = new HashMap<>();
        
        // Basic notification metadata
        dataPayload.put("notificationId", notification.getRecCode());
        dataPayload.put("sourceType", notification.getSourceType().name());
        dataPayload.put("sourceId", notification.getSourceId());
        dataPayload.put("priority", notification.getNotificationPriority().name());
        dataPayload.put("timestamp", notification.getInsertDate().toString());
        dataPayload.put("batchId", notification.getBatchId());
        
        // Add priority badge for urgent notifications
        if (NotificationEnums.NotificationPriority.Urgent.equals(notification.getNotificationPriority()) ||
            NotificationEnums.NotificationPriority.High.equals(notification.getNotificationPriority())) {
            dataPayload.put("badge", "1");
            dataPayload.put("sound", "default");
        }
        
        // Parse and add custom data from notification
        if (notification.getNotificationData() != null && !notification.getNotificationData().trim().isEmpty()) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> customData = objectMapper.readValue(notification.getNotificationData(), Map.class);
                
                // Add specific fields that are useful for push notifications
                if (customData.containsKey("nodeId")) {
                    dataPayload.put("nodeId", String.valueOf(customData.get("nodeId")));
                }
                if (customData.containsKey("nodeName")) {
                    dataPayload.put("nodeName", String.valueOf(customData.get("nodeName")));
                }
                if (customData.containsKey("projectName")) {
                    dataPayload.put("projectName", String.valueOf(customData.get("projectName")));
                }
                if (customData.containsKey("entityType")) {
                    dataPayload.put("entityType", String.valueOf(customData.get("entityType")));
                }
                if (customData.containsKey("updateType")) {
                    dataPayload.put("updateType", String.valueOf(customData.get("updateType")));
                }
                if (customData.containsKey("progressChange")) {
                    dataPayload.put("progressChange", String.valueOf(customData.get("progressChange")));
                }
                if (customData.containsKey("newProgress")) {
                    dataPayload.put("newProgress", String.valueOf(customData.get("newProgress")));
                }
                if (customData.containsKey("newStatus")) {
                    dataPayload.put("newStatus", String.valueOf(customData.get("newStatus")));
                }
                
                // Add click action for deep linking
                if (customData.containsKey("nodeId")) {
                    dataPayload.put("click_action", "NODE_DETAIL");
                    dataPayload.put("target_screen", "node_detail");
                } else {
                    dataPayload.put("click_action", "NOTIFICATION_LIST");
                    dataPayload.put("target_screen", "notifications");
                }
                
            } catch (Exception e) {
                logger.warn("Failed to parse notification data for push: {}", e.getMessage());
                // Add default click action
                dataPayload.put("click_action", "NOTIFICATION_LIST");
                dataPayload.put("target_screen", "notifications");
            }
        } else {
            // Default click action when no custom data
            dataPayload.put("click_action", "NOTIFICATION_LIST");
            dataPayload.put("target_screen", "notifications");
        }
        
        return dataPayload;
    }
    
    /**
     * Remove HTML tags from text for push notifications
     */
    private String stripHtmlTags(String html) {
        if (html == null) {
            return "";
        }
        
        return html
                .replaceAll("<br\\s*/?>", " ")
                .replaceAll("<p\\s*>", "")
                .replaceAll("</p>", " ")
                .replaceAll("<[^>]+>", "")
                .replaceAll("&nbsp;", " ")
                .replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<")
                .replaceAll("&gt;", ">")
                .replaceAll("&quot;", "\"")
                .replaceAll("\\s+", " ")
                .trim();
    }
}