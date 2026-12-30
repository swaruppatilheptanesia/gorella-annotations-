package com.heptanesia.gorealla.dto.sales;

import java.time.LocalDateTime;

/**
 * Response DTO for simple message save
 * Returns minimal information - just acknowledgment
 */
public class MessageSaveResponse {
    
    private String messageId;
    private LocalDateTime timestamp;
    private String acknowledgment;
    
    // Constructors
    public MessageSaveResponse() {
    }
    
    public MessageSaveResponse(String messageId, LocalDateTime timestamp) {
        this.messageId = messageId;
        this.timestamp = timestamp;
        this.acknowledgment = "Your response has been recorded";
    }
    
    public MessageSaveResponse(String messageId, LocalDateTime timestamp, String acknowledgment) {
        this.messageId = messageId;
        this.timestamp = timestamp;
        this.acknowledgment = acknowledgment;
    }
    
    // Getters and Setters
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getAcknowledgment() {
        return acknowledgment;
    }
    
    public void setAcknowledgment(String acknowledgment) {
        this.acknowledgment = acknowledgment;
    }
    
    @Override
    public String toString() {
        return "MessageSaveResponse{" +
                "messageId='" + messageId + '\'' +
                ", timestamp=" + timestamp +
                ", acknowledgment='" + acknowledgment + '\'' +
                '}';
    }
}