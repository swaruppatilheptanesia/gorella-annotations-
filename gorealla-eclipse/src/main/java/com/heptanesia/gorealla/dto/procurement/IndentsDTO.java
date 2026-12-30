package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IndentsDTO {
    
    private String recCode;
    private String indentNumber;
    
    // Project and Location
    private String projectNodeId;
    private String projectNodeName;
    private String locationId;
    private String locationName;
    
    // Indent Details
    private String indentTitle;
    private String indentDescription;
    private String indentType;
    private String priority;
    
    // Requestor Information
    private String requestedById;
    private String requestedByName;
    private String requestorDepartment;
    private LocalDate requestedDate;
    private LocalDate requiredByDate;
    
    // Purpose and Justification
    private String purposeOfIndent;
    private String workDescription;
    private String justification;
    
    // Budget Information
    private BigDecimal estimatedBudget;
    private String budgetCode;
    private Boolean isBudgetApproved;
    private String budgetApprovedById;
    private String budgetApprovedByName;
    private LocalDateTime budgetApprovedDate;
    
    // Approval Workflow
    private Boolean requiresApproval;
    private String approvalWorkflowId;
    private String approvalWorkflowName;
    private Integer currentApprovalStep;
    private String approvalStatus;
    private String approvedById;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String rejectionReason;
    
    // Procurement Status
    private String procurementStatus;
    private Integer totalItemsCount;
    private Integer processedItemsCount;
    
    // Special Instructions
    private String deliveryInstructions;
    private String qualityRequirements;
    private String specialTerms;
    
    // Dates and Timeline
    private LocalDate expectedRFQDate;
    private LocalDate expectedPODate;
    private LocalDate expectedDeliveryDate;
    
    // Status and Tracking
    private String indentStatus;
    private Boolean isUrgent;
    
    // Metadata
    private String indentNotes;
    private Integer attachmentCount;
    private LocalDateTime lastStatusUpdate;
    
    // Audit fields
    private Boolean activeFlag;
    private LocalDateTime insertDate;
    private LocalDateTime updateDate;
    
    // Related data
    private List<IndentItemsDTO> indentItems;
    
    // Computed fields
    private BigDecimal totalEstimatedAmount;
    private Integer pendingItemsCount;
    private Boolean canEdit;
    private Boolean canApprove;
    private Boolean canCancel;
    
    // Constructors
    public IndentsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getIndentNumber() {
        return indentNumber;
    }
    
    public void setIndentNumber(String indentNumber) {
        this.indentNumber = indentNumber;
    }
    
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getTreeNodeName() {
        return projectNodeName;
    }
    
    public void setTreeNodeName(String projectNodeName) {
        this.projectNodeName = projectNodeName;
    }
    
    public String getLocationId() {
        return locationId;
    }
    
    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }
    
    public String getLocationName() {
        return locationName;
    }
    
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
    
    public String getIndentTitle() {
        return indentTitle;
    }
    
    public void setIndentTitle(String indentTitle) {
        this.indentTitle = indentTitle;
    }
    
    public String getIndentDescription() {
        return indentDescription;
    }
    
    public void setIndentDescription(String indentDescription) {
        this.indentDescription = indentDescription;
    }
    
    public String getIndentType() {
        return indentType;
    }
    
    public void setIndentType(String indentType) {
        this.indentType = indentType;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getRequestedById() {
        return requestedById;
    }
    
    public void setRequestedById(String requestedById) {
        this.requestedById = requestedById;
    }
    
    public String getRequestedByName() {
        return requestedByName;
    }
    
    public void setRequestedByName(String requestedByName) {
        this.requestedByName = requestedByName;
    }
    
    public String getRequestorDepartment() {
        return requestorDepartment;
    }
    
    public void setRequestorDepartment(String requestorDepartment) {
        this.requestorDepartment = requestorDepartment;
    }
    
    public LocalDate getRequestedDate() {
        return requestedDate;
    }
    
    public void setRequestedDate(LocalDate requestedDate) {
        this.requestedDate = requestedDate;
    }
    
    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }
    
    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
    }
    
    public String getPurposeOfIndent() {
        return purposeOfIndent;
    }
    
    public void setPurposeOfIndent(String purposeOfIndent) {
        this.purposeOfIndent = purposeOfIndent;
    }
    
    public String getWorkDescription() {
        return workDescription;
    }
    
    public void setWorkDescription(String workDescription) {
        this.workDescription = workDescription;
    }
    
    public String getJustification() {
        return justification;
    }
    
    public void setJustification(String justification) {
        this.justification = justification;
    }
    
    public BigDecimal getEstimatedBudget() {
        return estimatedBudget;
    }
    
    public void setEstimatedBudget(BigDecimal estimatedBudget) {
        this.estimatedBudget = estimatedBudget;
    }
    
    public String getBudgetCode() {
        return budgetCode;
    }
    
    public void setBudgetCode(String budgetCode) {
        this.budgetCode = budgetCode;
    }
    
    public Boolean getIsBudgetApproved() {
        return isBudgetApproved;
    }
    
    public void setIsBudgetApproved(Boolean isBudgetApproved) {
        this.isBudgetApproved = isBudgetApproved;
    }
    
    public String getBudgetApprovedById() {
        return budgetApprovedById;
    }
    
    public void setBudgetApprovedById(String budgetApprovedById) {
        this.budgetApprovedById = budgetApprovedById;
    }
    
    public String getBudgetApprovedByName() {
        return budgetApprovedByName;
    }
    
    public void setBudgetApprovedByName(String budgetApprovedByName) {
        this.budgetApprovedByName = budgetApprovedByName;
    }
    
    public LocalDateTime getBudgetApprovedDate() {
        return budgetApprovedDate;
    }
    
    public void setBudgetApprovedDate(LocalDateTime budgetApprovedDate) {
        this.budgetApprovedDate = budgetApprovedDate;
    }
    
    public Boolean getRequiresApproval() {
        return requiresApproval;
    }
    
    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
    
    public String getApprovalWorkflowId() {
        return approvalWorkflowId;
    }
    
    public void setApprovalWorkflowId(String approvalWorkflowId) {
        this.approvalWorkflowId = approvalWorkflowId;
    }
    
    public String getApprovalWorkflowName() {
        return approvalWorkflowName;
    }
    
    public void setApprovalWorkflowName(String approvalWorkflowName) {
        this.approvalWorkflowName = approvalWorkflowName;
    }
    
    public Integer getCurrentApprovalStep() {
        return currentApprovalStep;
    }
    
    public void setCurrentApprovalStep(Integer currentApprovalStep) {
        this.currentApprovalStep = currentApprovalStep;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public String getApprovedById() {
        return approvedById;
    }
    
    public void setApprovedById(String approvedById) {
        this.approvedById = approvedById;
    }
    
    public String getApprovedByName() {
        return approvedByName;
    }
    
    public void setApprovedByName(String approvedByName) {
        this.approvedByName = approvedByName;
    }
    
    public LocalDateTime getApprovedDate() {
        return approvedDate;
    }
    
    public void setApprovedDate(LocalDateTime approvedDate) {
        this.approvedDate = approvedDate;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public String getProcurementStatus() {
        return procurementStatus;
    }
    
    public void setProcurementStatus(String procurementStatus) {
        this.procurementStatus = procurementStatus;
    }
    
    public Integer getTotalItemsCount() {
        return totalItemsCount;
    }
    
    public void setTotalItemsCount(Integer totalItemsCount) {
        this.totalItemsCount = totalItemsCount;
    }
    
    public Integer getProcessedItemsCount() {
        return processedItemsCount;
    }
    
    public void setProcessedItemsCount(Integer processedItemsCount) {
        this.processedItemsCount = processedItemsCount;
    }
    
    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }
    
    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }
    
    public String getQualityRequirements() {
        return qualityRequirements;
    }
    
    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
    }
    
    public String getSpecialTerms() {
        return specialTerms;
    }
    
    public void setSpecialTerms(String specialTerms) {
        this.specialTerms = specialTerms;
    }
    
    public LocalDate getExpectedRFQDate() {
        return expectedRFQDate;
    }
    
    public void setExpectedRFQDate(LocalDate expectedRFQDate) {
        this.expectedRFQDate = expectedRFQDate;
    }
    
    public LocalDate getExpectedPODate() {
        return expectedPODate;
    }
    
    public void setExpectedPODate(LocalDate expectedPODate) {
        this.expectedPODate = expectedPODate;
    }
    
    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }
    
    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }
    
    public String getIndentStatus() {
        return indentStatus;
    }
    
    public void setIndentStatus(String indentStatus) {
        this.indentStatus = indentStatus;
    }
    
    public Boolean getIsUrgent() {
        return isUrgent;
    }
    
    public void setIsUrgent(Boolean isUrgent) {
        this.isUrgent = isUrgent;
    }
    
    public String getIndentNotes() {
        return indentNotes;
    }
    
    public void setIndentNotes(String indentNotes) {
        this.indentNotes = indentNotes;
    }
    
    public Integer getAttachmentCount() {
        return attachmentCount;
    }
    
    public void setAttachmentCount(Integer attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
    
    public LocalDateTime getLastStatusUpdate() {
        return lastStatusUpdate;
    }
    
    public void setLastStatusUpdate(LocalDateTime lastStatusUpdate) {
        this.lastStatusUpdate = lastStatusUpdate;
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
    
    public List<IndentItemsDTO> getIndentItems() {
        return indentItems;
    }
    
    public void setIndentItems(List<IndentItemsDTO> indentItems) {
        this.indentItems = indentItems;
    }
    
    public BigDecimal getTotalEstimatedAmount() {
        return totalEstimatedAmount;
    }
    
    public void setTotalEstimatedAmount(BigDecimal totalEstimatedAmount) {
        this.totalEstimatedAmount = totalEstimatedAmount;
    }
    
    public Integer getPendingItemsCount() {
        return pendingItemsCount;
    }
    
    public void setPendingItemsCount(Integer pendingItemsCount) {
        this.pendingItemsCount = pendingItemsCount;
    }
    
    public Boolean getCanEdit() {
        return canEdit;
    }
    
    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }
    
    public Boolean getCanApprove() {
        return canApprove;
    }
    
    public void setCanApprove(Boolean canApprove) {
        this.canApprove = canApprove;
    }
    
    public Boolean getCanCancel() {
        return canCancel;
    }
    
    public void setCanCancel(Boolean canCancel) {
        this.canCancel = canCancel;
    }
}