package com.heptanesia.gorealla.dto.chat;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatDTO extends BaseDTO {
    private String nodeId;
    private String nodeName;
    private String projectId;
    private String projectName;
    
    @Pattern(regexp = "General|NodeSpecific|ProjectWide|Direct", message = "Invalid chat type")
    private String chatType;
    
    @Size(max = 200, message = "Chat title must not exceed 200 characters")
    private String chatTitle;
    
    private String chatDescription;
    private Boolean isGroupChat;
    private String createdById;
    private String createdByName;
    
    // Statistics
    private Integer messageCount;
    private LocalDateTime lastMessageDate;
    private Integer participantCount;
    private Integer unreadCount;
    
    // Last message preview
    private ChatMessageDTO lastMessage;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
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
    
    public String getCreatedById() {
        return createdById;
    }
    
    public void setCreatedById(String createdById) {
        this.createdById = createdById;
    }
    
    public String getCreatedByName() {
        return createdByName;
    }
    
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
    
    public Integer getMessageCount() {
        return messageCount;
    }
    
    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }
    
    public LocalDateTime getLastMessageDate() {
        return lastMessageDate;
    }
    
    public void setLastMessageDate(LocalDateTime lastMessageDate) {
        this.lastMessageDate = lastMessageDate;
    }
    
    public Integer getParticipantCount() {
        return participantCount;
    }
    
    public void setParticipantCount(Integer participantCount) {
        this.participantCount = participantCount;
    }
    
    public Integer getUnreadCount() {
        return unreadCount;
    }
    
    public void setUnreadCount(Integer unreadCount) {
        this.unreadCount = unreadCount;
    }
    
    public ChatMessageDTO getLastMessage() {
        return lastMessage;
    }
    
    public void setLastMessage(ChatMessageDTO lastMessage) {
        this.lastMessage = lastMessage;
    }
}