package com.heptanesia.gorealla.dto.node;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeNoteDTO extends BaseDTO {
    private String nodeId;
    private String nodeGalleryId;
    private String flagId;
    private String nodeName;
    
    @Pattern(regexp = "General|Issue|Progress|Quality|AISummary", message = "Invalid note type")
    private String noteType;
    
    @Size(max = 200, message = "Subject must not exceed 200 characters")
    private String subject;
    
    @NotBlank(message = "Note content is required")
    private String noteContent;
    
    private Boolean isImportant;
    private Boolean isPrivate;
    private String parentNoteId;
    private Integer attachmentCount;
    
    // User info
    private String insertUser;
    
    // Thread info
    private Integer replyCount;
    private List<NodeNoteDTO> replies;
    
    // Mentions
    private List<String> mentionedUserIds;
    
    private String insertUserName;
    
    public String getInsertUserName() {
        return insertUserName;
    }
    
    public void setInsertUserName(String insertUserName) {
        this.insertUserName = insertUserName;
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeGalleryId() {
        return nodeGalleryId;
    }
    
    public void setNodeGalleryId(String nodeGalleryId) {
        this.nodeGalleryId = nodeGalleryId;
    }
    
    public String getFlagId() {
        return flagId;
    }
    
    public void setFlagId(String flagId) {
        this.flagId = flagId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getNoteType() {
        return noteType;
    }
    
    public void setNoteType(String noteType) {
        this.noteType = noteType;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getNoteContent() {
        return noteContent;
    }
    
    public void setNoteContent(String noteContent) {
        this.noteContent = noteContent;
    }
    
    public Boolean getIsImportant() {
        return isImportant;
    }
    
    public void setIsImportant(Boolean isImportant) {
        this.isImportant = isImportant;
    }
    
    public Boolean getIsPrivate() {
        return isPrivate;
    }
    
    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public String getParentNoteId() {
        return parentNoteId;
    }
    
    public void setParentNoteId(String parentNoteId) {
        this.parentNoteId = parentNoteId;
    }
    
    public Integer getAttachmentCount() {
        return attachmentCount;
    }
    
    public void setAttachmentCount(Integer attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
    
    public String getinsertUser() {
        return insertUser;
    }
    
    public void setinsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public Integer getReplyCount() {
        return replyCount;
    }
    
    public void setReplyCount(Integer replyCount) {
        this.replyCount = replyCount;
    }
    
    public List<NodeNoteDTO> getReplies() {
        return replies;
    }
    
    public void setReplies(List<NodeNoteDTO> replies) {
        this.replies = replies;
    }
    
    public List<String> getMentionedUserIds() {
        return mentionedUserIds;
    }
    
    public void setMentionedUserIds(List<String> mentionedUserIds) {
        this.mentionedUserIds = mentionedUserIds;
    }
}