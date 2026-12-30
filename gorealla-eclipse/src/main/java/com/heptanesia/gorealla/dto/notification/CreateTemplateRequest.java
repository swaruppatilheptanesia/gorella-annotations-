package com.heptanesia.gorealla.dto.notification;

import com.heptanesia.gorealla.model.NotificationEnums;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateTemplateRequest {
    
    @NotBlank(message = "Template name is required")
    @Size(max = 100, message = "Template name must not exceed 100 characters")
    private String templateName;
    
    @NotBlank(message = "Template type is required")
    @Size(max = 50, message = "Template type must not exceed 50 characters")
    private String templateType;
    
    @NotNull(message = "Notification channel is required")
    private NotificationEnums.NotificationChannel notificationChannel;
    
    private String subjectTemplate;
    
    @NotBlank(message = "Content template is required")
    private String contentTemplate;
    
    private List<String> supportedVariables;
    private Boolean isHTML = false;
    private Map<String, Object> styleConfiguration;
    private Boolean isSystemTemplate = false;
    
    // Constructors
    public CreateTemplateRequest() {}
    
    public CreateTemplateRequest(String templateName, String templateType, 
                               NotificationEnums.NotificationChannel notificationChannel,
                               String contentTemplate) {
        this.templateName = templateName;
        this.templateType = templateType;
        this.notificationChannel = notificationChannel;
        this.contentTemplate = contentTemplate;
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
    
    public List<String> getSupportedVariables() {
        return supportedVariables;
    }
    
    public void setSupportedVariables(List<String> supportedVariables) {
        this.supportedVariables = supportedVariables;
    }
    
    public Boolean getIsHTML() {
        return isHTML;
    }
    
    public void setIsHTML(Boolean isHTML) {
        this.isHTML = isHTML;
    }
    
    public Map<String, Object> getStyleConfiguration() {
        return styleConfiguration;
    }
    
    public void setStyleConfiguration(Map<String, Object> styleConfiguration) {
        this.styleConfiguration = styleConfiguration;
    }
    
    public Boolean getIsSystemTemplate() {
        return isSystemTemplate;
    }
    
    public void setIsSystemTemplate(Boolean isSystemTemplate) {
        this.isSystemTemplate = isSystemTemplate;
    }
}