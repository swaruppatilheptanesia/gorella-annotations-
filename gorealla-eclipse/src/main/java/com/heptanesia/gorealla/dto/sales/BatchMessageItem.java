package com.heptanesia.gorealla.dto.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Individual message item for batch save
 * Represents a single message (User or AI) in the conversation
 */
public class BatchMessageItem {
    
    @NotBlank(message = "Sender type is required")
    @Size(max = 20, message = "Sender type must not exceed 20 characters")
    private String senderType; // "User" or "AI"
    
    @NotBlank(message = "Message content is required")
    private String messageContent;
    
    @NotNull(message = "Message timestamp is required")
    private LocalDateTime messageTimestamp;
    
    // Constructors
    public BatchMessageItem() {
    }
    
    public BatchMessageItem(String senderType, String messageContent, LocalDateTime messageTimestamp) {
        this.senderType = senderType;
        this.messageContent = messageContent;
        this.messageTimestamp = messageTimestamp;
    }
    
    // Getters and Setters
    public String getSenderType() {
        return senderType;
    }
    
    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }
    
    public String getMessageContent() {
        return messageContent;
    }
    
    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }
    
    public LocalDateTime getMessageTimestamp() {
        return messageTimestamp;
    }
    
    public void setMessageTimestamp(LocalDateTime messageTimestamp) {
        this.messageTimestamp = messageTimestamp;
    }
}