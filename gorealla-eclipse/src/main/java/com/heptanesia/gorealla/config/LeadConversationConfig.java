package com.heptanesia.gorealla.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Lead Conversation System
 * 
 * Reads configuration from application.properties:
 * - lead.conversation.default.*
 * - lead.temperature.*
 * 
 * Usage: Inject this config class wherever these settings are needed
 */
@Configuration
@ConfigurationProperties(prefix = "lead.conversation")
public class LeadConversationConfig {
    
    private Default defaultSettings = new Default();
    private History history = new History();
    
    /**
     * Default settings for new lead conversations
     */
    public static class Default {
        private String temperatureCategory = "New";
        private String leadStatus = "New";
        private String leadPriority = "Medium";
        private Integer followupDays = 2;
        
        // Getters and Setters
        public String getTemperatureCategory() {
            return temperatureCategory;
        }
        
        public void setTemperatureCategory(String temperatureCategory) {
            this.temperatureCategory = temperatureCategory;
        }
        
        public String getLeadStatus() {
            return leadStatus;
        }
        
        public void setLeadStatus(String leadStatus) {
            this.leadStatus = leadStatus;
        }
        
        public String getLeadPriority() {
            return leadPriority;
        }
        
        public void setLeadPriority(String leadPriority) {
            this.leadPriority = leadPriority;
        }
        
        public Integer getFollowupDays() {
            return followupDays;
        }
        
        public void setFollowupDays(Integer followupDays) {
            this.followupDays = followupDays;
        }
    }
    
    /**
     * Conversation history settings
     */
    public static class History {
        private Integer messageLimit = 10;
        
        // Getters and Setters
        public Integer getMessageLimit() {
            return messageLimit;
        }
        
        public void setMessageLimit(Integer messageLimit) {
            this.messageLimit = messageLimit;
        }
    }
    
    // Main getters and setters
    public Default getDefault() {
        return defaultSettings;
    }
    
    public void setDefault(Default defaultSettings) {
        this.defaultSettings = defaultSettings;
    }
    
    public History getHistory() {
        return history;
    }
    
    public void setHistory(History history) {
        this.history = history;
    }
}