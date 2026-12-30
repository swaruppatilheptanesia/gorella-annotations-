package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Response DTO for conversation history
 * Returns the complete conversation history for a lead including:
 * - EventLead details
 * - Interaction details
 * - All messages (chronologically sorted)
 * - Overall conversation summary
 * - Total message count
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversationHistoryResponse {
    
    private EventLeadsDTO eventLead; // The EventLead
    
    private LeadInteractionsDTO interaction; // The interaction
    
    private List<LeadMessagesDTO> messages; // All messages chronologically sorted
    
    private String overallSummary; // AI-generated summary of entire conversation
    
    private Integer totalMessages; // Total number of messages
    
    // Constructors
    public ConversationHistoryResponse() {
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
    
    public List<LeadMessagesDTO> getMessages() {
        return messages;
    }
    
    public void setMessages(List<LeadMessagesDTO> messages) {
        this.messages = messages;
    }
    
    public String getOverallSummary() {
        return overallSummary;
    }
    
    public void setOverallSummary(String overallSummary) {
        this.overallSummary = overallSummary;
    }
    
    public Integer getTotalMessages() {
        return totalMessages;
    }
    
    public void setTotalMessages(Integer totalMessages) {
        this.totalMessages = totalMessages;
    }
}