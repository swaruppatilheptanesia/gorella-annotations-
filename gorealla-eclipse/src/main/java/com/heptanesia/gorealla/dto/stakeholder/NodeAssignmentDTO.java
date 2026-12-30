package com.heptanesia.gorealla.dto.stakeholder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class NodeAssignmentDTO {
    
    private String recCode;
    private String nodeId;
    private String nodeName;
    
    // Unified assignment fields
    private String assigneeType; // "USER" or "STAKEHOLDER"
    private String assigneeId; // Either userId or stakeholderId
    private String assigneeName;
    private String assigneeEmail;
    private String assigneeDisplayName; // Added missing field
    
    // Legacy fields (for backward compatibility)
    private String stakeholderId;
    private String stakeholderName;
    private String userId;
    private String userName;
    
    private String assignmentType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal contractAmount;
    private String notes;
    private Boolean isActive;
    
    // Additional fields for display
    private String assigneeRole;
    private String assigneeCompany; // For stakeholders
    private String assigneeSpecialization; // For stakeholders
    private String stakeholderType; // Added missing field
    private Boolean isCurrentlyActive;
    private Boolean isDirect;
    
    // Completion and progress fields
    private BigDecimal completionPercentage; // Added missing field
    private Integer daysRemaining; // Added missing field
    
    // Audit fields
    private Boolean activeFlag; // Added missing field
    private LocalDateTime insertDate; // Added missing field
    private LocalDateTime updateDate; // Added missing field
    
    // Constructors
    public NodeAssignmentDTO() {}
    
    // Helper methods
    public boolean isUserAssignment() {
        return "USER".equals(assigneeType);
    }
    
    public boolean isStakeholderAssignment() {
        return "STAKEHOLDER".equals(assigneeType);
    }
    
    public String getDisplayName() {
        if (assigneeName != null) {
            return assigneeName;
        }
        return isUserAssignment() ? userName : stakeholderName;
    }
    
    // Getters and Setters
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
    
    public String getAssigneeName() {
        return assigneeName;
    }
    
    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }
    
    public String getAssigneeEmail() {
        return assigneeEmail;
    }
    
    public void setAssigneeEmail(String assigneeEmail) {
        this.assigneeEmail = assigneeEmail;
    }
    
    // Added missing setter
    public String getAssigneeDisplayName() {
        return assigneeDisplayName;
    }
    
    public void setAssigneeDisplayName(String assigneeDisplayName) {
        this.assigneeDisplayName = assigneeDisplayName;
    }
    
    public String getStakeholderId() {
        return stakeholderId;
    }
    
    public void setStakeholderId(String stakeholderId) {
        this.stakeholderId = stakeholderId;
        if (stakeholderId != null) {
            this.assigneeType = "STAKEHOLDER";
            this.assigneeId = stakeholderId;
        }
    }
    
    public String getStakeholderName() {
        return stakeholderName;
    }
    
    public void setStakeholderName(String stakeholderName) {
        this.stakeholderName = stakeholderName;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
        if (userId != null) {
            this.assigneeType = "USER";
            this.assigneeId = userId;
        }
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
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
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getAssigneeRole() {
        return assigneeRole;
    }
    
    public void setAssigneeRole(String assigneeRole) {
        this.assigneeRole = assigneeRole;
    }
    
    public String getAssigneeCompany() {
        return assigneeCompany;
    }
    
    public void setAssigneeCompany(String assigneeCompany) {
        this.assigneeCompany = assigneeCompany;
    }
    
    public String getAssigneeSpecialization() {
        return assigneeSpecialization;
    }
    
    public void setAssigneeSpecialization(String assigneeSpecialization) {
        this.assigneeSpecialization = assigneeSpecialization;
    }
    
    // Added missing getter/setter for stakeholderType
    public String getStakeholderType() {
        return stakeholderType;
    }
    
    public void setStakeholderType(String stakeholderType) {
        this.stakeholderType = stakeholderType;
    }
    
    public Boolean getIsCurrentlyActive() {
        return isCurrentlyActive;
    }
    
    public void setIsCurrentlyActive(Boolean isCurrentlyActive) {
        this.isCurrentlyActive = isCurrentlyActive;
    }
    
    // Added missing getter/setter for completionPercentage
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    // Added missing getter/setter for daysRemaining
    public Integer getDaysRemaining() {
        return daysRemaining;
    }
    
    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }
    
    // Added missing getter/setter for activeFlag
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    // Added missing getter/setter for insertDate
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    // Added missing getter/setter for updateDate
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }

	public Boolean getIsDirect() {
		return isDirect;
	}

	public void setIsDirect(Boolean isDirect) {
		this.isDirect = isDirect;
	}
}