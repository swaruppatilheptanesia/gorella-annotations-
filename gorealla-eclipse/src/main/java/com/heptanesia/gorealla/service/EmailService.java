package com.heptanesia.gorealla.service;

import java.util.List;
import java.util.Map;

public interface EmailService {
    
    /**
     * Send notification email to user
     */
    void sendNotificationEmail(String userId, String subject, String message);
    
    /**
     * Send email with template
     */
    void sendTemplatedEmail(String toEmail, String templateCode, Map<String, Object> variables);
    
    /**
     * Send plain text email
     */
    void sendPlainTextEmail(String toEmail, String subject, String message);
    
    /**
     * Send HTML email
     */
    void sendHtmlEmail(String toEmail, String subject, String htmlContent);
    
    /**
     * Send email to multiple recipients
     */
    void sendBulkEmail(List<String> toEmails, String subject, String message);
    
    /**
     * Send email with attachments
     */
    void sendEmailWithAttachments(String toEmail, String subject, String message, 
            List<EmailAttachment> attachments);
    
    /**
     * Send OTP email
     */
    void sendOTPEmail(String toEmail, String otp, String purpose);
    
    /**
     * Send password reset email
     */
    void sendPasswordResetEmail(String toEmail, String resetToken);
    
    /**
     * Send welcome email
     */
    void sendWelcomeEmail(String toEmail, String userName);
    
    /**
     * Send project invitation email
     */
    void sendProjectInvitationEmail(String toEmail, String projectName, String inviterName, String invitationLink);
    
    /**
     * Send task assignment email
     */
    void sendTaskAssignmentEmail(String toEmail, String taskName, String projectName, String dueDate);
    
    /**
     * Send project status update email
     */
    void sendProjectStatusUpdateEmail(String toEmail, String projectName, String status, String details);
    
    /**
     * Get user email address
     */
    String getUserEmail(String userId);
    
    /**
     * Validate email address format
     */
    boolean isValidEmail(String email);
    
    /**
     * Email attachment helper class
     */
    class EmailAttachment {
        private String fileName;
        private byte[] content;
        private String contentType;
        
        public EmailAttachment(String fileName, byte[] content, String contentType) {
            this.fileName = fileName;
            this.content = content;
            this.contentType = contentType;
        }
        
        // Getters and setters
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public byte[] getContent() { return content; }
        public void setContent(byte[] content) { this.content = content; }
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
    }

	void sendTemplatedEmailWithSubject(String toEmail, String templateName, String subject,
			Map<String, Object> variables);

	void sendBulkTemplatedEmail(List<String> toEmails, String templateName, Map<String, Object> variables);
}