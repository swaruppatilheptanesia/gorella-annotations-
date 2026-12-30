package com.heptanesia.gorealla.dto.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for simple message save (without AI response)
 * Used by Agent 2: Message Collection
 */
public class SimpleSendMessageRequest {
    
    @NotBlank(message = "EventLead ID is required")
    private String eventLeadId;
    
    @NotBlank(message = "Message content is required")
    @Size(min = 1, max = 10000, message = "Message must be between 1 and 10000 characters")
    private String message;
    
    // Optional: If not provided, will be extracted from authentication context
    private String senderId;
    
    // Constructors
    public SimpleSendMessageRequest() {
    }
    
    public SimpleSendMessageRequest(String eventLeadId, String message) {
        this.eventLeadId = eventLeadId;
        this.message = message;
    }
    
    public SimpleSendMessageRequest(String eventLeadId, String message, String senderId) {
        this.eventLeadId = eventLeadId;
        this.message = message;
        this.senderId = senderId;
    }
    
    // Getters and Setters
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    @Override
    public String toString() {
        return "SimpleSendMessageRequest{" +
                "eventLeadId='" + eventLeadId + '\'' +
                ", messageLength=" + (message != null ? message.length() : 0) +
                ", senderId='" + senderId + '\'' +
                '}';
    }
}