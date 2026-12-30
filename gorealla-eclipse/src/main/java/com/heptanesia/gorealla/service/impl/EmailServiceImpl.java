package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.service.EmailService;
import com.heptanesia.gorealla.service.NotificationTemplateService;
import com.heptanesia.gorealla.model.NotificationEnums;
import com.heptanesia.gorealla.exception.ServerErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class EmailServiceImpl implements EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private UserRepository usersRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private NotificationTemplateService templateService;
    
    @Value("${spring.mail.enabled:false}")
    private boolean emailEnabled;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.name:Gorealla}")
    private String appName;
    
    @Value("${app.base-url:http://localhost:8080}")
    private String appUrl;
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    @Override
    public void sendNotificationEmail(String userId, String subject, String message) {
        logger.info("Sending notification email to user: {}", userId);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping email notification");
            return;
        }
        
        try {
            String userEmail = getUserEmail(userId);
            if (userEmail == null || userEmail.isEmpty()) {
                logger.warn("No email address found for user: {}", userId);
                return;
            }
            
            sendHtmlEmail(userEmail, subject, formatNotificationEmail(subject, message));
            
            logger.info("Notification email sent successfully to user: {}", userId);
            
        } catch (Exception e) {
            logger.error("Error sending notification email to user {}: {}", userId, e.getMessage());
            throw new ServerErrorException("Failed to send notification email");
        }
    }
    
    @Override
    public void sendTemplatedEmail(String toEmail, String templateName, Map<String, Object> variables) {
        logger.info("Sending templated email with template: {}", templateName);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping templated email");
            return;
        }
        
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }
            
            // Process template for Email channel
            String emailContent = templateService.processTemplate(templateName, 
                    NotificationEnums.NotificationChannel.Email, variables);
            
            // Extract subject from template if it contains subject line
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
            logger.info("Templated email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            logger.error("Error sending templated email: {}", e.getMessage());
            throw new ServerErrorException("Failed to send templated email");
        }
    }
    
    @Override
    public void sendTemplatedEmailWithSubject(String toEmail, String templateName, String subject, Map<String, Object> variables) {
        logger.info("Sending templated email with custom subject: {}", subject);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping templated email");
            return;
        }
        
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }
            
            // Process template for Email channel
            String emailContent = templateService.processTemplate(templateName, 
                    NotificationEnums.NotificationChannel.Email, variables);
            
            sendHtmlEmail(toEmail, subject, emailContent);
            
            logger.info("Templated email with custom subject sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            logger.error("Error sending templated email with subject: {}", e.getMessage());
            throw new ServerErrorException("Failed to send templated email");
        }
    }
    
    @Override
    public void sendPlainTextEmail(String toEmail, String subject, String message) {
        logger.info("Sending plain text email to: {}", toEmail);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping plain text email");
            return;
        }
        
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }
            
            SimpleMailMessage messageObj = new SimpleMailMessage();
            messageObj.setFrom(fromEmail);
            messageObj.setTo(toEmail);
            messageObj.setSubject(subject);
            messageObj.setText(message);
            
            mailSender.send(messageObj);
            
            logger.info("Plain text email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            logger.error("Error sending plain text email: {}", e.getMessage());
            throw new ServerErrorException("Failed to send plain text email");
        }
    }
    
    @Override
    public void sendHtmlEmail(String toEmail, String subject, String htmlContent) {
        logger.info("Sending HTML email to: {}", toEmail);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping HTML email");
            return;
        }
        
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            
            logger.info("HTML email sent successfully to: {}", toEmail);
            
        } catch (MessagingException e) {
            logger.error("Error creating HTML email message: {}", e.getMessage());
            throw new ServerErrorException("Failed to create HTML email");
        } catch (Exception e) {
            logger.error("Error sending HTML email: {}", e.getMessage());
            throw new ServerErrorException("Failed to send HTML email");
        }
    }
    
    @Override
    public void sendBulkEmail(List<String> toEmails, String subject, String message) {
        logger.info("Sending bulk email to {} recipients", toEmails.size());
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping bulk email");
            return;
        }
        
        int successCount = 0;
        int failureCount = 0;
        
        for (String email : toEmails) {
            try {
                sendHtmlEmail(email, subject, formatNotificationEmail(subject, message));
                successCount++;
            } catch (Exception e) {
                failureCount++;
                logger.error("Failed to send email to {}: {}", email, e.getMessage());
            }
        }
        
        logger.info("Bulk email completed: {} successful, {} failed", successCount, failureCount);
    }
    
    @Override
    public void sendBulkTemplatedEmail(List<String> toEmails, String templateName, Map<String, Object> variables) {
        logger.info("Sending bulk templated email to {} recipients using template: {}", toEmails.size(), templateName);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping bulk templated email");
            return;
        }
        
        int successCount = 0;
        int failureCount = 0;
        
        // Process template once for efficiency
        try {
            String emailContent = templateService.processTemplate(templateName, 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            for (String email : toEmails) {
                try {
                    sendHtmlEmail(email, subject, body);
                    successCount++;
                } catch (Exception e) {
                    failureCount++;
                    logger.error("Failed to send templated email to {}: {}", email, e.getMessage());
                }
            }
            
            logger.info("Bulk templated email completed: {} successful, {} failed", successCount, failureCount);
            
        } catch (Exception e) {
            logger.error("Error processing template for bulk email: {}", e.getMessage());
            throw new ServerErrorException("Failed to process template for bulk email");
        }
    }
    
    @Override
    public void sendEmailWithAttachments(String toEmail, String subject, String message, 
            List<EmailAttachment> attachments) {
        logger.info("Sending email with {} attachments to: {}", attachments.size(), toEmail);
        
        if (!emailEnabled) {
            logger.warn("Email service is disabled, skipping email with attachments");
            return;
        }
        
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }
            
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(message, true);
            
            // Add attachments
            for (EmailAttachment attachment : attachments) {
                helper.addAttachment(attachment.getFileName(), 
                    () -> new java.io.ByteArrayInputStream(attachment.getContent()),
                    attachment.getContentType());
            }
            
            mailSender.send(mimeMessage);
            
            logger.info("Email with attachments sent successfully to: {}", toEmail);
            
        } catch (MessagingException e) {
            logger.error("Error creating email with attachments: {}", e.getMessage());
            throw new ServerErrorException("Failed to create email with attachments");
        } catch (Exception e) {
            logger.error("Error sending email with attachments: {}", e.getMessage());
            throw new ServerErrorException("Failed to send email with attachments");
        }
    }
    
    @Override
    public void sendOTPEmail(String toEmail, String otp, String purpose) {
        logger.info("Sending OTP email for purpose: {}", purpose);
        
        // Try to use OTP template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("otp", otp);
            variables.put("purpose", purpose);
            variables.put("appName", appName);
            variables.put("validityMinutes", "10");
            
            String emailContent = templateService.processTemplate("OTP_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("OTP template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "Your " + appName + " OTP Code";
            String htmlContent = createOTPEmailTemplate(otp, purpose);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        logger.info("Sending password reset email");
        
        String resetLink = appUrl + "/reset-password?token=" + resetToken;
        
        // Try to use template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("resetLink", resetLink);
            variables.put("appName", appName);
            variables.put("resetToken", resetToken);
            
            String emailContent = templateService.processTemplate("PASSWORD_RESET_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("Password reset template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "Password Reset Request - " + appName;
            String htmlContent = createPasswordResetEmailTemplate(resetLink);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public void sendWelcomeEmail(String toEmail, String userName) {
        logger.info("Sending welcome email to: {}", userName);
        
        // Try to use template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", userName);
            variables.put("appName", appName);
            variables.put("appUrl", appUrl);
            
            String emailContent = templateService.processTemplate("WELCOME_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("Welcome template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "Welcome to " + appName + "!";
            String htmlContent = createWelcomeEmailTemplate(userName);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public void sendProjectInvitationEmail(String toEmail, String projectName, 
            String inviterName, String invitationLink) {
        logger.info("Sending project invitation email for project: {}", projectName);
        
        // Try to use template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("projectName", projectName);
            variables.put("inviterName", inviterName);
            variables.put("invitationLink", invitationLink);
            variables.put("appName", appName);
            
            String emailContent = templateService.processTemplate("PROJECT_INVITATION_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("Project invitation template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "Project Invitation: " + projectName;
            String htmlContent = createProjectInvitationEmailTemplate(projectName, inviterName, invitationLink);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public void sendTaskAssignmentEmail(String toEmail, String taskName, String projectName, String dueDate) {
        logger.info("Sending task assignment email for task: {}", taskName);
        
        // Try to use template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("taskName", taskName);
            variables.put("projectName", projectName);
            variables.put("dueDate", dueDate);
            variables.put("appName", appName);
            variables.put("appUrl", appUrl);
            
            String emailContent = templateService.processTemplate("TASK_ASSIGNMENT_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("Task assignment template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "New Task Assignment: " + taskName;
            String htmlContent = createTaskAssignmentEmailTemplate(taskName, projectName, dueDate);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public void sendProjectStatusUpdateEmail(String toEmail, String projectName, String status, String details) {
        logger.info("Sending project status update email for project: {}", projectName);
        
        // Try to use template if available, otherwise use built-in template
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("projectName", projectName);
            variables.put("status", status);
            variables.put("details", details);
            variables.put("appName", appName);
            variables.put("appUrl", appUrl);
            
            String emailContent = templateService.processTemplate("PROJECT_STATUS_UPDATE_EMAIL", 
                    NotificationEnums.NotificationChannel.Email, variables);
            String subject = extractSubjectFromTemplate(emailContent);
            String body = extractBodyFromTemplate(emailContent);
            
            sendHtmlEmail(toEmail, subject, body);
            
        } catch (Exception e) {
            logger.warn("Project status update template not found or failed, using built-in template: {}", e.getMessage());
            
            String subject = "Project Update: " + projectName;
            String htmlContent = createProjectStatusUpdateEmailTemplate(projectName, status, details);
            sendHtmlEmail(toEmail, subject, htmlContent);
        }
    }
    
    @Override
    public String getUserEmail(String userId) {
        try {
            // Try to find user first
            return usersRepository.findById(userId)
                    .map(user -> user.getEmail())
                    .orElseGet(() -> 
                        // If not found in users, try stakeholders
                        stakeholdersRepository.findById(userId)
                                .map(stakeholder -> stakeholder.getEmail())
                                .orElse(null)
                    );
        } catch (Exception e) {
            logger.error("Error fetching email for user {}: {}", userId, e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    // Helper methods
    
    private String formatNotificationEmail(String subject, String message) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>%s</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">%s</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p>%s</p>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, subject, subject, message.replace("\n", "<br>"), appName);
    }
    
    private String createOTPEmailTemplate(String otp, String purpose) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Your OTP Code</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">Your OTP Code for %s</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0; text-align: center;">
                        <p>Your One-Time Password (OTP) is:</p>
                        <h1 style="color: #007bff; font-size: 36px; letter-spacing: 5px; margin: 20px 0;">%s</h1>
                        <p style="color: #666;">This code will expire in 10 minutes.</p>
                        <p style="color: #dc3545; font-size: 14px;">Please do not share this code with anyone.</p>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, purpose, otp, appName);
    }
    
    private String createPasswordResetEmailTemplate(String resetLink) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Password Reset Request</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">Password Reset Request</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p>You have requested to reset your password. Click the button below to reset it:</p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #007bff; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">Reset Password</a>
                        </div>
                        <p style="color: #666; font-size: 14px;">If you didn't request this password reset, please ignore this email.</p>
                        <p style="color: #666; font-size: 14px;">This link will expire in 1 hour.</p>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, resetLink, appName);
    }
    
    private String createWelcomeEmailTemplate(String userName) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Welcome to %s</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">Welcome to %s, %s!</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p>Thank you for joining %s. We're excited to have you on board!</p>
                        <p>You can now access all the features of our platform to manage your real estate development projects efficiently.</p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #28a745; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">Get Started</a>
                        </div>
                        <p>If you have any questions, feel free to contact our support team.</p>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, appName, appName, userName, appName, appUrl, appName);
    }
    
    private String createProjectInvitationEmailTemplate(String projectName, String inviterName, String invitationLink) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Project Invitation</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">You're Invited to Join a Project!</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p><strong>%s</strong> has invited you to join the project: <strong>%s</strong></p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #007bff; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">Accept Invitation</a>
                        </div>
                        <p style="color: #666; font-size: 14px;">This invitation will expire in 7 days.</p>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, inviterName, projectName, invitationLink, appName);
    }
    
    private String createTaskAssignmentEmailTemplate(String taskName, String projectName, String dueDate) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>New Task Assignment</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">New Task Assignment</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p>You have been assigned a new task:</p>
                        <ul style="list-style: none; padding: 0;">
                            <li><strong>Task:</strong> %s</li>
                            <li><strong>Project:</strong> %s</li>
                            <li><strong>Due Date:</strong> %s</li>
                        </ul>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #17a2b8; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">View Task</a>
                        </div>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, taskName, projectName, dueDate, appUrl, appName);
    }
    
    private String createProjectStatusUpdateEmailTemplate(String projectName, String status, String details) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Project Status Update</title>
            </head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background-color: #f8f9fa; padding: 20px; border-radius: 5px;">
                    <h2 style="color: #333;">Project Status Update</h2>
                    <div style="background-color: white; padding: 20px; border-radius: 5px; margin: 20px 0;">
                        <p>The status of project <strong>%s</strong> has been updated:</p>
                        <p><strong>New Status:</strong> <span style="color: #28a745;">%s</span></p>
                        <p><strong>Details:</strong> %s</p>
                        <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #6f42c1; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">View Project</a>
                        </div>
                    </div>
                    <footer style="text-align: center; color: #666; font-size: 12px;">
                        <p>This is an automated message from %s. Please do not reply to this email.</p>
                    </footer>
                </div>
            </body>
            </html>
            """, projectName, status, details, appUrl, appName);
    }
    
    private String extractSubjectFromTemplate(String template) {
        // Simple extraction - look for subject line in template
        if (template.contains("Subject:")) {
            int start = template.indexOf("Subject:") + 8;
            int end = template.indexOf("\n", start);
            if (end > start) {
                return template.substring(start, end).trim();
            }
        }
        return "Notification from " + appName;
    }
    
    private String extractBodyFromTemplate(String template) {
        // Remove subject line if present
        if (template.contains("Subject:")) {
            int bodyStart = template.indexOf("\n", template.indexOf("Subject:"));
            if (bodyStart > 0) {
                return template.substring(bodyStart + 1);
            }
        }
        return template;
    }
}