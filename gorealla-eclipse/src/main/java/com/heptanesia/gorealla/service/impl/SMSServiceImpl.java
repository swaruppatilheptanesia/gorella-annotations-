package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.service.SMSService;
import com.heptanesia.gorealla.exception.ServerErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class SMSServiceImpl implements SMSService {
    
    private static final Logger logger = LoggerFactory.getLogger(SMSServiceImpl.class);
    
    @Autowired
    private UserRepository usersRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${sms.provider:dummy}")
    private String smsProvider;
    
    @Value("${sms.api.key:}")
    private String smsApiKey;
    
    @Value("${sms.sender.id:GOREALLA}")
    private String smsSenderId;
    
    @Value("${app.name:Gorealla}")
    private String appName;
    
    // Phone number validation pattern
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+]?[1-9]\\d{1,14}$" // E.164 format
    );
    
    @Override
    public void sendSMS(String phoneNumber, String message) {
        logger.info("Sending SMS to: {}", maskPhoneNumber(phoneNumber));
        
        if (!smsEnabled) {
            logger.warn("SMS service is disabled, skipping SMS");
            return;
        }
        
        try {
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber);
            }
            
            // Truncate message if too long (SMS limit is typically 160 characters)
            String smsMessage = truncateMessage(message, 160);
            
            // Call the appropriate SMS provider
            switch (smsProvider.toLowerCase()) {
                case "twilio":
                    sendViaTwilio(phoneNumber, smsMessage);
                    break;
                case "aws_sns":
                    sendViaAWSSNS(phoneNumber, smsMessage);
                    break;
                case "nexmo":
                    sendViaNexmo(phoneNumber, smsMessage);
                    break;
                case "dummy":
                default:
                    sendViaDummyProvider(phoneNumber, smsMessage);
                    break;
            }
            
            logger.info("SMS sent successfully to: {}", maskPhoneNumber(phoneNumber));
            
        } catch (Exception e) {
            logger.error("Error sending SMS to {}: {}", maskPhoneNumber(phoneNumber), e.getMessage());
            throw new ServerErrorException("Failed to send SMS");
        }
    }
    
    @Override
    public void sendOTP(String phoneNumber, String otp, String purpose) {
        logger.info("Sending OTP SMS for purpose: {}", purpose);
        
        String message = String.format(
            "Your %s OTP is: %s. Valid for 10 minutes. Do not share this code with anyone. - %s",
            purpose, otp, appName
        );
        
        sendSMS(phoneNumber, message);
    }
    
    @Override
    public void sendNotificationSMS(String userId, String message) {
        logger.info("Sending notification SMS to user: {}", userId);
        
        try {
            String phoneNumber = getUserPhoneNumber(userId);
            if (phoneNumber == null || phoneNumber.isEmpty()) {
                logger.warn("No phone number found for user: {}", userId);
                return;
            }
            
            String smsMessage = String.format("%s - %s", message, appName);
            sendSMS(phoneNumber, smsMessage);
            
        } catch (Exception e) {
            logger.error("Error sending notification SMS to user {}: {}", userId, e.getMessage());
            throw new ServerErrorException("Failed to send notification SMS");
        }
    }
    
    @Override
    public void sendBulkSMS(List<String> phoneNumbers, String message) {
        logger.info("Sending bulk SMS to {} recipients", phoneNumbers.size());
        
        if (!smsEnabled) {
            logger.warn("SMS service is disabled, skipping bulk SMS");
            return;
        }
        
        int successCount = 0;
        int failureCount = 0;
        
        for (String phoneNumber : phoneNumbers) {
            try {
                sendSMS(phoneNumber, message);
                successCount++;
            } catch (Exception e) {
                failureCount++;
                logger.error("Failed to send SMS to {}: {}", maskPhoneNumber(phoneNumber), e.getMessage());
            }
        }
        
        logger.info("Bulk SMS completed: {} successful, {} failed", successCount, failureCount);
    }
    
    @Override
    public void sendTaskReminderSMS(String phoneNumber, String taskName, String dueDate) {
        String message = String.format(
            "Task Reminder: '%s' is due on %s. Please complete it on time. - %s",
            taskName, dueDate, appName
        );
        
        sendSMS(phoneNumber, message);
    }
    
    @Override
    public void sendProjectUpdateSMS(String phoneNumber, String projectName, String update) {
        String message = String.format(
            "Project Update for '%s': %s - %s",
            projectName, update, appName
        );
        
        sendSMS(phoneNumber, message);
    }
    
    @Override
    public void sendWelcomeSMS(String phoneNumber, String userName) {
        String message = String.format(
            "Welcome to %s, %s! Your account has been activated successfully. Start managing your projects today!",
            appName, userName
        );
        
        sendSMS(phoneNumber, message);
    }
    
    @Override
    public void sendPasswordResetSMS(String phoneNumber, String resetCode) {
        String message = String.format(
            "Your password reset code is: %s. Valid for 15 minutes. Do not share this code. - %s",
            resetCode, appName
        );
        
        sendSMS(phoneNumber, message);
    }
    
    @Override
    public String getUserPhoneNumber(String userId) {
        try {
            // Try to find user first
            return usersRepository.findById(userId)
                    .map(user -> user.getMobile())
                    .orElseGet(() -> 
                        // If not found in users, try stakeholders
                        stakeholdersRepository.findById(userId)
                                .map(stakeholder -> stakeholder.getPhone())
                                .orElse(null)
                    );
        } catch (Exception e) {
            logger.error("Error fetching phone number for user {}: {}", userId, e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        // Remove spaces and common separators
        String cleanNumber = phoneNumber.replaceAll("[\\s\\-\\(\\)]", "");
        
        return PHONE_PATTERN.matcher(cleanNumber).matches();
    }
    
    @Override
    public String formatPhoneNumber(String phoneNumber) {
        if (!isValidPhoneNumber(phoneNumber)) {
            return phoneNumber;
        }
        
        // Remove all non-digit characters except +
        String cleaned = phoneNumber.replaceAll("[^+\\d]", "");
        
        // Add + if not present and number doesn't start with 00
        if (!cleaned.startsWith("+") && !cleaned.startsWith("00")) {
            cleaned = "+" + cleaned;
        }
        
        return cleaned;
    }
    
    // SMS Provider Implementation Methods
    
    private void sendViaTwilio(String phoneNumber, String message) {
        logger.info("Sending SMS via Twilio (DUMMY implementation)");
        
        // TODO: Implement actual Twilio integration
        // This is a placeholder implementation
        
        try {
            // Simulate API call delay
            Thread.sleep(100);
            
            // Log the simulated request
            logger.info("Twilio SMS API call simulated - To: {}, Message: {}", 
                    maskPhoneNumber(phoneNumber), message.substring(0, Math.min(message.length(), 50)) + "...");
            
            // Simulate successful response
            logger.info("Twilio SMS sent successfully (simulated)");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServerErrorException("SMS sending interrupted");
        }
    }
    
    private void sendViaAWSSNS(String phoneNumber, String message) {
        logger.info("Sending SMS via AWS SNS (DUMMY implementation)");
        
        // TODO: Implement actual AWS SNS integration
        // This is a placeholder implementation
        
        try {
            // Simulate API call delay
            Thread.sleep(150);
            
            // Log the simulated request
            logger.info("AWS SNS SMS API call simulated - To: {}, Message: {}", 
                    maskPhoneNumber(phoneNumber), message.substring(0, Math.min(message.length(), 50)) + "...");
            
            // Simulate successful response
            logger.info("AWS SNS SMS sent successfully (simulated)");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServerErrorException("SMS sending interrupted");
        }
    }
    
    private void sendViaNexmo(String phoneNumber, String message) {
        logger.info("Sending SMS via Nexmo/Vonage (DUMMY implementation)");
        
        // TODO: Implement actual Nexmo/Vonage integration
        // This is a placeholder implementation
        
        try {
            // Simulate API call delay
            Thread.sleep(120);
            
            // Log the simulated request
            logger.info("Nexmo SMS API call simulated - To: {}, Message: {}", 
                    maskPhoneNumber(phoneNumber), message.substring(0, Math.min(message.length(), 50)) + "...");
            
            // Simulate successful response
            logger.info("Nexmo SMS sent successfully (simulated)");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServerErrorException("SMS sending interrupted");
        }
    }
    
    private void sendViaDummyProvider(String phoneNumber, String message) {
        logger.info("Sending SMS via DUMMY provider");
        
        // This is a dummy implementation for testing/development
        try {
            // Simulate API call delay
            Thread.sleep(50);
            
            // Log the complete dummy SMS
            logger.info("=== DUMMY SMS ===");
            logger.info("To: {}", maskPhoneNumber(phoneNumber));
            logger.info("From: {}", smsSenderId);
            logger.info("Message: {}", message);
            logger.info("Provider: DUMMY");
            logger.info("Timestamp: {}", java.time.LocalDateTime.now());
            logger.info("Status: DELIVERED (simulated)");
            logger.info("================");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServerErrorException("SMS sending interrupted");
        }
    }
    
    // Helper methods
    
    private String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 4) {
            return "***";
        }
        
        String masked = phoneNumber.substring(0, 3) + "***" + 
                       phoneNumber.substring(Math.max(3, phoneNumber.length() - 2));
        return masked;
    }
    
    private String truncateMessage(String message, int maxLength) {
        if (message == null) {
            return "";
        }
        
        if (message.length() <= maxLength) {
            return message;
        }
        
        // Truncate and add ellipsis, but ensure we don't exceed maxLength
        return message.substring(0, maxLength - 3) + "...";
    }
}