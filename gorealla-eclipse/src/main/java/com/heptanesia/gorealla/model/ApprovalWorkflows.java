package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ApprovalWorkflows", indexes = {
    @Index(name = "uk_workflow_name", columnList = "WorkflowName", unique = true),
    @Index(name = "idx_workflow_type", columnList = "WorkflowType,IsActive,Priority"),
    @Index(name = "idx_default_workflows", columnList = "WorkflowType,IsDefault,IsActive")
})
public class ApprovalWorkflows extends BaseEntity {
    
    @Column(name = "WorkflowName", length = 100, nullable = false, unique = true)
    private String workflowName;
    
    @Column(name = "WorkflowType", length = 50, nullable = false)
    private String workflowType; // Indent, RFQ, PO, GRN, StockTransfer, etc.
    
    @Column(name = "WorkflowDescription", columnDefinition = "TEXT")
    private String workflowDescription;
    
    // JSON fields stored as String and converted using helper methods
    @Column(name = "TriggerConditions", columnDefinition = "JSON")
    private String triggerConditions; // Amount thresholds, item categories, locations, etc.
    
    @Column(name = "WorkflowSteps", columnDefinition = "JSON")
    private String workflowSteps; // Array of steps with roles, sequence, parallel/sequential
    
    // Configuration
    @Column(name = "IsActive")
    private Boolean isActive = true;
    
    @Column(name = "IsDefault")
    private Boolean isDefault = false; // Default workflow for this type
    
    @Column(name = "Priority")
    private Integer priority = 0; // Higher priority workflows are evaluated first
    
    // Metadata
    @Column(name = "WorkflowNotes", columnDefinition = "TEXT")
    private String workflowNotes;
    
    // Constructors
    public ApprovalWorkflows() {
        super();
    }
    
    // Getters and Setters
    public String getWorkflowName() {
        return workflowName;
    }
    
    public void setWorkflowName(String workflowName) {
        this.workflowName = workflowName;
    }
    
    public String getWorkflowType() {
        return workflowType;
    }
    
    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }
    
    public String getWorkflowDescription() {
        return workflowDescription;
    }
    
    public void setWorkflowDescription(String workflowDescription) {
        this.workflowDescription = workflowDescription;
    }
    
    public String getTriggerConditions() {
        return triggerConditions;
    }
    
    public void setTriggerConditions(String triggerConditions) {
        this.triggerConditions = triggerConditions;
    }
    
    public String getWorkflowSteps() {
        return workflowSteps;
    }
    
    public void setWorkflowSteps(String workflowSteps) {
        this.workflowSteps = workflowSteps;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public String getWorkflowNotes() {
        return workflowNotes;
    }
    
    public void setWorkflowNotes(String workflowNotes) {
        this.workflowNotes = workflowNotes;
    }
}