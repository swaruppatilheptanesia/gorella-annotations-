package com.heptanesia.gorealla.dto.noteold;

import java.time.LocalDateTime;
import java.util.List;

public class NodeNoteDTO {
    private String recCode;
    private String nodeId;
    private String nodeName;
    private String subject;
    private String noteContent;
    private String noteType;
    private Boolean isImportant;
    private Boolean isPrivate;
    private String authorId;
    private String authorName;
    private String parentNoteId;
    private Integer replyCount;
    private List<String> mentionedUserIds;
    private Boolean activeFlag;
    private LocalDateTime insertDate;
    private LocalDateTime updateDate;
    
    // Constructors
    public NodeNoteDTO() {
    }
    
    // Getters and setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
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
    
    public String getNoteType() {
        return noteType;
    }
    
    public void setNoteType(String noteType) {
        this.noteType = noteType;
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
    
    public String getAuthorId() {
        return authorId;
    }
    
    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }
    
    public String getAuthorName() {
        return authorName;
    }
    
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }
    
    public String getParentNoteId() {
        return parentNoteId;
    }
    
    public void setParentNoteId(String parentNoteId) {
        this.parentNoteId = parentNoteId;
    }
    
    public Integer getReplyCount() {
        return replyCount;
    }
    
    public void setReplyCount(Integer replyCount) {
        this.replyCount = replyCount;
    }
    
    public List<String> getMentionedUserIds() {
        return mentionedUserIds;
    }
    
    public void setMentionedUserIds(List<String> mentionedUserIds) {
        this.mentionedUserIds = mentionedUserIds;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}