package com.heptanesia.gorealla.service.processor;

import com.heptanesia.gorealla.model.NotificationQueue;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.service.EmailService;
import com.heptanesia.gorealla.service.NotificationProcessor;
import com.heptanesia.gorealla.service.RateLimitingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationProcessor implements NotificationProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationProcessor.class);
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private RateLimitingService rateLimitingService;
    
    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;
    
    @Override
    public NotificationEnums.NotificationChannel getSupportedChannel() {
        return NotificationEnums.NotificationChannel.Email;
    }
    
    @Override
    public boolean processNotification(NotificationQueue notification) {
        logger.info("Processing email notification: {}", notification.getRecCode());
        
        try {
            if (!canProcess(notification)) {
                logger.warn("Cannot process email notification: {}", notification.getRecCode());
                return false;
            }
            
            // Check rate limiting
            if (rateLimitingService.isRateLimitExceeded(notification.getRecipientId(), "Email")) {
                logger.warn("Rate limit exceeded for user {} for email notifications", notification.getRecipientId());
                return false;
            }
            
            // Get recipient email
            String recipientEmail = emailService.getUserEmail(notification.getRecipientId());
            if (recipientEmail == null || recipientEmail.isEmpty()) {
                logger.error("No email address found for recipient: {}", notification.getRecipientId());
                return false;
            }
            
            // Validate email format
            if (!emailService.isValidEmail(recipientEmail)) {
                logger.error("Invalid email address for recipient {}: {}", notification.getRecipientId(), recipientEmail);
                return false;
            }
            
            // Send email notification
            emailService.sendHtmlEmail(
                recipientEmail, 
                notification.getNotificationTitle(), 
                formatEmailContent(notification)
            );
            
            // Record successful send for rate limiting
            rateLimitingService.recordNotificationSent(notification.getRecipientId(), "Email");
            
            logger.info("Email notification sent successfully: {}", notification.getRecCode());
            return true;
            
        } catch (Exception e) {
            logger.error("Error processing email notification {}: {}", notification.getRecCode(), e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean canProcess(NotificationQueue notification) {
        return emailEnabled && 
               notification != null && 
               NotificationEnums.NotificationChannel.Email.equals(notification.getNotificationChannel()) &&
               validateNotification(notification);
    }
    
    @Override
    public boolean validateNotification(NotificationQueue notification) {
        if (notification == null) {
            return false;
        }
        
        // Check required fields
        if (notification.getNotificationTitle() == null || notification.getNotificationTitle().trim().isEmpty()) {
            logger.warn("Email notification missing title: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getNotificationContent() == null || notification.getNotificationContent().trim().isEmpty()) {
            logger.warn("Email notification missing content: {}", notification.getRecCode());
            return false;
        }
        
        if (notification.getRecipientId() == null || notification.getRecipientId().trim().isEmpty()) {
            logger.warn("Email notification missing recipient: {}", notification.getRecCode());
            return false;
        }
        
        return true;
    }
    
    @Override
    public long getEstimatedProcessingTime() {
        return 2000; // 2 seconds estimated for email processing
    }
    
    @Override
    public boolean isHealthy() {
        return emailEnabled;
    }
    
    @Override
    public String getProcessorStatus() {
        return String.format("EmailProcessor{enabled=%s, healthy=%s}", emailEnabled, isHealthy());
    }
    
    /**
     * Format email content with proper HTML structure
     */
    private String formatEmailContent(NotificationQueue notification) {
        String content = notification.getNotificationContent();
        
        // If content is already HTML, return as is
        if (content.trim().toLowerCase().startsWith("<!doctype") || 
            content.trim().toLowerCase().startsWith("<html")) {
            return content;
        }
        
        // Otherwise, wrap in basic HTML template
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>%s</title>
                <style>
                    body { font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; }
                    .header { background-color: #f8f9fa; padding: 20px; border-radius: 5px 5px 0 0; }
                    .content { background-color: white; padding: 20px; border: 1px solid #dee2e6; }
                    .footer { background-color: #f8f9fa; padding: 15px; border-radius: 0 0 5px 5px; text-align: center; color: #666; font-size: 12px; }
                    .priority-high { border-left: 4px solid #dc3545; }
                    .priority-urgent { border-left: 4px solid #fd7e14; background-color: #fff3cd; }
                </style>
            </head>
            <body>
                <div class="email-container %s">
                    <div class="header">
                        <h2 style="color: #333; margin: 0;">%s</h2>
                    </div>
                    <div class="content">
                        %s
                    </div>
                    <div class="footer">
                        <p>This is an automated message from Gorealla. Please do not reply to this email.</p>
                        <p>Priority: %s | Sent: %s</p>
                    </div>
                </div>
            </body>
            </html>
            """, 
            notification.getNotificationTitle(),
            getPriorityClass(notification.getNotificationPriority()),
            notification.getNotificationTitle(),
            content.replace("\n", "<br>"),
            notification.getNotificationPriority() != null ? notification.getNotificationPriority().name() : "Normal",
            java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }
    
    private String getPriorityClass(NotificationEnums.NotificationPriority priority) {
        if (priority == null) {
            return "";
        }
        
        return switch (priority) {
            case High -> "priority-high";
            case Urgent -> "priority-urgent";
            default -> "";
        };
    }
}