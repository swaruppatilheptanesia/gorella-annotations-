package com.heptanesia.gorealla.dto.sales;

import java.util.List;

/**
 * Response DTO for batch message save operation
 */
public class BatchMessageResponse {
    
    private String eventLeadId;
    private String interactionId;
    private Integer savedCount;
    private List<String> messageIds;
    private String message;
    
    // Constructors
    public BatchMessageResponse() {
    }
    
    public BatchMessageResponse(String eventLeadId, String interactionId, Integer savedCount, 
                                List<String> messageIds, String message) {
        this.eventLeadId = eventLeadId;
        this.interactionId = interactionId;
        this.savedCount = savedCount;
        this.messageIds = messageIds;
        this.message = message;
    }
    
    // Getters and Setters
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public Integer getSavedCount() {
        return savedCount;
    }
    
    public void setSavedCount(Integer savedCount) {
        this.savedCount = savedCount;
    }
    
    public List<String> getMessageIds() {
        return messageIds;
    }
    
    public void setMessageIds(List<String> messageIds) {
        this.messageIds = messageIds;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}