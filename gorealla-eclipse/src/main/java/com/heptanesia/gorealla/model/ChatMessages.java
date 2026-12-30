package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ChatMessages", indexes = {
    @Index(name = "idx_chat_messages", columnList = "ChatId,InsertDate DESC"),
    @Index(name = "idx_threaded_messages", columnList = "ParentMessageId,InsertDate ASC"),
    @Index(name = "idx_message_type", columnList = "MessageType,InsertDate DESC"),
    @Index(name = "idx_user_messages", columnList = "InsertUser,InsertDate DESC")
})
public class ChatMessages extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ChatId", nullable = false)
    private Chats chat;
    
    @Column(name = "MessageContent", columnDefinition = "TEXT", nullable = false)
    private String messageContent;
    
    @Column(name = "MessageType", length = 20)
    private String messageType = "Text";
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentMessageId")
    private ChatMessages parentMessage;
    
    @Column(name = "IsEdited")
    private Boolean isEdited = false;
    
    @Column(name = "EditedDate")
    private LocalDateTime editedDate;
    
    @Column(name = "IsDeleted")
    private Boolean isDeleted = false;
    
    @Column(name = "DeletedDate")
    private LocalDateTime deletedDate;
    
    @Column(name = "AttachmentCount")
    private Integer attachmentCount = 0;
    
    @Column(name = "MessageMetadata", columnDefinition = "JSON")
    private String messageMetadata;
    
    // Constructors
    public ChatMessages() {
        super();
    }
    
    // Helper methods
    public boolean isThreaded() {
        return parentMessage != null;
    }
    
    // Getters and Setters
    public Chats getChat() {
        return chat;
    }
    
    public void setChat(Chats chat) {
        this.chat = chat;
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
    
    public ChatMessages getParentMessage() {
        return parentMessage;
    }
    
    public void setParentMessage(ChatMessages parentMessage) {
        this.parentMessage = parentMessage;
    }
    
    public Boolean getIsEdited() {
        return isEdited;
    }
    
    public void setIsEdited(Boolean isEdited) {
        this.isEdited = isEdited;
    }
    
    public LocalDateTime getEditedDate() {
        return editedDate;
    }
    
    public void setEditedDate(LocalDateTime editedDate) {
        this.editedDate = editedDate;
    }
    
    public Boolean getIsDeleted() {
        return isDeleted;
    }
    
    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
    
    public LocalDateTime getDeletedDate() {
        return deletedDate;
    }
    
    public void setDeletedDate(LocalDateTime deletedDate) {
        this.deletedDate = deletedDate;
    }
    
    public Integer getAttachmentCount() {
        return attachmentCount;
    }
    
    public void setAttachmentCount(Integer attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
    
    public String getMessageMetadata() {
        return messageMetadata;
    }
    
    public void setMessageMetadata(String messageMetadata) {
        this.messageMetadata = messageMetadata;
    }
}