package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApprovalWorkflowsDTO {
    
    private String recCode;
    private String workflowName;
    private String workflowType;
    private String workflowDescription;
    
    // JSON fields converted to structured objects
    private TriggerConditionsDTO triggerConditions;
    private List<WorkflowStepDTO> workflowSteps;
    
    // Configuration
    private Boolean isActive;
    private Boolean isDefault;
    private Integer priority;
    
    // Metadata
    private String workflowNotes;
    
    // Audit fields
    private Boolean activeFlag;
    private LocalDateTime insertDate;
    private LocalDateTime updateDate;
    
    // Computed fields
    private Integer totalSteps;
    private Boolean hasParallelSteps;
    private Boolean canEdit;
    private Boolean canDelete;
    private Integer usageCount; // How many times this workflow is being used
    
    // Constructors
    public ApprovalWorkflowsDTO() {
    }
    
    // Inner classes for structured JSON data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TriggerConditionsDTO {
        private Double minAmount;
        private Double maxAmount;
        private List<String> itemCategories;
        private List<String> locations;
        private List<String> projectTypes;
        private List<String> requestorRoles;
        private Map<String, Object> customConditions;
        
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
    public static class WorkflowStepDTO {
        private Integer stepNumber;
        private String stepName;
        private String stepDescription;
        private String approverRole;
        private List<String> approverUsers; // Specific users who can approve
        private Boolean isParallel; // Can this step run in parallel with others
        private Boolean isRequired; // Is this step mandatory
        private Boolean isConditional; // Does this step have conditions
        private Map<String, Object> stepConditions; // Conditions for this step
        private Integer timeoutHours; // Auto-escalation timeout
        private String escalationRole; // Role to escalate to if timeout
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
    
    // Main DTO Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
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
    
    public TriggerConditionsDTO getTriggerConditions() {
        return triggerConditions;
    }
    
    public void setTriggerConditions(TriggerConditionsDTO triggerConditions) {
        this.triggerConditions = triggerConditions;
    }
    
    public List<WorkflowStepDTO> getWorkflowSteps() {
        return workflowSteps;
    }
    
    public void setWorkflowSteps(List<WorkflowStepDTO> workflowSteps) {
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
    
    public Integer getTotalSteps() {
        return totalSteps;
    }
    
    public void setTotalSteps(Integer totalSteps) {
        this.totalSteps = totalSteps;
    }
    
    public Boolean getHasParallelSteps() {
        return hasParallelSteps;
    }
    
    public void setHasParallelSteps(Boolean hasParallelSteps) {
        this.hasParallelSteps = hasParallelSteps;
    }
    
    public Boolean getCanEdit() {
        return canEdit;
    }
    
    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }
    
    public Boolean getCanDelete() {
        return canDelete;
    }
    
    public void setCanDelete(Boolean canDelete) {
        this.canDelete = canDelete;
    }
    
    public Integer getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
}