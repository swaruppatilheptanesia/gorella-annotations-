package com.heptanesia.gorealla.dto.node;

import jakarta.validation.constraints.*;

public class CreateNoteRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    private String nodeGalleryId = null;
    
    private String flagId = null;
    
    @Pattern(regexp = "General|Issue|Progress|Quality|Gallery|AISummary|Chat", message = "Invalid note type")
    private String noteType = "General";
    
    @Size(max = 200, message = "Subject must not exceed 200 characters")
    private String subject;
    
    @NotBlank(message = "Note content is required")
    private String noteContent;
    
    private Boolean isImportant = false;
    private Boolean isPrivate = false;
    private String parentNoteId;
    private String insertUser;
    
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

	public String getInsertUser() {
		return insertUser;
	}

	public void setInsertUser(String insertUser) {
		this.insertUser = insertUser;
	}
}