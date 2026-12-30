package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for follow-up messages on existing leads
 * Used when sending additional messages to an existing lead conversation
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FollowUpMessageRequest {
    
    @Size(max = 5000, message = "Message content must not exceed 5000 characters")
    private String messageContent; // For text messages
    
    @Size(max = 20, message = "Message type must not exceed 20 characters")
    private String messageType = "Text"; // Text/Audio
    
    // Constructors
    public FollowUpMessageRequest() {
    }
    
    // Getters and Setters
    public String getMessageContent() {
        return messageContent;
    }
    
    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
}