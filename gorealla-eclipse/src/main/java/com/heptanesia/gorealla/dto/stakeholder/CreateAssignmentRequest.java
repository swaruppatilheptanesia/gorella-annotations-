package com.heptanesia.gorealla.dto.stakeholder;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateAssignmentRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @NotBlank(message = "Stakeholder ID is required")
    private String stakeholderId;
    
    @NotBlank(message = "Assignment type is required")
    @Pattern(regexp = "Primary|Secondary|Consultant", message = "Invalid assignment type")
    private String assignmentType;
    
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date cannot be in the past")
    private LocalDate startDate;
    
    @Future(message = "End date must be in the future")
    private LocalDate endDate;
    
    @DecimalMin(value = "0.0", message = "Contract amount cannot be negative")
    private BigDecimal contractAmount;
    
    private String notes;
    
    // Validation
    @AssertTrue(message = "End date must be after start date")
    private boolean isValidDateRange() {
        if (startDate != null && endDate != null) {
            return endDate.isAfter(startDate);
        }
        return true;
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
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