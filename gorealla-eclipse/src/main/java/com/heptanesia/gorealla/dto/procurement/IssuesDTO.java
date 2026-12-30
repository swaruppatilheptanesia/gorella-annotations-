package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IssuesDTO extends BaseDTO {
    
    @NotBlank(message = "Issue number is required")
    private String issueNumber;
    
    @NotBlank(message = "Project node is required")
    private String projectNodeId;
    private String projectNodeName;
    
    @NotBlank(message = "Location is required")
    private String locationId;
    private String locationName;
    
    // Issue Details
    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;
    private LocalTime issueTime;
    
    private String issueType; // Work, Maintenance, Emergency, Sample
    
    @NotBlank(message = "Issue purpose is required")
    private String issuePurpose;
    private String workDescription;
    
    // Stakeholders
    @NotBlank(message = "Issued by is required")
    private String issuedBy;
    private String issuedByName;
    
    @NotBlank(message = "Issued to is required")
    private String issuedTo;
    private String issuedToName;
    
    private String stakeholderType; // Contractor, SubContractor, Internal, Vendor
    private String contractorName;
    private String contractorContactPerson;
    private String contractorPhone;
    
    // Work Details
    private String workOrderNumber;
    private String workCategory; // Civil, Electrical, Plumbing, etc.
    private String workScope;
    private String workLocation;
    
    @NotNull(message = "Expected completion date is required")
    private LocalDate expectedWorkCompletionDate;
    private LocalDate actualWorkCompletionDate;
    
    // Status and Progress
    private String issueStatus; // Open, InProgress, Completed, OnHold, Cancelled
    private String workStatus; // NotStarted, InProgress, Completed, Delayed
    private String returnStatus; // Pending, Partial, Completed
    
    @DecimalMin(value = "0.0", message = "Work completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Work completion percentage cannot exceed 100")
    private BigDecimal workCompletionPercentage;
    
    // Quality and Performance
    @DecimalMin(value = "0.0", message = "Performance rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Performance rating cannot exceed 5")
    private BigDecimal performanceRating;
    
    @DecimalMin(value = "0.0", message = "Work quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Work quality rating cannot exceed 5")
    private BigDecimal workQualityRating;
    
    private String qualityNotes;
    private String performanceNotes;
    
    // Financial
    private Boolean securityDepositRequired;
    private Boolean securityDepositCollected;
    
    @DecimalMin(value = "0.0", message = "Security deposit amount cannot be negative")
    private BigDecimal securityDepositAmount;
    
    @DecimalMin(value = "0.0", message = "Work value cannot be negative")
    private BigDecimal workValue;
    
    // Follow-up and Monitoring
    private Boolean followUpRequired;
    private LocalDate nextFollowUpDate;
    private String followUpNotes;
    
    // Additional Information
    private String safetyRequirements;
    private String specialInstructions;
    private String issueRemarks;
    private String attachments;
    
    // Computed Fields
    private Integer totalItems;
    private Integer issuedItems;
    private Integer returnedItems;
    private Integer pendingReturnItems;
    private Boolean isOverdue;
    private Integer daysToCompletion;
    
    // Getters and Setters
    public String getIssueNumber() {
        return issueNumber;
    }
    
    public void setIssueNumber(String issueNumber) {
        this.issueNumber = issueNumber;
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
    
    public LocalDate getIssueDate() {
        return issueDate;
    }
    
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    
    public LocalTime getIssueTime() {
        return issueTime;
    }
    
    public void setIssueTime(LocalTime issueTime) {
        this.issueTime = issueTime;
    }
    
    public String getIssueType() {
        return issueType;
    }
    
    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }
    
    public String getIssuePurpose() {
        return issuePurpose;
    }
    
    public void setIssuePurpose(String issuePurpose) {
        this.issuePurpose = issuePurpose;
    }
    
    public String getWorkDescription() {
        return workDescription;
    }
    
    public void setWorkDescription(String workDescription) {
        this.workDescription = workDescription;
    }
    
    public String getIssuedBy() {
        return issuedBy;
    }
    
    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }
    
    public String getIssuedByName() {
        return issuedByName;
    }
    
    public void setIssuedByName(String issuedByName) {
        this.issuedByName = issuedByName;
    }
    
    public String getIssuedTo() {
        return issuedTo;
    }
    
    public void setIssuedTo(String issuedTo) {
        this.issuedTo = issuedTo;
    }
    
    public String getIssuedToName() {
        return issuedToName;
    }
    
    public void setIssuedToName(String issuedToName) {
        this.issuedToName = issuedToName;
    }
    
    public String getStakeholderType() {
        return stakeholderType;
    }
    
    public void setStakeholderType(String stakeholderType) {
        this.stakeholderType = stakeholderType;
    }
    
    public String getContractorName() {
        return contractorName;
    }
    
    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }
    
    public String getContractorContactPerson() {
        return contractorContactPerson;
    }
    
    public void setContractorContactPerson(String contractorContactPerson) {
        this.contractorContactPerson = contractorContactPerson;
    }
    
    public String getContractorPhone() {
        return contractorPhone;
    }
    
    public void setContractorPhone(String contractorPhone) {
        this.contractorPhone = contractorPhone;
    }
    
    public String getWorkOrderNumber() {
        return workOrderNumber;
    }
    
    public void setWorkOrderNumber(String workOrderNumber) {
        this.workOrderNumber = workOrderNumber;
    }
    
    public String getWorkCategory() {
        return workCategory;
    }
    
    public void setWorkCategory(String workCategory) {
        this.workCategory = workCategory;
    }
    
    public String getWorkScope() {
        return workScope;
    }
    
    public void setWorkScope(String workScope) {
        this.workScope = workScope;
    }
    
    public String getWorkLocation() {
        return workLocation;
    }
    
    public void setWorkLocation(String workLocation) {
        this.workLocation = workLocation;
    }
    
    public LocalDate getExpectedWorkCompletionDate() {
        return expectedWorkCompletionDate;
    }
    
    public void setExpectedWorkCompletionDate(LocalDate expectedWorkCompletionDate) {
        this.expectedWorkCompletionDate = expectedWorkCompletionDate;
    }
    
    public LocalDate getActualWorkCompletionDate() {
        return actualWorkCompletionDate;
    }
    
    public void setActualWorkCompletionDate(LocalDate actualWorkCompletionDate) {
        this.actualWorkCompletionDate = actualWorkCompletionDate;
    }
    
    public String getIssueStatus() {
        return issueStatus;
    }
    
    public void setIssueStatus(String issueStatus) {
        this.issueStatus = issueStatus;
    }
    
    public String getWorkStatus() {
        return workStatus;
    }
    
    public void setWorkStatus(String workStatus) {
        this.workStatus = workStatus;
    }
    
    public String getReturnStatus() {
        return returnStatus;
    }
    
    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }
    
    public BigDecimal getWorkCompletionPercentage() {
        return workCompletionPercentage;
    }
    
    public void setWorkCompletionPercentage(BigDecimal workCompletionPercentage) {
        this.workCompletionPercentage = workCompletionPercentage;
    }
    
    public BigDecimal getPerformanceRating() {
        return performanceRating;
    }
    
    public void setPerformanceRating(BigDecimal performanceRating) {
        this.performanceRating = performanceRating;
    }
    
    public BigDecimal getWorkQualityRating() {
        return workQualityRating;
    }
    
    public void setWorkQualityRating(BigDecimal workQualityRating) {
        this.workQualityRating = workQualityRating;
    }
    
    public String getQualityNotes() {
        return qualityNotes;
    }
    
    public void setQualityNotes(String qualityNotes) {
        this.qualityNotes = qualityNotes;
    }
    
    public String getPerformanceNotes() {
        return performanceNotes;
    }
    
    public void setPerformanceNotes(String performanceNotes) {
        this.performanceNotes = performanceNotes;
    }
    
    public Boolean getSecurityDepositRequired() {
        return securityDepositRequired;
    }
    
    public void setSecurityDepositRequired(Boolean securityDepositRequired) {
        this.securityDepositRequired = securityDepositRequired;
    }
    
    public Boolean getSecurityDepositCollected() {
        return securityDepositCollected;
    }
    
    public void setSecurityDepositCollected(Boolean securityDepositCollected) {
        this.securityDepositCollected = securityDepositCollected;
    }
    
    public BigDecimal getSecurityDepositAmount() {
        return securityDepositAmount;
    }
    
    public void setSecurityDepositAmount(BigDecimal securityDepositAmount) {
        this.securityDepositAmount = securityDepositAmount;
    }
    
    public BigDecimal getWorkValue() {
        return workValue;
    }
    
    public void setWorkValue(BigDecimal workValue) {
        this.workValue = workValue;
    }
    
    public Boolean getFollowUpRequired() {
        return followUpRequired;
    }
    
    public void setFollowUpRequired(Boolean followUpRequired) {
        this.followUpRequired = followUpRequired;
    }
    
    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }
    
    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }
    
    public String getFollowUpNotes() {
        return followUpNotes;
    }
    
    public void setFollowUpNotes(String followUpNotes) {
        this.followUpNotes = followUpNotes;
    }
    
    public String getSafetyRequirements() {
        return safetyRequirements;
    }
    
    public void setSafetyRequirements(String safetyRequirements) {
        this.safetyRequirements = safetyRequirements;
    }
    
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    
    public String getIssueRemarks() {
        return issueRemarks;
    }
    
    public void setIssueRemarks(String issueRemarks) {
        this.issueRemarks = issueRemarks;
    }
    
    public String getAttachments() {
        return attachments;
    }
    
    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
    
    public Integer getTotalItems() {
        return totalItems;
    }
    
    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }
    
    public Integer getIssuedItems() {
        return issuedItems;
    }
    
    public void setIssuedItems(Integer issuedItems) {
        this.issuedItems = issuedItems;
    }
    
    public Integer getReturnedItems() {
        return returnedItems;
    }
    
    public void setReturnedItems(Integer returnedItems) {
        this.returnedItems = returnedItems;
    }
    
    public Integer getPendingReturnItems() {
        return pendingReturnItems;
    }
    
    public void setPendingReturnItems(Integer pendingReturnItems) {
        this.pendingReturnItems = pendingReturnItems;
    }
    
    public Boolean getIsOverdue() {
        return isOverdue;
    }
    
    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }
    
    public Integer getDaysToCompletion() {
        return daysToCompletion;
    }
    
    public void setDaysToCompletion(Integer daysToCompletion) {
        this.daysToCompletion = daysToCompletion;
    }
}