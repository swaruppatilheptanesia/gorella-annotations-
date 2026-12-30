package com.heptanesia.gorealla.dto.stakeholder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateUnifiedAssignmentRequest {
    
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @NotBlank(message = "Assignee type is required")
    @Pattern(regexp = "^(USER|STAKEHOLDER)$", message = "Assignee type must be USER or STAKEHOLDER")
    private String assigneeType;
    
    @NotBlank(message = "Assignee ID is required")
    private String assigneeId; // Either userId or stakeholderId
    
    @NotBlank(message = "Assignment type is required")
    private String assignmentType; // Primary, Secondary, Consultant, etc.
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    private LocalDate endDate;
    private BigDecimal contractAmount;
    private String notes;
    
    // Constructors
    public CreateUnifiedAssignmentRequest() {}
    
    public CreateUnifiedAssignmentRequest(String nodeId, String assigneeType, String assigneeId, 
                                        String assignmentType, LocalDate startDate) {
        this.nodeId = nodeId;
        this.assigneeType = assigneeType;
        this.assigneeId = assigneeId;
        this.assignmentType = assignmentType;
        this.startDate = startDate;
    }
    
    // Helper methods
    public boolean isUserAssignment() {
        return "USER".equals(assigneeType);
    }
    
    public boolean isStakeholderAssignment() {
        return "STAKEHOLDER".equals(assigneeType);
    }
    
    // Factory methods for easier creation
    public static CreateUnifiedAssignmentRequest forUser(String nodeId, String userId, 
                                                       String assignmentType, LocalDate startDate) {
        return new CreateUnifiedAssignmentRequest(nodeId, "USER", userId, assignmentType, startDate);
    }
    
    public static CreateUnifiedAssignmentRequest forStakeholder(String nodeId, String stakeholderId, 
                                                              String assignmentType, LocalDate startDate) {
        return new CreateUnifiedAssignmentRequest(nodeId, "STAKEHOLDER", stakeholderId, assignmentType, startDate);
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getAssigneeType() {
        return assigneeType;
    }
    
    public void setAssigneeType(String assigneeType) {
        this.assigneeType = assigneeType;
    }
    
    public String getAssigneeId() {
        return assigneeId;
    }
    
    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }
    
    public String getAssignmentType() {
        return assignmentType;
    }
    
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getContractAmount() {
        return contractAmount;
    }
    
    public void setContractAmount(BigDecimal contractAmount) {
        this.contractAmount = contractAmount;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}