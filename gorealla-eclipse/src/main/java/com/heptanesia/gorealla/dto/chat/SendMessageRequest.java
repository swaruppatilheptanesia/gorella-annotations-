package com.heptanesia.gorealla.dto.chat;

import jakarta.validation.constraints.*;
import java.util.Map;

public class SendMessageRequest {
    @NotBlank(message = "Chat ID is required")
    private String chatId;
    
    @NotBlank(message = "Message content is required")
    private String messageContent;
    
    @Pattern(regexp = "Text|Image|File", message = "Invalid message type")
    private String messageType = "Text";
    
    private String parentMessageId; // For replies
    
    private String senderId; // User who is sending the message
    
    // For file/image messages
    private String fileId;
    private Map<String, Object> messageMetadata;
    
    // Getters and Setters
    public String getChatId() {
        return chatId;
    }
    
    public void setChatId(String chatId) {
        this.chatId = chatId;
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
    
    public String getParentMessageId() {
        return parentMessageId;
    }
    
    public void setParentMessageId(String parentMessageId) {
        this.parentMessageId = parentMessageId;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    public String getFileId() {
        return fileId;
    }
    
    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    
    public Map<String, Object> getMessageMetadata() {
        return messageMetadata;
    }
    
    public void setMessageMetadata(Map<String, Object> messageMetadata) {
        this.messageMetadata = messageMetadata;
    }
}