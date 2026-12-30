package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Chats", indexes = {
    @Index(name = "idx_node_chats", columnList = "NodeId,ChatType,ActiveFlag"),
    @Index(name = "idx_project_chats", columnList = "ProjectId,ChatType,ActiveFlag"),
    @Index(name = "idx_chat_type", columnList = "ChatType,InsertDate DESC"),
    @Index(name = "idx_created_by", columnList = "CreatedBy,InsertDate DESC")
})
public class Chats extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId")
    private TreeNodes node;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ProjectId")
    private TreeNodes project;
    
    @Column(name = "ChatType", length = 50)
    private String chatType = "General";
    
    @Column(name = "ChatTitle", length = 200)
    private String chatTitle;
    
    @Column(name = "ChatDescription", columnDefinition = "TEXT")
    private String chatDescription;
    
    @Column(name = "IsGroupChat")
    private Boolean isGroupChat = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedBy", nullable = false)
    private User createdBy;
    
    // Constructors
    public Chats() {
        super();
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public TreeNodes getProject() {
        return project;
    }
    
    public void setProject(TreeNodes project) {
        this.project = project;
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
    
    public User getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}