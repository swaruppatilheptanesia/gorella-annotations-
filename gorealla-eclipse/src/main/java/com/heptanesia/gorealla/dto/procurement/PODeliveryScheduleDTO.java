package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PODeliveryScheduleDTO extends BaseDTO {
    
    @NotBlank(message = "PO ID is required")
    private String purchaseOrderId;
    private String poNumber;
    
    private String poItemId; // Optional - can be for entire PO or specific item
    private String itemCode;
    private String itemDescription;
    
    @NotNull(message = "Schedule number is required")
    @Min(value = 1, message = "Schedule number must be at least 1")
    private Integer scheduleNumber;
    
    // Delivery Details
    @NotNull(message = "Scheduled delivery date is required")
    private LocalDate scheduledDeliveryDate;
    
    private LocalDate confirmedDeliveryDate; // Vendor confirmed date
    private LocalDate actualDeliveryDate;
    
    @NotNull(message = "Delivery quantity is required")
    @DecimalMin(value = "0.001", message = "Delivery quantity must be greater than 0")
    private BigDecimal deliveryQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @DecimalMin(value = "0.0", message = "Delivered quantity cannot be negative")
    private BigDecimal deliveredQuantity;
    
    @DecimalMin(value = "0.0", message = "Pending quantity cannot be negative")
    private BigDecimal pendingQuantity;
    
    // Financial Information
    @DecimalMin(value = "0.0", message = "Schedule value cannot be negative")
    private BigDecimal scheduleValue; // Delivery Quantity * Unit Price
    
    @DecimalMin(value = "0.0", message = "Delivered value cannot be negative")
    private BigDecimal deliveredValue;
    
    // Status and Progress
    @Size(max = 20, message = "Delivery status must not exceed 20 characters")
    private String deliveryStatus; // Scheduled, Confirmed, InTransit, Delivered, Delayed, Cancelled
    
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    // Location and Logistics
    private String deliveryLocationId;
    private String deliveryLocationName;
    private String deliveryAddress;
    private String contactPersonName;
    private String contactPhone;
    private String specialDeliveryInstructions;
    
    // Transportation Details
    private String transportationMode; // Road, Rail, Air, Sea, Pipeline, Manual
    private String transporterName;
    private String vehicleNumber;
    private String driverName;
    private String driverPhone;
    private String trackingNumber;
    
    // Vendor Information
    private String vendorDeliveryReference;
    private String vendorChallanNumber;
    private LocalDate vendorChallanDate;
    
    // Time Tracking
    private Boolean isOverdue;
    private Integer daysToDelivery;
    private Integer daysOverdue;
    private String delayReason;
    
    // Quality and Inspection
    private Boolean inspectionRequired;
    private String inspectionBy;
    private String inspectionByName;
    private LocalDateTime inspectionDate;
    private String inspectionResult; // Pass, Fail, Conditional, Pending
    private String inspectionNotes;
    
    // Documentation
    private String deliveryReceiptNumber;
    private String gatePassNumber;
    private String weighBridgeTicket;
    private String qualityCertificate;
    
    // Conditions and Requirements
    private String deliveryTerms; // FOB, CIF, DDP, etc.
    private String paymentTerms;
    private Boolean advancePaymentRequired;
    
    @DecimalMin(value = "0.0", message = "Advance payment amount cannot be negative")
    private BigDecimal advancePaymentAmount;
    
    private Boolean insuranceRequired;
    private String insuranceDetails;
    
    // Special Requirements
    private Boolean requiresSpecialHandling;
    private String specialHandlingInstructions;
    private Boolean isHazardousMaterial;
    private String hazardousHandlingNotes;
    private Boolean requiresRefrigeration;
    private String temperatureRequirements;
    
    // Milestone Dependencies
    private String dependentMilestone;
    private Boolean isDependentOnPreviousDelivery;
    private String dependencyNotes;
    
    // Risk Management
    private String riskLevel; // Low, Medium, High, Critical
    private String riskFactors; // JSON array
    private String mitigationPlan;
    private String contingencyPlan;
    
    // Communication and Updates
    private LocalDateTime lastUpdateDate;
    private String lastUpdatedBy;
    private String lastUpdatedByName;
    private String updateReason;
    
    private Boolean vendorNotificationSent;
    private LocalDateTime vendorNotificationDate;
    private String vendorAcknowledgment;
    
    // Performance Metrics
    private Boolean deliveredOnTime;
    private Boolean deliveredInFull;
    private Boolean deliveredAsPerQuality;
    
    @DecimalMin(value = "0.0", message = "Delivery performance score cannot be negative")
    @DecimalMax(value = "100.0", message = "Delivery performance score cannot exceed 100")
    private BigDecimal deliveryPerformanceScore;
    
    // Additional Information
    private String scheduleRemarks;
    private String deliveryNotes;
    private String issuesEncountered;
    private String resolutionActions;
    private String attachments; // JSON array
    
    // Computed Fields
    private Boolean isEarlyDelivery;
    private Boolean isLateDelivery;
    private Boolean isPartialDelivery;
    private Boolean requiresFollowUp;
    private Boolean affectsProjectSchedule;

    // Getters and Setters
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

    public String getPoItemId() {
        return poItemId;
    }

    public void setPoItemId(String poItemId) {
        this.poItemId = poItemId;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public Integer getScheduleNumber() {
        return scheduleNumber;
    }

    public void setScheduleNumber(Integer scheduleNumber) {
        this.scheduleNumber = scheduleNumber;
    }

    public LocalDate getScheduledDeliveryDate() {
        return scheduledDeliveryDate;
    }

    public void setScheduledDeliveryDate(LocalDate scheduledDeliveryDate) {
        this.scheduledDeliveryDate = scheduledDeliveryDate;
    }

    public LocalDate getConfirmedDeliveryDate() {
        return confirmedDeliveryDate;
    }

    public void setConfirmedDeliveryDate(LocalDate confirmedDeliveryDate) {
        this.confirmedDeliveryDate = confirmedDeliveryDate;
    }

    public LocalDate getActualDeliveryDate() {
        return actualDeliveryDate;
    }

    public void setActualDeliveryDate(LocalDate actualDeliveryDate) {
        this.actualDeliveryDate = actualDeliveryDate;
    }

    public BigDecimal getDeliveryQuantity() {
        return deliveryQuantity;
    }

    public void setDeliveryQuantity(BigDecimal deliveryQuantity) {
        this.deliveryQuantity = deliveryQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getDeliveredQuantity() {
        return deliveredQuantity;
    }

    public void setDeliveredQuantity(BigDecimal deliveredQuantity) {
        this.deliveredQuantity = deliveredQuantity;
    }

    public BigDecimal getPendingQuantity() {
        return pendingQuantity;
    }

    public void setPendingQuantity(BigDecimal pendingQuantity) {
        this.pendingQuantity = pendingQuantity;
    }

    public BigDecimal getScheduleValue() {
        return scheduleValue;
    }

    public void setScheduleValue(BigDecimal scheduleValue) {
        this.scheduleValue = scheduleValue;
    }

    public BigDecimal getDeliveredValue() {
        return deliveredValue;
    }

    public void setDeliveredValue(BigDecimal deliveredValue) {
        this.deliveredValue = deliveredValue;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public String getDeliveryLocationId() {
        return deliveryLocationId;
    }

    public void setDeliveryLocationId(String deliveryLocationId) {
        this.deliveryLocationId = deliveryLocationId;
    }

    public String getDeliveryLocationName() {
        return deliveryLocationName;
    }

    public void setDeliveryLocationName(String deliveryLocationName) {
        this.deliveryLocationName = deliveryLocationName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getSpecialDeliveryInstructions() {
        return specialDeliveryInstructions;
    }

    public void setSpecialDeliveryInstructions(String specialDeliveryInstructions) {
        this.specialDeliveryInstructions = specialDeliveryInstructions;
    }

    public String getTransportationMode() {
        return transportationMode;
    }

    public void setTransportationMode(String transportationMode) {
        this.transportationMode = transportationMode;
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

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getVendorDeliveryReference() {
        return vendorDeliveryReference;
    }

    public void setVendorDeliveryReference(String vendorDeliveryReference) {
        this.vendorDeliveryReference = vendorDeliveryReference;
    }

    public String getVendorChallanNumber() {
        return vendorChallanNumber;
    }

    public void setVendorChallanNumber(String vendorChallanNumber) {
        this.vendorChallanNumber = vendorChallanNumber;
    }

    public LocalDate getVendorChallanDate() {
        return vendorChallanDate;
    }

    public void setVendorChallanDate(LocalDate vendorChallanDate) {
        this.vendorChallanDate = vendorChallanDate;
    }

    public Boolean getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Integer getDaysToDelivery() {
        return daysToDelivery;
    }

    public void setDaysToDelivery(Integer daysToDelivery) {
        this.daysToDelivery = daysToDelivery;
    }

    public Integer getDaysOverdue() {
        return daysOverdue;
    }

    public void setDaysOverdue(Integer daysOverdue) {
        this.daysOverdue = daysOverdue;
    }

    public String getDelayReason() {
        return delayReason;
    }

    public void setDelayReason(String delayReason) {
        this.delayReason = delayReason;
    }

    public Boolean getInspectionRequired() {
        return inspectionRequired;
    }

    public void setInspectionRequired(Boolean inspectionRequired) {
        this.inspectionRequired = inspectionRequired;
    }

    public String getInspectionBy() {
        return inspectionBy;
    }

    public void setInspectionBy(String inspectionBy) {
        this.inspectionBy = inspectionBy;
    }

    public String getInspectionByName() {
        return inspectionByName;
    }

    public void setInspectionByName(String inspectionByName) {
        this.inspectionByName = inspectionByName;
    }

    public LocalDateTime getInspectionDate() {
        return inspectionDate;
    }

    public void setInspectionDate(LocalDateTime inspectionDate) {
        this.inspectionDate = inspectionDate;
    }

    public String getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(String inspectionResult) {
        this.inspectionResult = inspectionResult;
    }

    public String getInspectionNotes() {
        return inspectionNotes;
    }

    public void setInspectionNotes(String inspectionNotes) {
        this.inspectionNotes = inspectionNotes;
    }

    public String getDeliveryReceiptNumber() {
        return deliveryReceiptNumber;
    }

    public void setDeliveryReceiptNumber(String deliveryReceiptNumber) {
        this.deliveryReceiptNumber = deliveryReceiptNumber;
    }

    public String getGatePassNumber() {
        return gatePassNumber;
    }

    public void setGatePassNumber(String gatePassNumber) {
        this.gatePassNumber = gatePassNumber;
    }

    public String getWeighBridgeTicket() {
        return weighBridgeTicket;
    }

    public void setWeighBridgeTicket(String weighBridgeTicket) {
        this.weighBridgeTicket = weighBridgeTicket;
    }

    public String getQualityCertificate() {
        return qualityCertificate;
    }

    public void setQualityCertificate(String qualityCertificate) {
        this.qualityCertificate = qualityCertificate;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public Boolean getAdvancePaymentRequired() {
        return advancePaymentRequired;
    }

    public void setAdvancePaymentRequired(Boolean advancePaymentRequired) {
        this.advancePaymentRequired = advancePaymentRequired;
    }

    public BigDecimal getAdvancePaymentAmount() {
        return advancePaymentAmount;
    }

    public void setAdvancePaymentAmount(BigDecimal advancePaymentAmount) {
        this.advancePaymentAmount = advancePaymentAmount;
    }

    public Boolean getInsuranceRequired() {
        return insuranceRequired;
    }

    public void setInsuranceRequired(Boolean insuranceRequired) {
        this.insuranceRequired = insuranceRequired;
    }

    public String getInsuranceDetails() {
        return insuranceDetails;
    }

    public void setInsuranceDetails(String insuranceDetails) {
        this.insuranceDetails = insuranceDetails;
    }

    public Boolean getRequiresSpecialHandling() {
        return requiresSpecialHandling;
    }

    public void setRequiresSpecialHandling(Boolean requiresSpecialHandling) {
        this.requiresSpecialHandling = requiresSpecialHandling;
    }

    public String getSpecialHandlingInstructions() {
        return specialHandlingInstructions;
    }

    public void setSpecialHandlingInstructions(String specialHandlingInstructions) {
        this.specialHandlingInstructions = specialHandlingInstructions;
    }

    public Boolean getIsHazardousMaterial() {
        return isHazardousMaterial;
    }

    public void setIsHazardousMaterial(Boolean isHazardousMaterial) {
        this.isHazardousMaterial = isHazardousMaterial;
    }

    public String getHazardousHandlingNotes() {
        return hazardousHandlingNotes;
    }

    public void setHazardousHandlingNotes(String hazardousHandlingNotes) {
        this.hazardousHandlingNotes = hazardousHandlingNotes;
    }

    public Boolean getRequiresRefrigeration() {
        return requiresRefrigeration;
    }

    public void setRequiresRefrigeration(Boolean requiresRefrigeration) {
        this.requiresRefrigeration = requiresRefrigeration;
    }

    public String getTemperatureRequirements() {
        return temperatureRequirements;
    }

    public void setTemperatureRequirements(String temperatureRequirements) {
        this.temperatureRequirements = temperatureRequirements;
    }

    public String getDependentMilestone() {
        return dependentMilestone;
    }

    public void setDependentMilestone(String dependentMilestone) {
        this.dependentMilestone = dependentMilestone;
    }

    public Boolean getIsDependentOnPreviousDelivery() {
        return isDependentOnPreviousDelivery;
    }

    public void setIsDependentOnPreviousDelivery(Boolean isDependentOnPreviousDelivery) {
        this.isDependentOnPreviousDelivery = isDependentOnPreviousDelivery;
    }

    public String getDependencyNotes() {
        return dependencyNotes;
    }

    public void setDependencyNotes(String dependencyNotes) {
        this.dependencyNotes = dependencyNotes;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRiskFactors() {
        return riskFactors;
    }

    public void setRiskFactors(String riskFactors) {
        this.riskFactors = riskFactors;
    }

    public String getMitigationPlan() {
        return mitigationPlan;
    }

    public void setMitigationPlan(String mitigationPlan) {
        this.mitigationPlan = mitigationPlan;
    }

    public String getContingencyPlan() {
        return contingencyPlan;
    }

    public void setContingencyPlan(String contingencyPlan) {
        this.contingencyPlan = contingencyPlan;
    }

    public LocalDateTime getLastUpdateDate() {
        return lastUpdateDate;
    }

    public void setLastUpdateDate(LocalDateTime lastUpdateDate) {
        this.lastUpdateDate = lastUpdateDate;
    }

    public String getLastUpdatedBy() {
        return lastUpdatedBy;
    }

    public void setLastUpdatedBy(String lastUpdatedBy) {
        this.lastUpdatedBy = lastUpdatedBy;
    }

    public String getLastUpdatedByName() {
        return lastUpdatedByName;
    }

    public void setLastUpdatedByName(String lastUpdatedByName) {
        this.lastUpdatedByName = lastUpdatedByName;
    }

    public String getUpdateReason() {
        return updateReason;
    }

    public void setUpdateReason(String updateReason) {
        this.updateReason = updateReason;
    }

    public Boolean getVendorNotificationSent() {
        return vendorNotificationSent;
    }

    public void setVendorNotificationSent(Boolean vendorNotificationSent) {
        this.vendorNotificationSent = vendorNotificationSent;
    }

    public LocalDateTime getVendorNotificationDate() {
        return vendorNotificationDate;
    }

    public void setVendorNotificationDate(LocalDateTime vendorNotificationDate) {
        this.vendorNotificationDate = vendorNotificationDate;
    }

    public String getVendorAcknowledgment() {
        return vendorAcknowledgment;
    }

    public void setVendorAcknowledgment(String vendorAcknowledgment) {
        this.vendorAcknowledgment = vendorAcknowledgment;
    }

    public Boolean getDeliveredOnTime() {
        return deliveredOnTime;
    }

    public void setDeliveredOnTime(Boolean deliveredOnTime) {
        this.deliveredOnTime = deliveredOnTime;
    }

    public Boolean getDeliveredInFull() {
        return deliveredInFull;
    }

    public void setDeliveredInFull(Boolean deliveredInFull) {
        this.deliveredInFull = deliveredInFull;
    }

    public Boolean getDeliveredAsPerQuality() {
        return deliveredAsPerQuality;
    }

    public void setDeliveredAsPerQuality(Boolean deliveredAsPerQuality) {
        this.deliveredAsPerQuality = deliveredAsPerQuality;
    }

    public BigDecimal getDeliveryPerformanceScore() {
        return deliveryPerformanceScore;
    }

    public void setDeliveryPerformanceScore(BigDecimal deliveryPerformanceScore) {
        this.deliveryPerformanceScore = deliveryPerformanceScore;
    }

    public String getScheduleRemarks() {
        return scheduleRemarks;
    }

    public void setScheduleRemarks(String scheduleRemarks) {
        this.scheduleRemarks = scheduleRemarks;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public String getIssuesEncountered() {
        return issuesEncountered;
    }

    public void setIssuesEncountered(String issuesEncountered) {
        this.issuesEncountered = issuesEncountered;
    }

    public String getResolutionActions() {
        return resolutionActions;
    }

    public void setResolutionActions(String resolutionActions) {
        this.resolutionActions = resolutionActions;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getIsEarlyDelivery() {
        return isEarlyDelivery;
    }

    public void setIsEarlyDelivery(Boolean isEarlyDelivery) {
        this.isEarlyDelivery = isEarlyDelivery;
    }

    public Boolean getIsLateDelivery() {
        return isLateDelivery;
    }

    public void setIsLateDelivery(Boolean isLateDelivery) {
        this.isLateDelivery = isLateDelivery;
    }

    public Boolean getIsPartialDelivery() {
        return isPartialDelivery;
    }

    public void setIsPartialDelivery(Boolean isPartialDelivery) {
        this.isPartialDelivery = isPartialDelivery;
    }

    public Boolean getRequiresFollowUp() {
        return requiresFollowUp;
    }

    public void setRequiresFollowUp(Boolean requiresFollowUp) {
        this.requiresFollowUp = requiresFollowUp;
    }

    public Boolean getAffectsProjectSchedule() {
        return affectsProjectSchedule;
    }

    public void setAffectsProjectSchedule(Boolean affectsProjectSchedule) {
        this.affectsProjectSchedule = affectsProjectSchedule;
    }
}