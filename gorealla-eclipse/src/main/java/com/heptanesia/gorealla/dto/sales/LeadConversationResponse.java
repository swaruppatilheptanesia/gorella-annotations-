package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

/**
 * Response DTO for lead conversation operations
 * Returns comprehensive information about the lead conversation including:
 * - Created/Updated EventLead
 * - Interaction details
 * - User's message
 * - AI's response
 * - AI-generated summary
 * - Temperature score
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadConversationResponse {
    
    private EventLeadsDTO eventLead; // The created/updated EventLead
    
    private LeadInteractionsDTO interaction; // The interaction
    
    private LeadMessagesDTO userMessage; // User's message
    
    private LeadMessagesDTO aiResponse; // AI's response
    
    private String summary; // AI-generated summary
    
    private BigDecimal temperatureScore; // AI-calculated score (0-100)
    
    private String temperatureCategory; // Cold/Warm/Hot
    
    // Constructors
    public LeadConversationResponse() {
    }
    
    // Getters and Setters
    public EventLeadsDTO getEventLead() {
        return eventLead;
    }
    
    public void setEventLead(EventLeadsDTO eventLead) {
        this.eventLead = eventLead;
    }
    
    public LeadInteractionsDTO getInteraction() {
        return interaction;
    }
    
    public void setInteraction(LeadInteractionsDTO interaction) {
        this.interaction = interaction;
    }
    
    public LeadMessagesDTO getUserMessage() {
        return userMessage;
    }
    
    public void setUserMessage(LeadMessagesDTO userMessage) {
        this.userMessage = userMessage;
    }
    
    public LeadMessagesDTO getAiResponse() {
        return aiResponse;
    }
    
    public void setAiResponse(LeadMessagesDTO aiResponse) {
        this.aiResponse = aiResponse;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public BigDecimal getTemperatureScore() {
        return temperatureScore;
    }
    
    public void setTemperatureScore(BigDecimal temperatureScore) {
        this.temperatureScore = temperatureScore;
    }
    
    public String getTemperatureCategory() {
        return temperatureCategory;
    }
    
    public void setTemperatureCategory(String temperatureCategory) {
        this.temperatureCategory = temperatureCategory;
    }
}