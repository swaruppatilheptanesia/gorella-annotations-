package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating new lead with first message (text)
 * Used when a user sends their first message to create a lead conversation
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateLeadWithMessageRequest {
    
    @NotBlank(message = "Event ID is required")
    @Size(max = 36, message = "Event ID must not exceed 36 characters")
    private String eventId;
    
    @Size(max = 5000, message = "Message content must not exceed 5000 characters")
    private String messageContent;
    
    @Size(max = 20, message = "Message type must not exceed 20 characters")
    private String messageType = "Text"; // Text/Audio, default: "Text"
    
    @NotBlank(message = "Sender type is required")
    @Size(max = 20, message = "Sender type must not exceed 20 characters")
    private String senderType; // TeamMember, ExternalPerson, etc.
    
    @NotBlank(message = "Sender ID is required")
    @Size(max = 36, message = "Sender ID must not exceed 36 characters")
    private String senderId;
    
    // Constructors
    public CreateLeadWithMessageRequest() {
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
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
    
    public String getSenderType() {
        return senderType;
    }
    
    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
}