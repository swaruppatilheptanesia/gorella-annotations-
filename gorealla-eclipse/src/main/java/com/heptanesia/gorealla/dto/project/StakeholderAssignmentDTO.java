package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StakeholderAssignmentDTO {
    
    @NotNull(message = "Stakeholder ID is required")
    private String stakeholderId;
    
    private String assignmentType;
    private LocalDate assignmentDate;
    private LocalDate endDate;
    private String notes;
    
    // Getters and Setters
    public String getStakeholderId() {
        return stakeholderId;
    }
    
    public void setStakeholderId(String stakeholderId) {
        this.stakeholderId = stakeholderId;
    }
    
    public String getAssignmentType() {
        return assignmentType;
    }
    
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }
    
    public LocalDate getAssignmentDate() {
        return assignmentDate;
    }
    
    public void setAssignmentDate(LocalDate assignmentDate) {
        this.assignmentDate = assignmentDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}