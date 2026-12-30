package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuotationDTO extends BaseDTO {
    
    @NotBlank(message = "Quotation number is required")
    @Size(max = 50, message = "Quotation number must not exceed 50 characters")
    private String quotationNumber;
    
    @NotBlank(message = "RFQ ID is required")
    private String rfqId;
    private String rfqNumber;
    
    @NotBlank(message = "Vendor ID is required")
    private String vendorId;
    private String vendorName;
    private String vendorCode;
    
    // Quotation Details
    @NotNull(message = "Quotation date is required")
    private LocalDate quotationDate;
    
    @NotNull(message = "Quotation valid until date is required")
    @Future(message = "Quotation valid until must be in the future")
    private LocalDate quotationValidUntil;
    
    @Size(max = 20, message = "Quotation status must not exceed 20 characters")
    private String quotationStatus; // Active, Expired, Withdrawn, Superseded
    
    @Min(value = 1, message = "Revision number must be at least 1")
    private Integer revisionNumber;
    
    private String parentQuotationId; // Reference to original if this is a revision
    
    // Commercial Terms
    private String paymentTerms;
    private String deliveryTerms;
    private String warrantyPeriod;
    private String packagingDetails;
    private String transportationDetails;
    
    @DecimalMin(value = "0.0", message = "Freight charges cannot be negative")
    private BigDecimal freightCharges;
    
    @DecimalMin(value = "0.0", message = "Packaging charges cannot be negative")
    private BigDecimal packagingCharges;
    
    // Delivery Information
    private LocalDate proposedDeliveryDate;
    private String deliverySchedule; // Detailed delivery timeline
    private Boolean partialDeliveryAllowed;
    
    @Min(value = 0, message = "Delivery lead time cannot be negative")
    private Integer deliveryLeadTimeDays;
    
    // Financial Summary
    @DecimalMin(value = "0.0", message = "Subtotal cannot be negative")
    private BigDecimal subTotal;
    
    @DecimalMin(value = "0.0", message = "Total tax amount cannot be negative")
    private BigDecimal totalTaxAmount;
    
    @DecimalMin(value = "0.0", message = "Total discount amount cannot be negative")
    private BigDecimal totalDiscountAmount;
    
    @DecimalMin(value = "0.0", message = "Other charges cannot be negative")
    private BigDecimal otherCharges;
    
    @DecimalMin(value = "0.0", message = "Grand total cannot be negative")
    private BigDecimal grandTotal;
    
    private String currency;
    
    // Sample and Testing
    private Boolean sampleRequired;
    private String sampleApprovalStatus; // NotRequired, Pending, Approved, Rejected
    private LocalDate sampleSubmissionDate;
    private LocalDate sampleApprovalDate;
    
    private Boolean testingRequired;
    private String testCertificateStatus; // NotRequired, Pending, Submitted, Approved, Rejected
    private LocalDate testCertificateDate;
    
    // Evaluation and Status
    @Size(max = 20, message = "Evaluation status must not exceed 20 characters")
    private String evaluationStatus; // Pending, InProgress, Completed, OnHold, Rejected
    
    @DecimalMin(value = "0.0", message = "Overall score cannot be negative")
    @DecimalMax(value = "100.0", message = "Overall score cannot exceed 100")
    private BigDecimal overallScore;
    
    @DecimalMin(value = "0.0", message = "Technical score cannot be negative")
    @DecimalMax(value = "100.0", message = "Technical score cannot exceed 100")
    private BigDecimal technicalScore;
    
    @DecimalMin(value = "0.0", message = "Commercial score cannot be negative")
    @DecimalMax(value = "100.0", message = "Commercial score cannot exceed 100")
    private BigDecimal commercialScore;
    
    @DecimalMin(value = "0.0", message = "Delivery score cannot be negative")
    @DecimalMax(value = "100.0", message = "Delivery score cannot exceed 100")
    private BigDecimal deliveryScore;
    
    private String evaluationNotes;
    private String evaluatedBy;
    private String evaluatedByName;
    private LocalDateTime evaluatedDate;
    
    // Selection and Award
    private Boolean isSelected;
    private Boolean isRejected;
    private String selectionReason;
    private String rejectionReason;
    
    private String selectedBy;
    private String selectedByName;
    private LocalDateTime selectedDate;
    
    private Boolean isExpired;
    private Boolean isWithdrawn;
    
    // Technical Compliance
    private String technicalComplianceStatus; // Compliant, NonCompliant, PartiallyCompliant
    private String technicalDeviations;
    private String complianceNotes;
    
    // Additional Information
    private String quotationRemarks;
    private String vendorRemarks;
    private String internalNotes;
    private String attachments; // JSON array
    private String termsAndConditions;
    
    // Computed Fields
    @Min(value = 0, message = "Total items cannot be negative")
    private Integer totalItems;
    
    private Boolean isCompetitive; // Within competitive price range
    private Integer priceRank; // 1 = lowest price
    private Integer overallRank; // 1 = highest score
    private Boolean requiresNegotiation;
    private Boolean hasDeviations;
    private Integer validityDaysRemaining;
    
    // Related Data
    private List<QuotationItemDTO> items;
    private Integer poCount; // Number of POs created from this quotation

    // Getters and Setters
    public String getQuotationNumber() {
        return quotationNumber;
    }

    public void setQuotationNumber(String quotationNumber) {
        this.quotationNumber = quotationNumber;
    }

    public String getRfqId() {
        return rfqId;
    }

    public void setRfqId(String rfqId) {
        this.rfqId = rfqId;
    }

    public String getRfqNumber() {
        return rfqNumber;
    }

    public void setRfqNumber(String rfqNumber) {
        this.rfqNumber = rfqNumber;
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

    public LocalDate getQuotationDate() {
        return quotationDate;
    }

    public void setQuotationDate(LocalDate quotationDate) {
        this.quotationDate = quotationDate;
    }

    public LocalDate getQuotationValidUntil() {
        return quotationValidUntil;
    }

    public void setQuotationValidUntil(LocalDate quotationValidUntil) {
        this.quotationValidUntil = quotationValidUntil;
    }

    public String getQuotationStatus() {
        return quotationStatus;
    }

    public void setQuotationStatus(String quotationStatus) {
        this.quotationStatus = quotationStatus;
    }

    public Integer getRevisionNumber() {
        return revisionNumber;
    }

    public void setRevisionNumber(Integer revisionNumber) {
        this.revisionNumber = revisionNumber;
    }

    public String getParentQuotationId() {
        return parentQuotationId;
    }

    public void setParentQuotationId(String parentQuotationId) {
        this.parentQuotationId = parentQuotationId;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getPackagingDetails() {
        return packagingDetails;
    }

    public void setPackagingDetails(String packagingDetails) {
        this.packagingDetails = packagingDetails;
    }

    public String getTransportationDetails() {
        return transportationDetails;
    }

    public void setTransportationDetails(String transportationDetails) {
        this.transportationDetails = transportationDetails;
    }

    public BigDecimal getFreightCharges() {
        return freightCharges;
    }

    public void setFreightCharges(BigDecimal freightCharges) {
        this.freightCharges = freightCharges;
    }

    public BigDecimal getPackagingCharges() {
        return packagingCharges;
    }

    public void setPackagingCharges(BigDecimal packagingCharges) {
        this.packagingCharges = packagingCharges;
    }

    public LocalDate getProposedDeliveryDate() {
        return proposedDeliveryDate;
    }

    public void setProposedDeliveryDate(LocalDate proposedDeliveryDate) {
        this.proposedDeliveryDate = proposedDeliveryDate;
    }

    public String getDeliverySchedule() {
        return deliverySchedule;
    }

    public void setDeliverySchedule(String deliverySchedule) {
        this.deliverySchedule = deliverySchedule;
    }

    public Boolean getPartialDeliveryAllowed() {
        return partialDeliveryAllowed;
    }

    public void setPartialDeliveryAllowed(Boolean partialDeliveryAllowed) {
        this.partialDeliveryAllowed = partialDeliveryAllowed;
    }

    public Integer getDeliveryLeadTimeDays() {
        return deliveryLeadTimeDays;
    }

    public void setDeliveryLeadTimeDays(Integer deliveryLeadTimeDays) {
        this.deliveryLeadTimeDays = deliveryLeadTimeDays;
    }

    public BigDecimal getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(BigDecimal subTotal) {
        this.subTotal = subTotal;
    }

    public BigDecimal getTotalTaxAmount() {
        return totalTaxAmount;
    }

    public void setTotalTaxAmount(BigDecimal totalTaxAmount) {
        this.totalTaxAmount = totalTaxAmount;
    }

    public BigDecimal getTotalDiscountAmount() {
        return totalDiscountAmount;
    }

    public void setTotalDiscountAmount(BigDecimal totalDiscountAmount) {
        this.totalDiscountAmount = totalDiscountAmount;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Boolean getSampleRequired() {
        return sampleRequired;
    }

    public void setSampleRequired(Boolean sampleRequired) {
        this.sampleRequired = sampleRequired;
    }

    public String getSampleApprovalStatus() {
        return sampleApprovalStatus;
    }

    public void setSampleApprovalStatus(String sampleApprovalStatus) {
        this.sampleApprovalStatus = sampleApprovalStatus;
    }

    public LocalDate getSampleSubmissionDate() {
        return sampleSubmissionDate;
    }

    public void setSampleSubmissionDate(LocalDate sampleSubmissionDate) {
        this.sampleSubmissionDate = sampleSubmissionDate;
    }

    public LocalDate getSampleApprovalDate() {
        return sampleApprovalDate;
    }

    public void setSampleApprovalDate(LocalDate sampleApprovalDate) {
        this.sampleApprovalDate = sampleApprovalDate;
    }

    public Boolean getTestingRequired() {
        return testingRequired;
    }

    public void setTestingRequired(Boolean testingRequired) {
        this.testingRequired = testingRequired;
    }

    public String getTestCertificateStatus() {
        return testCertificateStatus;
    }

    public void setTestCertificateStatus(String testCertificateStatus) {
        this.testCertificateStatus = testCertificateStatus;
    }

    public LocalDate getTestCertificateDate() {
        return testCertificateDate;
    }

    public void setTestCertificateDate(LocalDate testCertificateDate) {
        this.testCertificateDate = testCertificateDate;
    }

    public String getEvaluationStatus() {
        return evaluationStatus;
    }

    public void setEvaluationStatus(String evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
    }

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(BigDecimal overallScore) {
        this.overallScore = overallScore;
    }

    public BigDecimal getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(BigDecimal technicalScore) {
        this.technicalScore = technicalScore;
    }

    public BigDecimal getCommercialScore() {
        return commercialScore;
    }

    public void setCommercialScore(BigDecimal commercialScore) {
        this.commercialScore = commercialScore;
    }

    public BigDecimal getDeliveryScore() {
        return deliveryScore;
    }

    public void setDeliveryScore(BigDecimal deliveryScore) {
        this.deliveryScore = deliveryScore;
    }

    public String getEvaluationNotes() {
        return evaluationNotes;
    }

    public void setEvaluationNotes(String evaluationNotes) {
        this.evaluationNotes = evaluationNotes;
    }

    public String getEvaluatedBy() {
        return evaluatedBy;
    }

    public void setEvaluatedBy(String evaluatedBy) {
        this.evaluatedBy = evaluatedBy;
    }

    public String getEvaluatedByName() {
        return evaluatedByName;
    }

    public void setEvaluatedByName(String evaluatedByName) {
        this.evaluatedByName = evaluatedByName;
    }

    public LocalDateTime getEvaluatedDate() {
        return evaluatedDate;
    }

    public void setEvaluatedDate(LocalDateTime evaluatedDate) {
        this.evaluatedDate = evaluatedDate;
    }

    public Boolean getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Boolean isSelected) {
        this.isSelected = isSelected;
    }

    public Boolean getIsRejected() {
        return isRejected;
    }

    public void setIsRejected(Boolean isRejected) {
        this.isRejected = isRejected;
    }

    public String getSelectionReason() {
        return selectionReason;
    }

    public void setSelectionReason(String selectionReason) {
        this.selectionReason = selectionReason;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getSelectedBy() {
        return selectedBy;
    }

    public void setSelectedBy(String selectedBy) {
        this.selectedBy = selectedBy;
    }

    public String getSelectedByName() {
        return selectedByName;
    }

    public void setSelectedByName(String selectedByName) {
        this.selectedByName = selectedByName;
    }

    public LocalDateTime getSelectedDate() {
        return selectedDate;
    }

    public void setSelectedDate(LocalDateTime selectedDate) {
        this.selectedDate = selectedDate;
    }

    public Boolean getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(Boolean isExpired) {
        this.isExpired = isExpired;
    }

    public Boolean getIsWithdrawn() {
        return isWithdrawn;
    }

    public void setIsWithdrawn(Boolean isWithdrawn) {
        this.isWithdrawn = isWithdrawn;
    }

    public String getTechnicalComplianceStatus() {
        return technicalComplianceStatus;
    }

    public void setTechnicalComplianceStatus(String technicalComplianceStatus) {
        this.technicalComplianceStatus = technicalComplianceStatus;
    }

    public String getTechnicalDeviations() {
        return technicalDeviations;
    }

    public void setTechnicalDeviations(String technicalDeviations) {
        this.technicalDeviations = technicalDeviations;
    }

    public String getComplianceNotes() {
        return complianceNotes;
    }

    public void setComplianceNotes(String complianceNotes) {
        this.complianceNotes = complianceNotes;
    }

    public String getQuotationRemarks() {
        return quotationRemarks;
    }

    public void setQuotationRemarks(String quotationRemarks) {
        this.quotationRemarks = quotationRemarks;
    }

    public String getVendorRemarks() {
        return vendorRemarks;
    }

    public void setVendorRemarks(String vendorRemarks) {
        this.vendorRemarks = vendorRemarks;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Boolean getIsCompetitive() {
        return isCompetitive;
    }

    public void setIsCompetitive(Boolean isCompetitive) {
        this.isCompetitive = isCompetitive;
    }

    public Integer getPriceRank() {
        return priceRank;
    }

    public void setPriceRank(Integer priceRank) {
        this.priceRank = priceRank;
    }

    public Integer getOverallRank() {
        return overallRank;
    }

    public void setOverallRank(Integer overallRank) {
        this.overallRank = overallRank;
    }

    public Boolean getRequiresNegotiation() {
        return requiresNegotiation;
    }

    public void setRequiresNegotiation(Boolean requiresNegotiation) {
        this.requiresNegotiation = requiresNegotiation;
    }

    public Boolean getHasDeviations() {
        return hasDeviations;
    }

    public void setHasDeviations(Boolean hasDeviations) {
        this.hasDeviations = hasDeviations;
    }

    public Integer getValidityDaysRemaining() {
        return validityDaysRemaining;
    }

    public void setValidityDaysRemaining(Integer validityDaysRemaining) {
        this.validityDaysRemaining = validityDaysRemaining;
    }

    public List<QuotationItemDTO> getItems() {
        return items;
    }

    public void setItems(List<QuotationItemDTO> items) {
        this.items = items;
    }

    public Integer getPoCount() {
        return poCount;
    }

    public void setPoCount(Integer poCount) {
        this.poCount = poCount;
    }
}