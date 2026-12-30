package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "MentionedUsers", indexes = {
    @Index(name = "idx_mentioned_user", columnList = "MentionedUserId,IsRead,InsertDate DESC"),
    @Index(name = "idx_mention_type", columnList = "MentionType,NotificationSent"),
    @Index(name = "idx_comment_mentions", columnList = "NodeNoteId,MentionedUserId"),
    @Index(name = "idx_task_mentions", columnList = "NodeTaskId,MentionedUserId"),
    @Index(name = "idx_chat_mentions", columnList = "ChatMessageId,MentionedUserId"),
    @Index(name = "idx_notification_status", columnList = "NotificationSent,NotificationSentDate"),
    @Index(name = "idx_auto_tasks", columnList = "AutoTaskCreated,CreatedTaskId"),
    @Index(name = "idx_mentioned_user_type", columnList = "MentionedUserType,MentionedUserId") // New index
})
public class MentionedUsers extends BaseEntity {
    
    @Column(name = "MentionType", length = 20, nullable = false)
    private String mentionType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeNoteId")
    private NodeNotes nodeNote;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeTaskId")
    private NodeTasks nodeTask;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ChatMessageId")
    private ChatMessages chatMessage;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MentionedUserId", nullable = false)
    private User mentionedUser;
    
    // NEW FIELD: Add MentionedUserType
    @Column(name = "MentionedUserType", length = 20, nullable = false)
    private String mentionedUserType = "User"; // Default to "User"
    
    @Column(name = "MentionContext", columnDefinition = "TEXT")
    private String mentionContext;
    
    @Column(name = "MentionPosition")
    private Integer mentionPosition;
    
    @Column(name = "NotificationSent")
    private Boolean notificationSent = false;
    
    @Column(name = "NotificationSentDate")
    private LocalDateTime notificationSentDate;
    
    @Column(name = "IsRead")
    private Boolean isRead = false;
    
    @Column(name = "ReadDate")
    private LocalDateTime readDate;
    
    @Column(name = "AutoTaskCreated")
    private Boolean autoTaskCreated = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CreatedTaskId")
    private NodeTasks createdTask;
    
    // Constructors
    public MentionedUsers() {
        super();
    }
    
    // Helper methods
    public Object getMentionSource() {
        switch (mentionType) {
            case "Comment":
                return nodeNote;
            case "Task":
                return nodeTask;
            case "Chat":
                return chatMessage;
            default:
                return null;
        }
    }
    
    // NEW: Helper method to check if mentioned user is a stakeholder
    public boolean isStakeholderMention() {
        return "Stakeholder".equals(mentionedUserType);
    }
    
    // NEW: Helper method to check if mentioned user is a regular user
    public boolean isUserMention() {
        return "User".equals(mentionedUserType);
    }
    
    // Getters and Setters
    public String getMentionType() {
        return mentionType;
    }
    
    public void setMentionType(String mentionType) {
        this.mentionType = mentionType;
    }
    
    public NodeNotes getNodeNote() {
        return nodeNote;
    }
    
    public void setNodeNote(NodeNotes nodeNote) {
        this.nodeNote = nodeNote;
    }
    
    public NodeTasks getNodeTask() {
        return nodeTask;
    }
    
    public void setNodeTask(NodeTasks nodeTask) {
        this.nodeTask = nodeTask;
    }
    
    public ChatMessages getChatMessage() {
        return chatMessage;
    }
    
    public void setChatMessage(ChatMessages chatMessage) {
        this.chatMessage = chatMessage;
    }
    
    public User getMentionedUser() {
        return mentionedUser;
    }
    
    public void setMentionedUser(User mentionedUser) {
        this.mentionedUser = mentionedUser;
    }
    
    // NEW: Getter and Setter for MentionedUserType
    public String getMentionedUserType() {
        return mentionedUserType;
    }
    
    public void setMentionedUserType(String mentionedUserType) {
        this.mentionedUserType = mentionedUserType;
    }
    
    public String getMentionContext() {
        return mentionContext;
    }
    
    public void setMentionContext(String mentionContext) {
        this.mentionContext = mentionContext;
    }
    
    public Integer getMentionPosition() {
        return mentionPosition;
    }
    
    public void setMentionPosition(Integer mentionPosition) {
        this.mentionPosition = mentionPosition;
    }
    
    public Boolean getNotificationSent() {
        return notificationSent;
    }
    
    public void setNotificationSent(Boolean notificationSent) {
        this.notificationSent = notificationSent;
    }
    
    public LocalDateTime getNotificationSentDate() {
        return notificationSentDate;
    }
    
    public void setNotificationSentDate(LocalDateTime notificationSentDate) {
        this.notificationSentDate = notificationSentDate;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public LocalDateTime getReadDate() {
        return readDate;
    }
    
    public void setReadDate(LocalDateTime readDate) {
        this.readDate = readDate;
    }
    
    public Boolean getAutoTaskCreated() {
        return autoTaskCreated;
    }
    
    public void setAutoTaskCreated(Boolean autoTaskCreated) {
        this.autoTaskCreated = autoTaskCreated;
    }
    
    public NodeTasks getCreatedTask() {
        return createdTask;
    }
    
    public void setCreatedTask(NodeTasks createdTask) {
        this.createdTask = createdTask;
    }
}