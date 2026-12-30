package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReturnsDTO extends BaseDTO {
    
    @NotBlank(message = "Return number is required")
    @Size(max = 50, message = "Return number must not exceed 50 characters")
    private String returnNumber;
    
    // Source Information
    private String grnId;
    private String grnNumber;
    private String purchaseOrderId;
    private String poNumber;
    
    @NotBlank(message = "Vendor ID is required")
    private String vendorId;
    private String vendorName;
    private String vendorCode;
    
    @NotBlank(message = "Location ID is required")
    private String locationId;
    private String locationName;
    
    private String projectNodeId;
    private String projectNodeName;
    
    // Return Details
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;
    
    @Size(max = 20, message = "Return type must not exceed 20 characters")
    private String returnType; // Quality, Damage, Excess, Wrong, Expired, Warranty
    
    @NotBlank(message = "Return reason is required")
    private String returnReason;
    
    private String returnDescription;
    
    @Size(max = 20, message = "Priority must not exceed 20 characters")
    private String priority; // High, Medium, Low
    
    // Initiator Information
    @NotBlank(message = "Initiated by is required")
    private String initiatedBy;
    private String initiatedByName;
    private LocalDateTime initiatedDate;
    private String initiatedDepartment;
    
    // Status and Processing
    @Size(max = 20, message = "Return status must not exceed 20 characters")
    private String returnStatus; // Draft, Submitted, Approved, InProcess, Completed, Cancelled
    
    @Size(max = 20, message = "Resolution status must not exceed 20 characters")
    private String resolutionStatus; // Pending, Replacement, Refund, Credit, Repair, WriteOff, Escalated
    
    @Size(max = 20, message = "Approval status must not exceed 20 characters")
    private String approvalStatus; // Pending, Approved, Rejected
    
    private String approvedBy;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String approvalComments;
    private String rejectionReason;
    
    // Vendor Interaction
    private Boolean vendorNotified;
    private LocalDateTime vendorNotificationDate;
    private String vendorResponse;
    private LocalDateTime vendorResponseDate;
    private Boolean vendorAcceptance;
    private String vendorComments;
    
    // Quality Assessment
    private Boolean isQualityReturn;
    private Boolean requiresScrapApproval;
    private String qualityIssueType; // Defective, Damaged, NonCompliant, Expired
    private String qualityAssessment;
    private String qualityAssessedBy;
    private String qualityAssessedByName;
    private LocalDate qualityAssessmentDate;
    
    @DecimalMin(value = "0.0", message = "Quality impact rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Quality impact rating cannot exceed 5")
    private BigDecimal qualityImpactRating;
    
    // Financial Impact
    @DecimalMin(value = "0.0", message = "Total return value cannot be negative")
    private BigDecimal totalReturnValue;
    
    @DecimalMin(value = "0.0", message = "Refund amount cannot be negative")
    private BigDecimal refundAmount;
    
    @DecimalMin(value = "0.0", message = "Credit amount cannot be negative")
    private BigDecimal creditAmount;
    
    @DecimalMin(value = "0.0", message = "Replacement cost cannot be negative")
    private BigDecimal replacementCost;
    
    @DecimalMin(value = "0.0", message = "Transportation cost cannot be negative")
    private BigDecimal transportationCost;
    
    @DecimalMin(value = "0.0", message = "Handling cost cannot be negative")
    private BigDecimal handlingCost;
    
    @DecimalMin(value = "0.0", message = "Total cost impact cannot be negative")
    private BigDecimal totalCostImpact;
    
    // Logistics Information
    private String returnMethod; // VendorPickup, SelfDelivery, Courier, OnSite
    private String transporterName;
    private String vehicleNumber;
    private String trackingNumber;
    private String returnAddress;
    
    private LocalDate expectedPickupDate;
    private LocalDate actualPickupDate;
    private String pickupBy;
    private String pickupByName;
    
    // Resolution Details
    private LocalDate expectedResolutionDate;
    private LocalDate actualResolutionDate;
    private String resolutionDetails;
    private String resolutionNotes;
    
    // Replacement Information
    private Boolean replacementRequired;
    private String replacementOrderNumber;
    private LocalDate replacementDeliveryDate;
    private String replacementStatus; // Pending, Ordered, Delivered, Completed
    
    // Follow-up and Monitoring
    private Boolean followUpRequired;
    private LocalDate nextFollowUpDate;
    private String followUpNotes;
    private String escalationLevel; // None, Level1, Level2, Management
    
    // Progress Tracking
    @Min(value = 0, message = "Total items cannot be negative")
    private Integer totalItems;
    
    @Min(value = 0, message = "Processed items cannot be negative")
    private Integer processedItems;
    
    @Min(value = 0, message = "Resolved items cannot be negative")
    private Integer resolvedItems;
    
    @DecimalMin(value = "0.0", message = "Resolution percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Resolution percentage cannot exceed 100")
    private BigDecimal resolutionPercentage;
    
    // Documentation
    private String debitNoteNumber;
    private LocalDate debitNoteDate;
    private String creditNoteNumber;
    private LocalDate creditNoteDate;
    
    // Additional Information
    private String rootCauseAnalysis;
    private String correctiveActions;
    private String preventiveActions;
    private String lessonsLearned;
    private String returnRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    private Boolean isOverdue;
    private Integer daysToResolution;
    private Integer daysOverdue;
    private Boolean isComplexReturn; // Multiple items, high value, or quality issues
    private Boolean requiresManagementApproval;
    private Boolean isPendingVendorResponse;
    private Boolean isHighPriority;
    
    // Vendor Performance Impact
    @DecimalMin(value = "0.0", message = "Vendor rating impact cannot be negative")
    @DecimalMax(value = "5.0", message = "Vendor rating impact cannot exceed 5")
    private BigDecimal vendorRatingImpact;
    
    private Boolean affectsVendorRating;
    private String vendorPerformanceNotes;
    
    // Related Data
    private List<ReturnItemDTO> items;

    // Getters and Setters
    public String getReturnNumber() {
        return returnNumber;
    }

    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }

    public String getGrnId() {
        return grnId;
    }

    public void setGrnId(String grnId) {
        this.grnId = grnId;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public String getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public void setPurchaseOrderId(String purchaseOrderId) {
        this.purchaseOrderId = purchaseOrderId;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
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

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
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

    public String getReturnDescription() {
        return returnDescription;
    }

    public void setReturnDescription(String returnDescription) {
        this.returnDescription = returnDescription;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(String initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public String getInitiatedByName() {
        return initiatedByName;
    }

    public void setInitiatedByName(String initiatedByName) {
        this.initiatedByName = initiatedByName;
    }

    public LocalDateTime getInitiatedDate() {
        return initiatedDate;
    }

    public void setInitiatedDate(LocalDateTime initiatedDate) {
        this.initiatedDate = initiatedDate;
    }

    public String getInitiatedDepartment() {
        return initiatedDepartment;
    }

    public void setInitiatedDepartment(String initiatedDepartment) {
        this.initiatedDepartment = initiatedDepartment;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }

    public String getResolutionStatus() {
        return resolutionStatus;
    }

    public void setResolutionStatus(String resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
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

    public String getApprovalComments() {
        return approvalComments;
    }

    public void setApprovalComments(String approvalComments) {
        this.approvalComments = approvalComments;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Boolean getVendorNotified() {
        return vendorNotified;
    }

    public void setVendorNotified(Boolean vendorNotified) {
        this.vendorNotified = vendorNotified;
    }

    public LocalDateTime getVendorNotificationDate() {
        return vendorNotificationDate;
    }

    public void setVendorNotificationDate(LocalDateTime vendorNotificationDate) {
        this.vendorNotificationDate = vendorNotificationDate;
    }

    public String getVendorResponse() {
        return vendorResponse;
    }

    public void setVendorResponse(String vendorResponse) {
        this.vendorResponse = vendorResponse;
    }

    public LocalDateTime getVendorResponseDate() {
        return vendorResponseDate;
    }

    public void setVendorResponseDate(LocalDateTime vendorResponseDate) {
        this.vendorResponseDate = vendorResponseDate;
    }

    public Boolean getVendorAcceptance() {
        return vendorAcceptance;
    }

    public void setVendorAcceptance(Boolean vendorAcceptance) {
        this.vendorAcceptance = vendorAcceptance;
    }

    public String getVendorComments() {
        return vendorComments;
    }

    public void setVendorComments(String vendorComments) {
        this.vendorComments = vendorComments;
    }

    public Boolean getIsQualityReturn() {
        return isQualityReturn;
    }

    public void setIsQualityReturn(Boolean isQualityReturn) {
        this.isQualityReturn = isQualityReturn;
    }

    public Boolean getRequiresScrapApproval() {
        return requiresScrapApproval;
    }

    public void setRequiresScrapApproval(Boolean requiresScrapApproval) {
        this.requiresScrapApproval = requiresScrapApproval;
    }

    public String getQualityIssueType() {
        return qualityIssueType;
    }

    public void setQualityIssueType(String qualityIssueType) {
        this.qualityIssueType = qualityIssueType;
    }

    public String getQualityAssessment() {
        return qualityAssessment;
    }

    public void setQualityAssessment(String qualityAssessment) {
        this.qualityAssessment = qualityAssessment;
    }

    public String getQualityAssessedBy() {
        return qualityAssessedBy;
    }

    public void setQualityAssessedBy(String qualityAssessedBy) {
        this.qualityAssessedBy = qualityAssessedBy;
    }

    public String getQualityAssessedByName() {
        return qualityAssessedByName;
    }

    public void setQualityAssessedByName(String qualityAssessedByName) {
        this.qualityAssessedByName = qualityAssessedByName;
    }

    public LocalDate getQualityAssessmentDate() {
        return qualityAssessmentDate;
    }

    public void setQualityAssessmentDate(LocalDate qualityAssessmentDate) {
        this.qualityAssessmentDate = qualityAssessmentDate;
    }

    public BigDecimal getQualityImpactRating() {
        return qualityImpactRating;
    }

    public void setQualityImpactRating(BigDecimal qualityImpactRating) {
        this.qualityImpactRating = qualityImpactRating;
    }

    public BigDecimal getTotalReturnValue() {
        return totalReturnValue;
    }

    public void setTotalReturnValue(BigDecimal totalReturnValue) {
        this.totalReturnValue = totalReturnValue;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BigDecimal getCreditAmount() {
        return creditAmount;
    }

    public void setCreditAmount(BigDecimal creditAmount) {
        this.creditAmount = creditAmount;
    }

    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    public BigDecimal getTransportationCost() {
        return transportationCost;
    }

    public void setTransportationCost(BigDecimal transportationCost) {
        this.transportationCost = transportationCost;
    }

    public BigDecimal getHandlingCost() {
        return handlingCost;
    }

    public void setHandlingCost(BigDecimal handlingCost) {
        this.handlingCost = handlingCost;
    }

    public BigDecimal getTotalCostImpact() {
        return totalCostImpact;
    }

    public void setTotalCostImpact(BigDecimal totalCostImpact) {
        this.totalCostImpact = totalCostImpact;
    }

    public String getReturnMethod() {
        return returnMethod;
    }

    public void setReturnMethod(String returnMethod) {
        this.returnMethod = returnMethod;
    }

    public String getTransporterName() {
        return transporterName;
    }

    public void setTransporterName(String transporterName) {
        this.transporterName = transporterName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getReturnAddress() {
        return returnAddress;
    }

    public void setReturnAddress(String returnAddress) {
        this.returnAddress = returnAddress;
    }

    public LocalDate getExpectedPickupDate() {
        return expectedPickupDate;
    }

    public void setExpectedPickupDate(LocalDate expectedPickupDate) {
        this.expectedPickupDate = expectedPickupDate;
    }

    public LocalDate getActualPickupDate() {
        return actualPickupDate;
    }

    public void setActualPickupDate(LocalDate actualPickupDate) {
        this.actualPickupDate = actualPickupDate;
    }

    public String getPickupBy() {
        return pickupBy;
    }

    public void setPickupBy(String pickupBy) {
        this.pickupBy = pickupBy;
    }

    public String getPickupByName() {
        return pickupByName;
    }

    public void setPickupByName(String pickupByName) {
        this.pickupByName = pickupByName;
    }

    public LocalDate getExpectedResolutionDate() {
        return expectedResolutionDate;
    }

    public void setExpectedResolutionDate(LocalDate expectedResolutionDate) {
        this.expectedResolutionDate = expectedResolutionDate;
    }

    public LocalDate getActualResolutionDate() {
        return actualResolutionDate;
    }

    public void setActualResolutionDate(LocalDate actualResolutionDate) {
        this.actualResolutionDate = actualResolutionDate;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public Boolean getReplacementRequired() {
        return replacementRequired;
    }

    public void setReplacementRequired(Boolean replacementRequired) {
        this.replacementRequired = replacementRequired;
    }

    public String getReplacementOrderNumber() {
        return replacementOrderNumber;
    }

    public void setReplacementOrderNumber(String replacementOrderNumber) {
        this.replacementOrderNumber = replacementOrderNumber;
    }

    public LocalDate getReplacementDeliveryDate() {
        return replacementDeliveryDate;
    }

    public void setReplacementDeliveryDate(LocalDate replacementDeliveryDate) {
        this.replacementDeliveryDate = replacementDeliveryDate;
    }

    public String getReplacementStatus() {
        return replacementStatus;
    }

    public void setReplacementStatus(String replacementStatus) {
        this.replacementStatus = replacementStatus;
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

    public String getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(String escalationLevel) {
        this.escalationLevel = escalationLevel;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Integer getProcessedItems() {
        return processedItems;
    }

    public void setProcessedItems(Integer processedItems) {
        this.processedItems = processedItems;
    }

    public Integer getResolvedItems() {
        return resolvedItems;
    }

    public void setResolvedItems(Integer resolvedItems) {
        this.resolvedItems = resolvedItems;
    }

    public BigDecimal getResolutionPercentage() {
        return resolutionPercentage;
    }

    public void setResolutionPercentage(BigDecimal resolutionPercentage) {
        this.resolutionPercentage = resolutionPercentage;
    }

    public String getDebitNoteNumber() {
        return debitNoteNumber;
    }

    public void setDebitNoteNumber(String debitNoteNumber) {
        this.debitNoteNumber = debitNoteNumber;
    }

    public LocalDate getDebitNoteDate() {
        return debitNoteDate;
    }

    public void setDebitNoteDate(LocalDate debitNoteDate) {
        this.debitNoteDate = debitNoteDate;
    }

    public String getCreditNoteNumber() {
        return creditNoteNumber;
    }

    public void setCreditNoteNumber(String creditNoteNumber) {
        this.creditNoteNumber = creditNoteNumber;
    }

    public LocalDate getCreditNoteDate() {
        return creditNoteDate;
    }

    public void setCreditNoteDate(LocalDate creditNoteDate) {
        this.creditNoteDate = creditNoteDate;
    }

    public String getRootCauseAnalysis() {
        return rootCauseAnalysis;
    }

    public void setRootCauseAnalysis(String rootCauseAnalysis) {
        this.rootCauseAnalysis = rootCauseAnalysis;
    }

    public String getCorrectiveActions() {
        return correctiveActions;
    }

    public void setCorrectiveActions(String correctiveActions) {
        this.correctiveActions = correctiveActions;
    }

    public String getPreventiveActions() {
        return preventiveActions;
    }

    public void setPreventiveActions(String preventiveActions) {
        this.preventiveActions = preventiveActions;
    }

    public String getLessonsLearned() {
        return lessonsLearned;
    }

    public void setLessonsLearned(String lessonsLearned) {
        this.lessonsLearned = lessonsLearned;
    }

    public String getReturnRemarks() {
        return returnRemarks;
    }

    public void setReturnRemarks(String returnRemarks) {
        this.returnRemarks = returnRemarks;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Integer getDaysToResolution() {
        return daysToResolution;
    }

    public void setDaysToResolution(Integer daysToResolution) {
        this.daysToResolution = daysToResolution;
    }

    public Integer getDaysOverdue() {
        return daysOverdue;
    }

    public void setDaysOverdue(Integer daysOverdue) {
        this.daysOverdue = daysOverdue;
    }

    public Boolean getIsComplexReturn() {
        return isComplexReturn;
    }

    public void setIsComplexReturn(Boolean isComplexReturn) {
        this.isComplexReturn = isComplexReturn;
    }

    public Boolean getRequiresManagementApproval() {
        return requiresManagementApproval;
    }

    public void setRequiresManagementApproval(Boolean requiresManagementApproval) {
        this.requiresManagementApproval = requiresManagementApproval;
    }

    public Boolean getIsPendingVendorResponse() {
        return isPendingVendorResponse;
    }

    public void setIsPendingVendorResponse(Boolean isPendingVendorResponse) {
        this.isPendingVendorResponse = isPendingVendorResponse;
    }

    public Boolean getIsHighPriority() {
        return isHighPriority;
    }

    public void setIsHighPriority(Boolean isHighPriority) {
        this.isHighPriority = isHighPriority;
    }

    public BigDecimal getVendorRatingImpact() {
        return vendorRatingImpact;
    }

    public void setVendorRatingImpact(BigDecimal vendorRatingImpact) {
        this.vendorRatingImpact = vendorRatingImpact;
    }

    public Boolean getAffectsVendorRating() {
        return affectsVendorRating;
    }

    public void setAffectsVendorRating(Boolean affectsVendorRating) {
        this.affectsVendorRating = affectsVendorRating;
    }

    public String getVendorPerformanceNotes() {
        return vendorPerformanceNotes;
    }

    public void setVendorPerformanceNotes(String vendorPerformanceNotes) {
        this.vendorPerformanceNotes = vendorPerformanceNotes;
    }

    public List<ReturnItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ReturnItemDTO> items) {
        this.items = items;
    }
}