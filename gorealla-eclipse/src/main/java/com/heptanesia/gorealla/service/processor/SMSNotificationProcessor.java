package com.heptanesia.gorealla.service.processor;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.SMSService;
import com.heptanesia.gorealla.service.NotificationProcessor;
import com.heptanesia.gorealla.service.RateLimitingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SMSNotificationProcessor implements NotificationProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(SMSNotificationProcessor.class);
    
    @Autowired
    private SMSService smsService;
    
    @Autowired
    private RateLimitingService rateLimitingService;
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${app.name:Gorealla}")
    private String appName;
    
    // SMS character limits
    @SuppressWarnings("unused")
	private static final int SMS_MAX_LENGTH = 160;
    private static final int SMS_SAFE_LENGTH = 140; // Leave room for app signature
    
    @Override
    public NotificationEnums.NotificationChannel getSupportedChannel() {
        return NotificationEnums.NotificationChannel.SMS;
    }
    
    @Override
    public boolean processNotification(NotificationQueue notification) {
        logger.info("Processing SMS notification: {}", notification.getRecCode());
        
        try {
            if (!canProcess(notification)) {
                logger.warn("Cannot process SMS notification: {}", notification.getRecCode());
                return false;
            }
            
            // Check rate limiting
            if (rateLimitingService.isRateLimitExceeded(notification.getRecipientId(), "SMS")) {
                logger.warn("Rate limit exceeded for user {} for SMS notifications", notification.getRecipientId());
                return false;
            }
            
            // Get recipient phone number
            String recipientPhone = smsService.getUserPhoneNumber(notification.getRecipientId());
            if (recipientPhone == null || recipientPhone.isEmpty()) {
                logger.error("No phone number found for recipient: {}", notification.getRecipientId());
                return false;
            }
            
            // Validate phone number format
            if (!smsService.isValidPhoneNumber(recipientPhone)) {
                logger.error("Invalid phone number for recipient {}: {}", notification.getRecipientId(), recipientPhone);
                return false;
            }
            
            // Format SMS content
            String smsContent = formatSMSContent(notification);
            
            // Send SMS notification
            smsService.sendSMS(recipientPhone, smsContent);
            
            // Record successful send for rate limiting
            rateLimitingService.recordNotificationSent(notification.getRecipientId(), "SMS");
            
            logger.info("SMS notification sent successfully: {}", notification.getRecCode());
            return true;
            
        } catch (Exception e) {
            logger.error("Error processing SMS notification {}: {}", notification.getRecCode(), e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean canProcess(NotificationQueue notification) {
        return smsEnabled && 
               notification != null && 
               NotificationEnums.NotificationChannel.SMS.equals(notification.getNotificationChannel()) &&
               validateNotification(notification);
    }
    
    @Override
    public boolean validateNotification(NotificationQueue notification) {
        if (notification == null) {
            return false;
        }
        
        // Check required fields
        if (notification.getNotificationContent() == null || notification.getNotificationContent().trim().isEmpty()) {
            logger.warn("SMS notification missing content: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getRecipientId() == null || notification.getRecipientId().trim().isEmpty()) {
            logger.warn("SMS notification missing recipient: {}", notification.getRecCode());
            return false;
        }
        
        return true;
    }
    
    @Override
    public long getEstimatedProcessingTime() {
        return 3000; // 3 seconds estimated for SMS processing
    }
    
    @Override
    public boolean isHealthy() {
        return smsEnabled;
    }
    
    @Override
    public String getProcessorStatus() {
        return String.format("SMSProcessor{enabled=%s, healthy=%s}", smsEnabled, isHealthy());
    }
    
    /**
     * Format SMS content to fit within SMS limits
     */
    private String formatSMSContent(NotificationQueue notification) {
        String title = notification.getNotificationTitle();
        String content = notification.getNotificationContent();
        String priority = notification.getNotificationPriority() != null ? 
                         notification.getNotificationPriority().name() : "";
        
        // Remove HTML tags if present
        content = stripHtmlTags(content);
        title = stripHtmlTags(title);
        
        // Build SMS message
        StringBuilder smsMessage = new StringBuilder();
        
        // Add priority indicator for high/urgent notifications
        if (NotificationEnums.NotificationPriority.High.equals(notification.getNotificationPriority()) ||
            NotificationEnums.NotificationPriority.Urgent.equals(notification.getNotificationPriority())) {
            smsMessage.append("[").append(priority.toUpperCase()).append("] ");
        }
        
        // Add title if different from content
        if (!title.equals(content)) {
            smsMessage.append(title).append(": ");
        }
        
        // Add content
        smsMessage.append(content);
        
        // Add app signature
        String signature = " - " + appName;
        
        // Truncate if too long
        String fullMessage = smsMessage.toString();
        int maxContentLength = SMS_SAFE_LENGTH - signature.length();
        
        if (fullMessage.length() > maxContentLength) {
            fullMessage = fullMessage.substring(0, maxContentLength - 3) + "...";
        }
        
        return fullMessage + signature;
    }
    
    /**
     * Remove HTML tags from text for SMS
     */
    private String stripHtmlTags(String html) {
        if (html == null) {
            return "";
        }
        
        // Simple HTML tag removal (for basic tags)
        return html
                .replaceAll("<br\\s*/?>", "\n")
                .replaceAll("<p\\s*>", "")
                .replaceAll("</p>", "\n")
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