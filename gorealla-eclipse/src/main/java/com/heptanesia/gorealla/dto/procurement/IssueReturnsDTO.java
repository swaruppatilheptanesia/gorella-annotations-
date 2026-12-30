package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IssueReturnsDTO extends BaseDTO {
    
    @NotBlank(message = "Return number is required")
    @Size(max = 50, message = "Return number must not exceed 50 characters")
    private String returnNumber;
    
    @NotBlank(message = "Issue ID is required")
    private String issueId;
    private String issueNumber;
    
    // Return Details
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;
    
    private LocalTime returnTime;
    
    @Size(max = 20, message = "Return type must not exceed 20 characters")
    private String returnType; // WorkCompletion, Excess, Damaged, Emergency, EarlyReturn
    
    private String returnReason;
    
    // Work Information
    @NotBlank(message = "Work completion status is required")
    @Size(max = 20, message = "Work completion status must not exceed 20 characters")
    private String workCompletionStatus; // Completed, PartiallyCompleted, Suspended, Cancelled
    
    @Size(max = 20, message = "Work quality assessment must not exceed 20 characters")
    private String workQualityAssessment; // Excellent, Good, Satisfactory, Poor
    
    @DecimalMin(value = "0.0", message = "Work completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Work completion percentage cannot exceed 100")
    private BigDecimal workCompletionPercentage;
    
    private LocalDate workCompletionDate;
    
    private String workCompletionRemarks;
    
    // Return Processing Details
    @Size(max = 20, message = "Return status must not exceed 20 characters")
    private String returnStatus; // Submitted, UnderProcessing, QualityCheck, Processed, Closed
    
    private String returnedBy;
    private String returnedByName;
    
    private String receivedBy;
    private String receivedByName;
    
    private String processedBy;
    private String processedByName;
    
    private LocalDate processingDate;
    private LocalDateTime processingCompletedDate;
    
    // Quality Assessment
    @Size(max = 20, message = "Quality check status must not exceed 20 characters")
    private String qualityCheckStatus; // Pending, InProgress, Passed, Failed, Conditional
    
    private Boolean qualityCheckRequired;
    
    private String qualityCheckedBy;
    private String qualityCheckedByName;
    
    private LocalDate qualityCheckDate;
    
    private String qualityCheckRemarks;
    
    // Overall Assessment
    @DecimalMin(value = "1.0", message = "Performance rating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "Performance rating cannot exceed 5.0")
    private BigDecimal overallPerformanceRating;
    
    private Boolean timelyCompletion;
    private Boolean workQualitySatisfactory;
    private Boolean materialUsageOptimal;
    
    // Return Information
    @DecimalMin(value = "0.0", message = "Total return value cannot be negative")
    private BigDecimal totalReturnValue;
    
    @DecimalMin(value = "0.0", message = "Total damage value cannot be negative")
    private BigDecimal totalDamageValue;
    
    @DecimalMin(value = "0.0", message = "Total wastage value cannot be negative")
    private BigDecimal totalWastageValue;
    
    @Min(value = 0, message = "Total return items cannot be negative")
    private Integer totalReturnItems;
    
    // Location Information
    private String returnFromLocationId;
    private String returnFromLocationName;
    
    private String returnToLocationId;
    private String returnToLocationName;
    
    // User Information
    private String returnedToUserId;
    private String returnedToUserName;
    
    // Follow-up and Actions
    private Boolean followUpRequired;
    private LocalDate nextFollowUpDate;
    private String followUpRemarks;
    
    private Boolean vendorFeedbackRequired;
    private Boolean vendorNotificationSent;
    private String vendorFeedback;
    
    // Performance Analysis
    private String lessonsLearned;
    private String improvementSuggestions;
    private String performanceAnalysis;
    
    // Documentation
    private String attachments; // JSON array of attachment references
    private String photos; // JSON array of photo references
    private String inspectionReports; // JSON array of inspection report references
    
    // Computed Fields
    private BigDecimal totalIssuedValue;
    private BigDecimal recoveryPercentage;
    private BigDecimal utilizationEfficiency;
    private Integer delayDays;
    private Boolean isDelayedReturn;
    
    // Item Details (for display purposes)
    private List<IssueReturnItemDTO> returnItems;
    
    // Constructor
    public IssueReturnsDTO() {
        super();
    }
    
    // Getters and Setters
    public String getReturnNumber() {
        return returnNumber;
    }
    
    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }
    
    public String getIssueId() {
        return issueId;
    }
    
    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }
    
    public String getIssueNumber() {
        return issueNumber;
    }
    
    public void setIssueNumber(String issueNumber) {
        this.issueNumber = issueNumber;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public LocalTime getReturnTime() {
        return returnTime;
    }
    
    public void setReturnTime(LocalTime returnTime) {
        this.returnTime = returnTime;
    }
    
    public String getReturnType() {
        return returnType;
    }
    
    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }
    
    public String getReturnReason() {
        return returnReason;
    }
    
    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }
    
    public String getWorkCompletionStatus() {
        return workCompletionStatus;
    }
    
    public void setWorkCompletionStatus(String workCompletionStatus) {
        this.workCompletionStatus = workCompletionStatus;
    }
    
    public String getWorkQualityAssessment() {
        return workQualityAssessment;
    }
    
    public void setWorkQualityAssessment(String workQualityAssessment) {
        this.workQualityAssessment = workQualityAssessment;
    }
    
    public BigDecimal getWorkCompletionPercentage() {
        return workCompletionPercentage;
    }
    
    public void setWorkCompletionPercentage(BigDecimal workCompletionPercentage) {
        this.workCompletionPercentage = workCompletionPercentage;
    }
    
    public LocalDate getWorkCompletionDate() {
        return workCompletionDate;
    }
    
    public void setWorkCompletionDate(LocalDate workCompletionDate) {
        this.workCompletionDate = workCompletionDate;
    }
    
    public String getWorkCompletionRemarks() {
        return workCompletionRemarks;
    }
    
    public void setWorkCompletionRemarks(String workCompletionRemarks) {
        this.workCompletionRemarks = workCompletionRemarks;
    }
    
    public String getReturnStatus() {
        return returnStatus;
    }
    
    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }
    
    public String getReturnedBy() {
        return returnedBy;
    }
    
    public void setReturnedBy(String returnedBy) {
        this.returnedBy = returnedBy;
    }
    
    public String getReturnedByName() {
        return returnedByName;
    }
    
    public void setReturnedByName(String returnedByName) {
        this.returnedByName = returnedByName;
    }
    
    public String getReceivedBy() {
        return receivedBy;
    }
    
    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }
    
    public String getReceivedByName() {
        return receivedByName;
    }
    
    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }
    
    public String getProcessedBy() {
        return processedBy;
    }
    
    public void setProcessedBy(String processedBy) {
        this.processedBy = processedBy;
    }
    
    public String getProcessedByName() {
        return processedByName;
    }
    
    public void setProcessedByName(String processedByName) {
        this.processedByName = processedByName;
    }
    
    public LocalDate getProcessingDate() {
        return processingDate;
    }
    
    public void setProcessingDate(LocalDate processingDate) {
        this.processingDate = processingDate;
    }
    
    public LocalDateTime getProcessingCompletedDate() {
        return processingCompletedDate;
    }
    
    public void setProcessingCompletedDate(LocalDateTime processingCompletedDate) {
        this.processingCompletedDate = processingCompletedDate;
    }
    
    public String getQualityCheckStatus() {
        return qualityCheckStatus;
    }
    
    public void setQualityCheckStatus(String qualityCheckStatus) {
        this.qualityCheckStatus = qualityCheckStatus;
    }
    
    public Boolean getQualityCheckRequired() {
        return qualityCheckRequired;
    }
    
    public void setQualityCheckRequired(Boolean qualityCheckRequired) {
        this.qualityCheckRequired = qualityCheckRequired;
    }
    
    public String getQualityCheckedBy() {
        return qualityCheckedBy;
    }
    
    public void setQualityCheckedBy(String qualityCheckedBy) {
        this.qualityCheckedBy = qualityCheckedBy;
    }
    
    public String getQualityCheckedByName() {
        return qualityCheckedByName;
    }
    
    public void setQualityCheckedByName(String qualityCheckedByName) {
        this.qualityCheckedByName = qualityCheckedByName;
    }
    
    public LocalDate getQualityCheckDate() {
        return qualityCheckDate;
    }
    
    public void setQualityCheckDate(LocalDate qualityCheckDate) {
        this.qualityCheckDate = qualityCheckDate;
    }
    
    public String getQualityCheckRemarks() {
        return qualityCheckRemarks;
    }
    
    public void setQualityCheckRemarks(String qualityCheckRemarks) {
        this.qualityCheckRemarks = qualityCheckRemarks;
    }
    
    public BigDecimal getOverallPerformanceRating() {
        return overallPerformanceRating;
    }
    
    public void setOverallPerformanceRating(BigDecimal overallPerformanceRating) {
        this.overallPerformanceRating = overallPerformanceRating;
    }
    
    public Boolean getTimelyCompletion() {
        return timelyCompletion;
    }
    
    public void setTimelyCompletion(Boolean timelyCompletion) {
        this.timelyCompletion = timelyCompletion;
    }
    
    public Boolean getWorkQualitySatisfactory() {
        return workQualitySatisfactory;
    }
    
    public void setWorkQualitySatisfactory(Boolean workQualitySatisfactory) {
        this.workQualitySatisfactory = workQualitySatisfactory;
    }
    
    public Boolean getMaterialUsageOptimal() {
        return materialUsageOptimal;
    }
    
    public void setMaterialUsageOptimal(Boolean materialUsageOptimal) {
        this.materialUsageOptimal = materialUsageOptimal;
    }
    
    public BigDecimal getTotalReturnValue() {
        return totalReturnValue;
    }
    
    public void setTotalReturnValue(BigDecimal totalReturnValue) {
        this.totalReturnValue = totalReturnValue;
    }
    
    public BigDecimal getTotalDamageValue() {
        return totalDamageValue;
    }
    
    public void setTotalDamageValue(BigDecimal totalDamageValue) {
        this.totalDamageValue = totalDamageValue;
    }
    
    public BigDecimal getTotalWastageValue() {
        return totalWastageValue;
    }
    
    public void setTotalWastageValue(BigDecimal totalWastageValue) {
        this.totalWastageValue = totalWastageValue;
    }
    
    public Integer getTotalReturnItems() {
        return totalReturnItems;
    }
    
    public void setTotalReturnItems(Integer totalReturnItems) {
        this.totalReturnItems = totalReturnItems;
    }
    
    public String getReturnFromLocationId() {
        return returnFromLocationId;
    }
    
    public void setReturnFromLocationId(String returnFromLocationId) {
        this.returnFromLocationId = returnFromLocationId;
    }
    
    public String getReturnFromLocationName() {
        return returnFromLocationName;
    }
    
    public void setReturnFromLocationName(String returnFromLocationName) {
        this.returnFromLocationName = returnFromLocationName;
    }
    
    public String getReturnToLocationId() {
        return returnToLocationId;
    }
    
    public void setReturnToLocationId(String returnToLocationId) {
        this.returnToLocationId = returnToLocationId;
    }
    
    public String getReturnToLocationName() {
        return returnToLocationName;
    }
    
    public void setReturnToLocationName(String returnToLocationName) {
        this.returnToLocationName = returnToLocationName;
    }
    
    public String getReturnedToUserId() {
        return returnedToUserId;
    }
    
    public void setReturnedToUserId(String returnedToUserId) {
        this.returnedToUserId = returnedToUserId;
    }
    
    public String getReturnedToUserName() {
        return returnedToUserName;
    }
    
    public void setReturnedToUserName(String returnedToUserName) {
        this.returnedToUserName = returnedToUserName;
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
    
    public String getFollowUpRemarks() {
        return followUpRemarks;
    }
    
    public void setFollowUpRemarks(String followUpRemarks) {
        this.followUpRemarks = followUpRemarks;
    }
    
    public Boolean getVendorFeedbackRequired() {
        return vendorFeedbackRequired;
    }
    
    public void setVendorFeedbackRequired(Boolean vendorFeedbackRequired) {
        this.vendorFeedbackRequired = vendorFeedbackRequired;
    }
    
    public Boolean getVendorNotificationSent() {
        return vendorNotificationSent;
    }
    
    public void setVendorNotificationSent(Boolean vendorNotificationSent) {
        this.vendorNotificationSent = vendorNotificationSent;
    }
    
    public String getVendorFeedback() {
        return vendorFeedback;
    }
    
    public void setVendorFeedback(String vendorFeedback) {
        this.vendorFeedback = vendorFeedback;
    }
    
    public String getLessonsLearned() {
        return lessonsLearned;
    }
    
    public void setLessonsLearned(String lessonsLearned) {
        this.lessonsLearned = lessonsLearned;
    }
    
    public String getImprovementSuggestions() {
        return improvementSuggestions;
    }
    
    public void setImprovementSuggestions(String improvementSuggestions) {
        this.improvementSuggestions = improvementSuggestions;
    }
    
    public String getPerformanceAnalysis() {
        return performanceAnalysis;
    }
    
    public void setPerformanceAnalysis(String performanceAnalysis) {
        this.performanceAnalysis = performanceAnalysis;
    }
    
    public String getAttachments() {
        return attachments;
    }
    
    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }
    
    public String getPhotos() {
        return photos;
    }
    
    public void setPhotos(String photos) {
        this.photos = photos;
    }
    
    public String getInspectionReports() {
        return inspectionReports;
    }
    
    public void setInspectionReports(String inspectionReports) {
        this.inspectionReports = inspectionReports;
    }
    
    public BigDecimal getTotalIssuedValue() {
        return totalIssuedValue;
    }
    
    public void setTotalIssuedValue(BigDecimal totalIssuedValue) {
        this.totalIssuedValue = totalIssuedValue;
    }
    
    public BigDecimal getRecoveryPercentage() {
        return recoveryPercentage;
    }
    
    public void setRecoveryPercentage(BigDecimal recoveryPercentage) {
        this.recoveryPercentage = recoveryPercentage;
    }
    
    public BigDecimal getUtilizationEfficiency() {
        return utilizationEfficiency;
    }
    
    public void setUtilizationEfficiency(BigDecimal utilizationEfficiency) {
        this.utilizationEfficiency = utilizationEfficiency;
    }
    
    public Integer getDelayDays() {
        return delayDays;
    }
    
    public void setDelayDays(Integer delayDays) {
        this.delayDays = delayDays;
    }
    
    public Boolean getIsDelayedReturn() {
        return isDelayedReturn;
    }
    
    public void setIsDelayedReturn(Boolean isDelayedReturn) {
        this.isDelayedReturn = isDelayedReturn;
    }
    
    public List<IssueReturnItemDTO> getReturnItems() {
        return returnItems;
    }
    
    public void setReturnItems(List<IssueReturnItemDTO> returnItems) {
        this.returnItems = returnItems;
    }
}