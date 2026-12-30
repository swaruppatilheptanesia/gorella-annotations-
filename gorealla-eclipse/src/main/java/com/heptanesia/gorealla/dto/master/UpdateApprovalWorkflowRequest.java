package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateApprovalWorkflowRequest {
    
    @Size(max = 100, message = "Workflow name must not exceed 100 characters")
    private String workflowName;
    
    @Size(max = 50, message = "Workflow type must not exceed 50 characters")
    @Pattern(regexp = "Indent|RFQ|PO|GRN|StockTransfer|Invoice|Payment|Leave|Expense", 
             message = "Invalid workflow type")
    private String workflowType;
    
    @Size(max = 5000, message = "Workflow description must not exceed 5000 characters")
    private String workflowDescription;
    
    // Trigger conditions
    @Valid
    private TriggerConditionsUpdateRequest triggerConditions;
    
    // Workflow steps
    @Valid
    @Size(max = 10, message = "Cannot have more than 10 workflow steps")
    private List<WorkflowStepUpdateRequest> workflowSteps;
    
    // Configuration
    private Boolean isActive;
    
    private Boolean isDefault;
    
    @Min(value = 0, message = "Priority cannot be negative")
    @Max(value = 100, message = "Priority cannot exceed 100")
    private Integer priority;
    
    @Size(max = 5000, message = "Workflow notes must not exceed 5000 characters")
    private String workflowNotes;
    
    // Inner classes for update structure
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TriggerConditionsUpdateRequest {
        
        @DecimalMin(value = "0.0", message = "Minimum amount cannot be negative")
        private Double minAmount;
        
        @DecimalMin(value = "0.0", message = "Maximum amount cannot be negative")
        private Double maxAmount;
        
        private List<String> itemCategories;
        
        private List<String> locations;
        
        private List<String> projectTypes;
        
        private List<String> requestorRoles;
        
        private Map<String, Object> customConditions;
        
        // Custom validation
        @AssertTrue(message = "Maximum amount must be greater than minimum amount")
        public boolean isValidAmountRange() {
            if (minAmount != null && maxAmount != null) {
                return maxAmount >= minAmount;
            }
            return true;
        }
        
        // Getters and Setters
        public Double getMinAmount() {
            return minAmount;
        }
        
        public void setMinAmount(Double minAmount) {
            this.minAmount = minAmount;
        }
        
        public Double getMaxAmount() {
            return maxAmount;
        }
        
        public void setMaxAmount(Double maxAmount) {
            this.maxAmount = maxAmount;
        }
        
        public List<String> getItemCategories() {
            return itemCategories;
        }
        
        public void setItemCategories(List<String> itemCategories) {
            this.itemCategories = itemCategories;
        }
        
        public List<String> getLocations() {
            return locations;
        }
        
        public void setLocations(List<String> locations) {
            this.locations = locations;
        }
        
        public List<String> getProjectTypes() {
            return projectTypes;
        }
        
        public void setProjectTypes(List<String> projectTypes) {
            this.projectTypes = projectTypes;
        }
        
        public List<String> getRequestorRoles() {
            return requestorRoles;
        }
        
        public void setRequestorRoles(List<String> requestorRoles) {
            this.requestorRoles = requestorRoles;
        }
        
        public Map<String, Object> getCustomConditions() {
            return customConditions;
        }
        
        public void setCustomConditions(Map<String, Object> customConditions) {
            this.customConditions = customConditions;
        }
    }
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WorkflowStepUpdateRequest {
        
        @Min(value = 1, message = "Step number must be at least 1")
        @Max(value = 10, message = "Step number cannot exceed 10")
        private Integer stepNumber;
        
        @Size(max = 100, message = "Step name must not exceed 100 characters")
        private String stepName;
        
        @Size(max = 500, message = "Step description must not exceed 500 characters")
        private String stepDescription;
        
        @Size(max = 50, message = "Approver role must not exceed 50 characters")
        private String approverRole;
        
        private List<String> approverUsers;
        
        private Boolean isParallel;
        
        private Boolean isRequired;
        
        private Boolean isConditional;
        
        private Map<String, Object> stepConditions;
        
        @Min(value = 1, message = "Timeout hours must be at least 1")
        @Max(value = 168, message = "Timeout hours cannot exceed 168 (1 week)")
        private Integer timeoutHours;
        
        @Size(max = 50, message = "Escalation role must not exceed 50 characters")
        private String escalationRole;
        
        private Map<String, Object> stepMetadata;
        
        // Getters and Setters
        public Integer getStepNumber() {
            return stepNumber;
        }
        
        public void setStepNumber(Integer stepNumber) {
            this.stepNumber = stepNumber;
        }
        
        public String getStepName() {
            return stepName;
        }
        
        public void setStepName(String stepName) {
            this.stepName = stepName;
        }
        
        public String getStepDescription() {
            return stepDescription;
        }
        
        public void setStepDescription(String stepDescription) {
            this.stepDescription = stepDescription;
        }
        
        public String getApproverRole() {
            return approverRole;
        }
        
        public void setApproverRole(String approverRole) {
            this.approverRole = approverRole;
        }
        
        public List<String> getApproverUsers() {
            return approverUsers;
        }
        
        public void setApproverUsers(List<String> approverUsers) {
            this.approverUsers = approverUsers;
        }
        
        public Boolean getIsParallel() {
            return isParallel;
        }
        
        public void setIsParallel(Boolean isParallel) {
            this.isParallel = isParallel;
        }
        
        public Boolean getIsRequired() {
            return isRequired;
        }
        
        public void setIsRequired(Boolean isRequired) {
            this.isRequired = isRequired;
        }
        
        public Boolean getIsConditional() {
            return isConditional;
        }
        
        public void setIsConditional(Boolean isConditional) {
            this.isConditional = isConditional;
        }
        
        public Map<String, Object> getStepConditions() {
            return stepConditions;
        }
        
        public void setStepConditions(Map<String, Object> stepConditions) {
            this.stepConditions = stepConditions;
        }
        
        public Integer getTimeoutHours() {
            return timeoutHours;
        }
        
        public void setTimeoutHours(Integer timeoutHours) {
            this.timeoutHours = timeoutHours;
        }
        
        public String getEscalationRole() {
            return escalationRole;
        }
        
        public void setEscalationRole(String escalationRole) {
            this.escalationRole = escalationRole;
        }
        
        public Map<String, Object> getStepMetadata() {
            return stepMetadata;
        }
        
        public void setStepMetadata(Map<String, Object> stepMetadata) {
            this.stepMetadata = stepMetadata;
        }
    }
    
    // Main Request Getters and Setters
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
    
    public TriggerConditionsUpdateRequest getTriggerConditions() {
        return triggerConditions;
    }
    
    public void setTriggerConditions(TriggerConditionsUpdateRequest triggerConditions) {
        this.triggerConditions = triggerConditions;
    }
    
    public List<WorkflowStepUpdateRequest> getWorkflowSteps() {
        return workflowSteps;
    }
    
    public void setWorkflowSteps(List<WorkflowStepUpdateRequest> workflowSteps) {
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