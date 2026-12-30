package com.heptanesia.gorealla.dto.task;

import jakarta.validation.constraints.*;

public class TaskAssignmentRequest {
    @NotBlank(message = "Assignee ID is required")
    private String assignedToId;
    
    @NotBlank(message = "Assignee type is required")
    @Pattern(regexp = "User|Stakeholder", message = "Invalid assignee type")
    private String assigneeType;
    
    private String assignmentNote;
    
    // Getters and setters
    public String getAssignedToId() {
        return assignedToId;
    }
    
    public void setAssignedToId(String assignedToId) {
        this.assignedToId = assignedToId;
    }
    
    public String getAssigneeType() {
        return assigneeType;
    }
    
    public void setAssigneeType(String assigneeType) {
        this.assigneeType = assigneeType;
    }
    
    public String getAssignmentNote() {
        return assignmentNote;
    }
    
    public void setAssignmentNote(String assignmentNote) {
        this.assignmentNote = assignmentNote;
    }
}