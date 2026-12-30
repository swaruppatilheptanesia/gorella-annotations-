package com.heptanesia.gorealla.dto.noteold;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateNoteRequest {
    
    @NotNull(message = "Node ID is required")
    private String nodeId;
    
    @NotBlank(message = "Subject is required")
    private String subject;
    
    @NotBlank(message = "Note content is required")
    private String noteContent;
    
    private String noteType = "General";
    
    private Boolean isImportant = false;
    
    private Boolean isPrivate = false;
    
    private String parentNoteId;
    
    // Constructors
    public CreateNoteRequest() {
    }
    
    // Getters and setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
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
    
    public String getParentNoteId() {
        return parentNoteId;
    }
    
    public void setParentNoteId(String parentNoteId) {
        this.parentNoteId = parentNoteId;
    }
}