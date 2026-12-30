package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Indents", indexes = {
    @Index(name = "uk_indent_number", columnList = "IndentNumber", unique = true),
    @Index(name = "idx_project_indents", columnList = "TreeNodeId,IndentStatus,ProcurementStatus"),
    @Index(name = "idx_requestor_indents", columnList = "RequestedBy,RequestedDate"),
    @Index(name = "idx_approval_status", columnList = "ApprovalStatus,CurrentApprovalStep"),
    @Index(name = "idx_procurement_status", columnList = "ProcurementStatus,RequiredByDate"),
    @Index(name = "idx_urgent_indents", columnList = "IsUrgent,RequiredByDate"),
    @Index(name = "idx_location_indents", columnList = "LocationId,IndentStatus"),
    @Index(name = "idx_budget_tracking", columnList = "BudgetCode,IsBudgetApproved"),
    @Index(name = "idx_date_ranges", columnList = "RequestedDate,RequiredByDate,ExpectedDeliveryDate")
})
public class Indents extends BaseEntity {
    
    @Column(name = "IndentNumber", length = 50, nullable = false, unique = true)
    private String indentNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TreeNodeId", nullable = false)
    private TreeNodes projectNode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LocationId")
    private Locations location;
    
    // Indent Details
    @Column(name = "IndentTitle", length = 200, nullable = false)
    private String indentTitle;
    
    @Column(name = "IndentDescription", columnDefinition = "TEXT")
    private String indentDescription;
    
    @Column(name = "IndentType", length = 30)
    private String indentType = "Material"; // Material, Service, Both
    
    @Column(name = "Priority", length = 20)
    private String priority = "Normal"; // Urgent, High, Normal, Low
    
    // Requestor Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RequestedBy", nullable = false)
    private User requestedBy;
    
    @Column(name = "RequestorDepartment", length = 100)
    private String requestorDepartment;
    
    @Column(name = "RequestedDate", nullable = false)
    private LocalDate requestedDate;
    
    @Column(name = "RequiredByDate")
    private LocalDate requiredByDate;
    
    // Purpose and Justification
    @Column(name = "PurposeOfIndent", columnDefinition = "TEXT")
    private String purposeOfIndent;
    
    @Column(name = "WorkDescription", columnDefinition = "TEXT")
    private String workDescription;
    
    @Column(name = "Justification", columnDefinition = "TEXT")
    private String justification;
    
    // Budget Information
    @Column(name = "EstimatedBudget", precision = 15, scale = 2)
    private BigDecimal estimatedBudget;
    
    @Column(name = "BudgetCode", length = 50)
    private String budgetCode;
    
    @Column(name = "IsBudgetApproved")
    private Boolean isBudgetApproved = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BudgetApprovedBy")
    private User budgetApprovedBy;
    
    @Column(name = "BudgetApprovedDate")
    private LocalDateTime budgetApprovedDate;
    
    // Approval Workflow
    @Column(name = "RequiresApproval")
    private Boolean requiresApproval = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApprovalWorkflowId")
    private ApprovalWorkflows approvalWorkflow;
    
    @Column(name = "CurrentApprovalStep")
    private Integer currentApprovalStep = 0;
    
    @Column(name = "ApprovalStatus", length = 20)
    private String approvalStatus = "Pending"; // Pending, InProgress, Approved, Rejected, Cancelled
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApprovedBy")
    private User approvedBy;
    
    @Column(name = "ApprovedDate")
    private LocalDateTime approvedDate;
    
    @Column(name = "RejectionReason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Procurement Status
    @Column(name = "ProcurementStatus", length = 30)
    private String procurementStatus = "Open"; // Open, PartiallyProcessed, FullyProcessed, Cancelled, Closed
    
    @Column(name = "TotalItemsCount")
    private Integer totalItemsCount = 0;
    
    @Column(name = "ProcessedItemsCount")
    private Integer processedItemsCount = 0;
    
    // Special Instructions
    @Column(name = "DeliveryInstructions", columnDefinition = "TEXT")
    private String deliveryInstructions;
    
    @Column(name = "QualityRequirements", columnDefinition = "TEXT")
    private String qualityRequirements;
    
    @Column(name = "SpecialTerms", columnDefinition = "TEXT")
    private String specialTerms;
    
    // Dates and Timeline
    @Column(name = "ExpectedRFQDate")
    private LocalDate expectedRFQDate;
    
    @Column(name = "ExpectedPODate")
    private LocalDate expectedPODate;
    
    @Column(name = "ExpectedDeliveryDate")
    private LocalDate expectedDeliveryDate;
    
    // Status and Tracking
    @Column(name = "IndentStatus", length = 20)
    private String indentStatus = "Draft"; // Draft, Submitted, Processing, Completed, Cancelled
    
    @Column(name = "IsUrgent")
    private Boolean isUrgent = false;
    
    // Metadata
    @Column(name = "IndentNotes", columnDefinition = "TEXT")
    private String indentNotes;
    
    @Column(name = "AttachmentCount")
    private Integer attachmentCount = 0;
    
    @Column(name = "LastStatusUpdate")
    private LocalDateTime lastStatusUpdate;
    
    // Constructors
    public Indents() {
        super();
    }
    
    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (this.lastStatusUpdate == null) {
            this.lastStatusUpdate = LocalDateTime.now();
        }
    }
    
    // Getters and Setters
    public String getIndentNumber() {
        return indentNumber;
    }
    
    public void setIndentNumber(String indentNumber) {
        this.indentNumber = indentNumber;
    }
    
    public TreeNodes getTreeNode() {
        return projectNode;
    }
    
    public void setTreeNode(TreeNodes projectNode) {
        this.projectNode = projectNode;
    }
    
    public Locations getLocation() {
        return location;
    }
    
    public void setLocation(Locations location) {
        this.location = location;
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
    
    public User getRequestedBy() {
        return requestedBy;
    }
    
    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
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
    
    public User getBudgetApprovedBy() {
        return budgetApprovedBy;
    }
    
    public void setBudgetApprovedBy(User budgetApprovedBy) {
        this.budgetApprovedBy = budgetApprovedBy;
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
    
    public ApprovalWorkflows getApprovalWorkflow() {
        return approvalWorkflow;
    }
    
    public void setApprovalWorkflow(ApprovalWorkflows approvalWorkflow) {
        this.approvalWorkflow = approvalWorkflow;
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
    
    public User getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(User approvedBy) {
        this.approvedBy = approvedBy;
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
    
    // Helper methods
    public String getTreeNodeId() {
        return projectNode != null ? projectNode.getRecCode() : null;
    }
    
    public String getLocationId() {
        return location != null ? location.getRecCode() : null;
    }
    
    public String getRequestedById() {
        return requestedBy != null ? requestedBy.getRecCode() : null;
    }
    
    public String getBudgetApprovedById() {
        return budgetApprovedBy != null ? budgetApprovedBy.getRecCode() : null;
    }
    
    public String getApprovedById() {
        return approvedBy != null ? approvedBy.getRecCode() : null;
    }
    
    public String getApprovalWorkflowId() {
        return approvalWorkflow != null ? approvalWorkflow.getRecCode() : null;
    }
}