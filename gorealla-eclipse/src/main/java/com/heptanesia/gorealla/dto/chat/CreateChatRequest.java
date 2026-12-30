package com.heptanesia.gorealla.dto.chat;

import jakarta.validation.constraints.*;
import java.util.List;

public class CreateChatRequest {
    private String nodeId;
    private String projectId;
    
    @NotBlank(message = "Chat type is required")
    @Pattern(regexp = "General|NodeSpecific|ProjectWide|Direct", message = "Invalid chat type")
    private String chatType;
    
    @Size(max = 200, message = "Chat title must not exceed 200 characters")
    private String chatTitle;
    
    private String chatDescription;
    private Boolean isGroupChat = true;
    
    private String startedBy; // User who is creating the chat
    
    // For direct chats
    private List<String> participantIds;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getChatType() {
        return chatType;
    }
    
    public void setChatType(String chatType) {
        this.chatType = chatType;
    }
    
    public String getChatTitle() {
        return chatTitle;
    }
    
    public void setChatTitle(String chatTitle) {
        this.chatTitle = chatTitle;
    }
    
    public String getChatDescription() {
        return chatDescription;
    }
    
    public void setChatDescription(String chatDescription) {
        this.chatDescription = chatDescription;
    }
    
    public Boolean getIsGroupChat() {
        return isGroupChat;
    }
    
    public void setIsGroupChat(Boolean isGroupChat) {
        this.isGroupChat = isGroupChat;
    }
    
    public String getStartedBy() {
        return startedBy;
    }
    
    public void setStartedBy(String startedBy) {
        this.startedBy = startedBy;
    }
    
    public List<String> getParticipantIds() {
        return participantIds;
    }
    
    public void setParticipantIds(List<String> participantIds) {
        this.participantIds = participantIds;
    }
}