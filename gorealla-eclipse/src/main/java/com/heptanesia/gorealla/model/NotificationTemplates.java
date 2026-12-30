package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "NotificationTemplates", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_template_name_channel", columnNames = {"TemplateName", "NotificationChannel"})
    },
    indexes = {
        @Index(name = "idx_template_type", columnList = "TemplateType,NotificationChannel"),
        @Index(name = "idx_system_templates", columnList = "IsSystemTemplate,IsActive"),
        @Index(name = "idx_template_usage", columnList = "UsageCount DESC,IsActive")
    })
public class NotificationTemplates extends BaseEntity {

    @Column(name = "TemplateName", length = 100, nullable = false)
    @NotBlank(message = "Template name is required")
    @Size(max = 100, message = "Template name must not exceed 100 characters")
    private String templateName;

    @Column(name = "TemplateType", length = 50, nullable = false)
    @NotBlank(message = "Template type is required")
    @Size(max = 50, message = "Template type must not exceed 50 characters")
    private String templateType; // NodeProgress, StatusChange, Assignment, etc.

    @Enumerated(EnumType.STRING)
    @Column(name = "NotificationChannel", length = 20, nullable = false)
    @NotNull(message = "Notification channel is required")
    private NotificationEnums.NotificationChannel notificationChannel;

    // Template content
    @Column(name = "SubjectTemplate", columnDefinition = "TEXT")
    private String subjectTemplate; // For email/push notifications

    @Column(name = "ContentTemplate", columnDefinition = "TEXT", nullable = false)
    @NotBlank(message = "Content template is required")
    private String contentTemplate; // Main notification content with placeholders

    // Template variables
    @Column(name = "SupportedVariables", columnDefinition = "JSON")
    private String supportedVariables; // Array of supported variables like ["nodeName", "progress", "assigneeName"]

    // Formatting
    @Column(name = "IsHTML", nullable = false)
    private Boolean isHTML = false;

    @Column(name = "StyleConfiguration", columnDefinition = "JSON")
    private String styleConfiguration; // CSS styles, colors, etc.

    // Usage tracking
    @Column(name = "IsSystemTemplate", nullable = false)
    private Boolean isSystemTemplate = false;

    @Column(name = "IsActive", nullable = false)
    private Boolean isActive = true;

    @Column(name = "UsageCount")
    @Min(value = 0, message = "Usage count must be at least 0")
    private Integer usageCount = 0;

    // Constructors
    public NotificationTemplates() {
        super();
    }

    public NotificationTemplates(String templateName, String templateType, 
                                NotificationEnums.NotificationChannel notificationChannel,
                                String contentTemplate) {
        super();
        this.templateName = templateName;
        this.templateType = templateType;
        this.notificationChannel = notificationChannel;
        this.contentTemplate = contentTemplate;
    }

    // Helper methods
    public void incrementUsageCount() {
        this.usageCount = (this.usageCount == null ? 0 : this.usageCount) + 1;
    }

    public boolean isEmailTemplate() {
        return NotificationEnums.NotificationChannel.Email.equals(this.notificationChannel);
    }

    public boolean isPushTemplate() {
        return NotificationEnums.NotificationChannel.Push.equals(this.notificationChannel);
    }

    public boolean isInAppTemplate() {
        return NotificationEnums.NotificationChannel.InApp.equals(this.notificationChannel);
    }

    public boolean isSMSTemplate() {
        return NotificationEnums.NotificationChannel.SMS.equals(this.notificationChannel);
    }

    // Getters and Setters
    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateType() {
        return templateType;
    }

    public void setTemplateType(String templateType) {
        this.templateType = templateType;
    }

    public NotificationEnums.NotificationChannel getNotificationChannel() {
        return notificationChannel;
    }

    public void setNotificationChannel(NotificationEnums.NotificationChannel notificationChannel) {
        this.notificationChannel = notificationChannel;
    }

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public void setSubjectTemplate(String subjectTemplate) {
        this.subjectTemplate = subjectTemplate;
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public void setContentTemplate(String contentTemplate) {
        this.contentTemplate = contentTemplate;
    }

    public String getSupportedVariables() {
        return supportedVariables;
    }

    public void setSupportedVariables(String supportedVariables) {
        this.supportedVariables = supportedVariables;
    }

    public Boolean getIsHTML() {
        return isHTML;
    }

    public void setIsHTML(Boolean isHTML) {
        this.isHTML = isHTML;
    }

    public String getStyleConfiguration() {
        return styleConfiguration;
    }

    public void setStyleConfiguration(String styleConfiguration) {
        this.styleConfiguration = styleConfiguration;
    }

    public Boolean getIsSystemTemplate() {
        return isSystemTemplate;
    }

    public void setIsSystemTemplate(Boolean isSystemTemplate) {
        this.isSystemTemplate = isSystemTemplate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
}