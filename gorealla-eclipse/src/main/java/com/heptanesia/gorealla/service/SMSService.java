package com.heptanesia.gorealla.service;

import java.util.List;

public interface SMSService {
    
    /**
     * Send SMS to a phone number
     */
    void sendSMS(String phoneNumber, String message);
    
    /**
     * Send OTP SMS
     */
    void sendOTP(String phoneNumber, String otp, String purpose);
    
    /**
     * Send notification SMS to user
     */
    void sendNotificationSMS(String userId, String message);
    
    /**
     * Send bulk SMS to multiple phone numbers
     */
    void sendBulkSMS(List<String> phoneNumbers, String message);
    
    /**
     * Send task reminder SMS
     */
    void sendTaskReminderSMS(String phoneNumber, String taskName, String dueDate);
    
    /**
     * Send project update SMS
     */
    void sendProjectUpdateSMS(String phoneNumber, String projectName, String update);
    
    /**
     * Send welcome SMS
     */
    void sendWelcomeSMS(String phoneNumber, String userName);
    
    /**
     * Send password reset SMS
     */
    void sendPasswordResetSMS(String phoneNumber, String resetCode);
    
    /**
     * Get user phone number
     */
    String getUserPhoneNumber(String userId);
    
    /**
     * Validate phone number format
     */
    boolean isValidPhoneNumber(String phoneNumber);
    
    /**
     * Format phone number to standard format
     */
    String formatPhoneNumber(String phoneNumber);
}