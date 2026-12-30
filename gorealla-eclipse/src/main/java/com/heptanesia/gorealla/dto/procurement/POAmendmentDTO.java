package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class POAmendmentDTO extends BaseDTO {
    
    @NotBlank(message = "Original PO ID is required")
    private String originalPOId;
    private String originalPONumber;
    
    @NotNull(message = "Amendment number is required")
    @Min(value = 1, message = "Amendment number must be at least 1")
    private Integer amendmentNumber;
    
    @NotNull(message = "Amendment date is required")
    private LocalDate amendmentDate;
    
    @NotBlank(message = "Amendment type is required")
    @Size(max = 30, message = "Amendment type must not exceed 30 characters")
    private String amendmentType; // Quantity, Price, Delivery, Specification, Terms, Cancellation
    
    @NotBlank(message = "Amendment reason is required")
    private String amendmentReason;
    
    private String detailedDescription;
    
    // Requestor Information
    @NotBlank(message = "Requested by is required")
    private String requestedBy;
    private String requestedByName;
    private LocalDate requestedDate;
    private String requestedDepartment;
    
    // Amendment Status
    @Size(max = 20, message = "Amendment status must not exceed 20 characters")
    private String amendmentStatus; // Draft, Submitted, UnderReview, Approved, Rejected, Cancelled
    
    @Size(max = 20, message = "Approval status must not exceed 20 characters")
    private String approvalStatus; // Pending, Approved, Rejected
    
    // Approval Workflow
    private String approvalWorkflowId;
    private String approvalWorkflowName;
    private Integer currentApprovalStep;
    
    private String approvedBy;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String approvalComments;
    private String rejectionReason;
    
    // Financial Impact
    @DecimalMin(value = "0.0", message = "Original PO value cannot be negative")
    private BigDecimal originalPOValue;
    
    @DecimalMin(value = "0.0", message = "Revised PO value cannot be negative")
    private BigDecimal revisedPOValue;
    
    private BigDecimal valueChange; // Can be positive or negative
    
    @DecimalMin(value = "0.0", message = "Amendment cost cannot be negative")
    private BigDecimal amendmentCost; // Processing cost
    
    // Delivery Impact
    private LocalDate originalDeliveryDate;
    private LocalDate revisedDeliveryDate;
    private Integer deliveryDateChange; // Days change (positive for extension)
    
    // Vendor Communication
    private Boolean vendorNotified;
    private LocalDateTime vendorNotificationDate;
    private String vendorNotificationMethod; // Email, Phone, Portal, Letter
    
    private Boolean vendorAcceptance;
    private LocalDateTime vendorAcceptanceDate;
    private String vendorResponse;
    private String vendorComments;
    
    private Boolean vendorNegotiationRequired;
    private String negotiationNotes;
    
    // Impact Assessment
    private String businessJustification;
    private String riskAssessment;
    private String impactOnProject;
    private String mitigationActions;
    
    // Quality Impact
    private Boolean affectsQuality;
    private String qualityImpactDetails;
    private Boolean requiresNewTesting;
    private Boolean requiresNewSamples;
    
    // Legal and Compliance
    private Boolean requiresLegalReview;
    private String legalReviewedBy;
    private String legalReviewedByName;
    private LocalDateTime legalReviewDate;
    private String legalComments;
    
    private Boolean affectsCompliance;
    private String complianceImpact;
    
    // Documentation
    private String amendmentDocumentNumber;
    private String contractualClause; // Which clause is being amended
    private String originalTerms;
    private String revisedTerms;
    
    // Effective Date
    private LocalDate effectiveDate;
    private String effectiveConditions;
    
    // Additional Information
    private String urgencyLevel; // High, Medium, Low
    private String businessPriority; // Critical, Important, Normal
    private String amendmentRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    @DecimalMin(value = "0.0", message = "Value change percentage cannot be negative")
    private BigDecimal valueChangePercentage;
    
    private Boolean isValueIncrease;
    private Boolean isScheduleExtension;
    private Boolean requiresApproval;
    private Boolean isPendingVendorResponse;
    private Boolean isHighRisk;
    private Boolean affectsCriticalPath;
    
    private Integer daysForApproval;
    private Integer approvalStep;

    // Getters and Setters
    public String getOriginalPOId() {
        return originalPOId;
    }

    public void setOriginalPOId(String originalPOId) {
        this.originalPOId = originalPOId;
    }

    public String getOriginalPONumber() {
        return originalPONumber;
    }

    public void setOriginalPONumber(String originalPONumber) {
        this.originalPONumber = originalPONumber;
    }

    public Integer getAmendmentNumber() {
        return amendmentNumber;
    }

    public void setAmendmentNumber(Integer amendmentNumber) {
        this.amendmentNumber = amendmentNumber;
    }

    public LocalDate getAmendmentDate() {
        return amendmentDate;
    }

    public void setAmendmentDate(LocalDate amendmentDate) {
        this.amendmentDate = amendmentDate;
    }

    public String getAmendmentType() {
        return amendmentType;
    }

    public void setAmendmentType(String amendmentType) {
        this.amendmentType = amendmentType;
    }

    public String getAmendmentReason() {
        return amendmentReason;
    }

    public void setAmendmentReason(String amendmentReason) {
        this.amendmentReason = amendmentReason;
    }

    public String getDetailedDescription() {
        return detailedDescription;
    }

    public void setDetailedDescription(String detailedDescription) {
        this.detailedDescription = detailedDescription;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getRequestedByName() {
        return requestedByName;
    }

    public void setRequestedByName(String requestedByName) {
        this.requestedByName = requestedByName;
    }

    public LocalDate getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(LocalDate requestedDate) {
        this.requestedDate = requestedDate;
    }

    public String getRequestedDepartment() {
        return requestedDepartment;
    }

    public void setRequestedDepartment(String requestedDepartment) {
        this.requestedDepartment = requestedDepartment;
    }

    public String getAmendmentStatus() {
        return amendmentStatus;
    }

    public void setAmendmentStatus(String amendmentStatus) {
        this.amendmentStatus = amendmentStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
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

    public BigDecimal getOriginalPOValue() {
        return originalPOValue;
    }

    public void setOriginalPOValue(BigDecimal originalPOValue) {
        this.originalPOValue = originalPOValue;
    }

    public BigDecimal getRevisedPOValue() {
        return revisedPOValue;
    }

    public void setRevisedPOValue(BigDecimal revisedPOValue) {
        this.revisedPOValue = revisedPOValue;
    }

    public BigDecimal getValueChange() {
        return valueChange;
    }

    public void setValueChange(BigDecimal valueChange) {
        this.valueChange = valueChange;
    }

    public BigDecimal getAmendmentCost() {
        return amendmentCost;
    }

    public void setAmendmentCost(BigDecimal amendmentCost) {
        this.amendmentCost = amendmentCost;
    }

    public LocalDate getOriginalDeliveryDate() {
        return originalDeliveryDate;
    }

    public void setOriginalDeliveryDate(LocalDate originalDeliveryDate) {
        this.originalDeliveryDate = originalDeliveryDate;
    }

    public LocalDate getRevisedDeliveryDate() {
        return revisedDeliveryDate;
    }

    public void setRevisedDeliveryDate(LocalDate revisedDeliveryDate) {
        this.revisedDeliveryDate = revisedDeliveryDate;
    }

    public Integer getDeliveryDateChange() {
        return deliveryDateChange;
    }

    public void setDeliveryDateChange(Integer deliveryDateChange) {
        this.deliveryDateChange = deliveryDateChange;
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

    public String getVendorNotificationMethod() {
        return vendorNotificationMethod;
    }

    public void setVendorNotificationMethod(String vendorNotificationMethod) {
        this.vendorNotificationMethod = vendorNotificationMethod;
    }

    public Boolean getVendorAcceptance() {
        return vendorAcceptance;
    }

    public void setVendorAcceptance(Boolean vendorAcceptance) {
        this.vendorAcceptance = vendorAcceptance;
    }

    public LocalDateTime getVendorAcceptanceDate() {
        return vendorAcceptanceDate;
    }

    public void setVendorAcceptanceDate(LocalDateTime vendorAcceptanceDate) {
        this.vendorAcceptanceDate = vendorAcceptanceDate;
    }

    public String getVendorResponse() {
        return vendorResponse;
    }

    public void setVendorResponse(String vendorResponse) {
        this.vendorResponse = vendorResponse;
    }

    public String getVendorComments() {
        return vendorComments;
    }

    public void setVendorComments(String vendorComments) {
        this.vendorComments = vendorComments;
    }

    public Boolean getVendorNegotiationRequired() {
        return vendorNegotiationRequired;
    }

    public void setVendorNegotiationRequired(Boolean vendorNegotiationRequired) {
        this.vendorNegotiationRequired = vendorNegotiationRequired;
    }

    public String getNegotiationNotes() {
        return negotiationNotes;
    }

    public void setNegotiationNotes(String negotiationNotes) {
        this.negotiationNotes = negotiationNotes;
    }

    public String getBusinessJustification() {
        return businessJustification;
    }

    public void setBusinessJustification(String businessJustification) {
        this.businessJustification = businessJustification;
    }

    public String getRiskAssessment() {
        return riskAssessment;
    }

    public void setRiskAssessment(String riskAssessment) {
        this.riskAssessment = riskAssessment;
    }

    public String getImpactOnProject() {
        return impactOnProject;
    }

    public void setImpactOnProject(String impactOnProject) {
        this.impactOnProject = impactOnProject;
    }

    public String getMitigationActions() {
        return mitigationActions;
    }

    public void setMitigationActions(String mitigationActions) {
        this.mitigationActions = mitigationActions;
    }

    public Boolean getAffectsQuality() {
        return affectsQuality;
    }

    public void setAffectsQuality(Boolean affectsQuality) {
        this.affectsQuality = affectsQuality;
    }

    public String getQualityImpactDetails() {
        return qualityImpactDetails;
    }

    public void setQualityImpactDetails(String qualityImpactDetails) {
        this.qualityImpactDetails = qualityImpactDetails;
    }

    public Boolean getRequiresNewTesting() {
        return requiresNewTesting;
    }

    public void setRequiresNewTesting(Boolean requiresNewTesting) {
        this.requiresNewTesting = requiresNewTesting;
    }

    public Boolean getRequiresNewSamples() {
        return requiresNewSamples;
    }

    public void setRequiresNewSamples(Boolean requiresNewSamples) {
        this.requiresNewSamples = requiresNewSamples;
    }

    public Boolean getRequiresLegalReview() {
        return requiresLegalReview;
    }

    public void setRequiresLegalReview(Boolean requiresLegalReview) {
        this.requiresLegalReview = requiresLegalReview;
    }

    public String getLegalReviewedBy() {
        return legalReviewedBy;
    }

    public void setLegalReviewedBy(String legalReviewedBy) {
        this.legalReviewedBy = legalReviewedBy;
    }

    public String getLegalReviewedByName() {
        return legalReviewedByName;
    }

    public void setLegalReviewedByName(String legalReviewedByName) {
        this.legalReviewedByName = legalReviewedByName;
    }

    public LocalDateTime getLegalReviewDate() {
        return legalReviewDate;
    }

    public void setLegalReviewDate(LocalDateTime legalReviewDate) {
        this.legalReviewDate = legalReviewDate;
    }

    public String getLegalComments() {
        return legalComments;
    }

    public void setLegalComments(String legalComments) {
        this.legalComments = legalComments;
    }

    public Boolean getAffectsCompliance() {
        return affectsCompliance;
    }

    public void setAffectsCompliance(Boolean affectsCompliance) {
        this.affectsCompliance = affectsCompliance;
    }

    public String getComplianceImpact() {
        return complianceImpact;
    }

    public void setComplianceImpact(String complianceImpact) {
        this.complianceImpact = complianceImpact;
    }

    public String getAmendmentDocumentNumber() {
        return amendmentDocumentNumber;
    }

    public void setAmendmentDocumentNumber(String amendmentDocumentNumber) {
        this.amendmentDocumentNumber = amendmentDocumentNumber;
    }

    public String getContractualClause() {
        return contractualClause;
    }

    public void setContractualClause(String contractualClause) {
        this.contractualClause = contractualClause;
    }

    public String getOriginalTerms() {
        return originalTerms;
    }

    public void setOriginalTerms(String originalTerms) {
        this.originalTerms = originalTerms;
    }

    public String getRevisedTerms() {
        return revisedTerms;
    }

    public void setRevisedTerms(String revisedTerms) {
        this.revisedTerms = revisedTerms;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getEffectiveConditions() {
        return effectiveConditions;
    }

    public void setEffectiveConditions(String effectiveConditions) {
        this.effectiveConditions = effectiveConditions;
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    public String getBusinessPriority() {
        return businessPriority;
    }

    public void setBusinessPriority(String businessPriority) {
        this.businessPriority = businessPriority;
    }

    public String getAmendmentRemarks() {
        return amendmentRemarks;
    }

    public void setAmendmentRemarks(String amendmentRemarks) {
        this.amendmentRemarks = amendmentRemarks;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public BigDecimal getValueChangePercentage() {
        return valueChangePercentage;
    }

    public void setValueChangePercentage(BigDecimal valueChangePercentage) {
        this.valueChangePercentage = valueChangePercentage;
    }

    public Boolean getIsValueIncrease() {
        return isValueIncrease;
    }

    public void setIsValueIncrease(Boolean isValueIncrease) {
        this.isValueIncrease = isValueIncrease;
    }

    public Boolean getIsScheduleExtension() {
        return isScheduleExtension;
    }

    public void setIsScheduleExtension(Boolean isScheduleExtension) {
        this.isScheduleExtension = isScheduleExtension;
    }

    public Boolean getRequiresApproval() {
        return requiresApproval;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }

    public Boolean getIsPendingVendorResponse() {
        return isPendingVendorResponse;
    }

    public void setIsPendingVendorResponse(Boolean isPendingVendorResponse) {
        this.isPendingVendorResponse = isPendingVendorResponse;
    }

    public Boolean getIsHighRisk() {
        return isHighRisk;
    }

    public void setIsHighRisk(Boolean isHighRisk) {
        this.isHighRisk = isHighRisk;
    }

    public Boolean getAffectsCriticalPath() {
        return affectsCriticalPath;
    }

    public void setAffectsCriticalPath(Boolean affectsCriticalPath) {
        this.affectsCriticalPath = affectsCriticalPath;
    }

    public Integer getDaysForApproval() {
        return daysForApproval;
    }

    public void setDaysForApproval(Integer daysForApproval) {
        this.daysForApproval = daysForApproval;
    }

    public Integer getApprovalStep() {
        return approvalStep;
    }

    public void setApprovalStep(Integer approvalStep) {
        this.approvalStep = approvalStep;
    }
}