package com.heptanesia.gorealla.dto.chat;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatMessageDTO extends BaseDTO {
    private String chatId;
    
    @NotBlank(message = "Message content is required")
    private String messageContent;
    
    @Pattern(regexp = "Text|Image|File|System", message = "Invalid message type")
    private String messageType;
    
    private String parentMessageId;
    private Boolean isEdited;
    private LocalDateTime editedDate;
    private Boolean isDeleted;
    private LocalDateTime deletedDate;
    private Integer attachmentCount;
    private Map<String, Object> messageMetadata;
    
    // User info
    private String senderId;
    private String senderName;
    private String senderProfilePicture;
    
    // Thread info
    private Integer replyCount;
    private List<ChatMessageDTO> replies;
    
    // Mentions
    private List<String> mentionedUserIds;
    private List<String> mentionedUsernames;
    private List<MentionInfo> mentions;
    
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
    
    public Map<String, Object> getMessageMetadata() {
        return messageMetadata;
    }
    
    public void setMessageMetadata(Map<String, Object> messageMetadata) {
        this.messageMetadata = messageMetadata;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getSenderProfilePicture() {
        return senderProfilePicture;
    }
    
    public void setSenderProfilePicture(String senderProfilePicture) {
        this.senderProfilePicture = senderProfilePicture;
    }
    
    public Integer getReplyCount() {
        return replyCount;
    }
    
    public void setReplyCount(Integer replyCount) {
        this.replyCount = replyCount;
    }
    
    public List<ChatMessageDTO> getReplies() {
        return replies;
    }
    
    public void setReplies(List<ChatMessageDTO> replies) {
        this.replies = replies;
    }
    
    public List<String> getMentionedUserIds() {
        return mentionedUserIds;
    }
    
    public void setMentionedUserIds(List<String> mentionedUserIds) {
        this.mentionedUserIds = mentionedUserIds;
    }
    
    public List<String> getMentionedUsernames() {
        return mentionedUsernames;
    }
    
    public void setMentionedUsernames(List<String> mentionedUsernames) {
        this.mentionedUsernames = mentionedUsernames;
    }
    
    public List<MentionInfo> getMentions() {
        return mentions;
    }
    
    public void setMentions(List<MentionInfo> mentions) {
        this.mentions = mentions;
    }
}