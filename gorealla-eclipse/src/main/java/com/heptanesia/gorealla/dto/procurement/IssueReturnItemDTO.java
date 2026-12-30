package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IssueReturnItemDTO extends BaseDTO {
    
    @NotBlank(message = "Issue return ID is required")
    private String issueReturnId;
    private String returnNumber;
    
    @NotBlank(message = "Issue item ID is required")
    private String issueItemId;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Item Information
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemDescription;
    private String itemCategoryName;
    private String itemSpecifications;
    
    // Original Issue Information
    @NotNull(message = "Original issued quantity is required")
    @DecimalMin(value = "0.001", message = "Original issued quantity must be greater than 0")
    private BigDecimal originalIssuedQuantity;
    
    // Return Quantities
    @NotNull(message = "Returned quantity is required")
    @DecimalMin(value = "0.0", message = "Returned quantity cannot be negative")
    private BigDecimal returnedQuantity;
    
    @DecimalMin(value = "0.0", message = "Accepted quantity cannot be negative")
    private BigDecimal acceptedQuantity;
    
    @DecimalMin(value = "0.0", message = "Rejected quantity cannot be negative")
    private BigDecimal rejectedQuantity;
    
    @DecimalMin(value = "0.0", message = "Damaged quantity cannot be negative")
    private BigDecimal damagedQuantity;
    
    @DecimalMin(value = "0.0", message = "Consumed quantity cannot be negative")
    private BigDecimal consumedQuantity;
    
    @DecimalMin(value = "0.0", message = "Wasted quantity cannot be negative")
    private BigDecimal wastedQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    // Condition Assessment
    @NotBlank(message = "Return condition is required")
    @Size(max = 20, message = "Return condition must not exceed 20 characters")
    private String returnCondition; // Good, Fair, Poor, Damaged, Unusable
    
    @Size(max = 20, message = "Usage level must not exceed 20 characters")
    private String usageLevel; // Unused, LightlyUsed, ModeratelyUsed, HeavilyUsed, Consumed
    
    @Size(max = 20, message = "Quality grade must not exceed 20 characters")
    private String qualityGrade; // A, B, C, Reject
    
    // Usage Analysis
    @DecimalMin(value = "0.0", message = "Expected consumption cannot be negative")
    private BigDecimal expectedConsumption;
    
    @DecimalMin(value = "0.0", message = "Actual consumption cannot be negative")
    private BigDecimal actualConsumption;
    
    private BigDecimal consumptionVariance; // Can be negative (under-consumption)
    
    @DecimalMin(value = "0.0", message = "Consumption efficiency cannot be negative")
    @DecimalMax(value = "100.0", message = "Consumption efficiency cannot exceed 100%")
    private BigDecimal consumptionEfficiency;
    
    private String usageRemarks;
    
    // Condition Details
    @Size(max = 20, message = "Visual inspection result must not exceed 20 characters")
    private String visualInspectionResult; // Pass, Fail
    
    @Size(max = 20, message = "Functional test result must not exceed 20 characters")
    private String functionalTestResult; // Pass, Fail, NA
    
    private String damageDescription;
    private String wastageReason;
    
    // Identification and Tracking
    @Size(max = 50, message = "Batch number must not exceed 50 characters")
    private String batchNumber;
    
    private String serialNumbers;
    
    @Size(max = 100, message = "QR code must not exceed 100 characters")
    private String qrCode;
    
    // Financial Information
    @DecimalMin(value = "0.0", message = "Original value cannot be negative")
    private BigDecimal originalValue;
    
    @DecimalMin(value = "0.0", message = "Return value cannot be negative")
    private BigDecimal returnValue;
    
    @DecimalMin(value = "0.0", message = "Damage value cannot be negative")
    private BigDecimal damageValue;
    
    @DecimalMin(value = "0.0", message = "Wastage value cannot be negative")
    private BigDecimal wastageValue;
    
    // Acceptance Decision
    @Size(max = 20, message = "Acceptance status must not exceed 20 characters")
    private String acceptanceStatus; // Pending, Accepted, Rejected, ConditionallyAccepted
    
    private LocalDate acceptanceDate;
    
    private String acceptedBy;
    private String acceptedByName;
    
    private String rejectionReason;
    
    // Storage Information
    @Size(max = 100, message = "Return storage location must not exceed 100 characters")
    private String returnStorageLocation;
    
    @Size(max = 50, message = "Return storage batch must not exceed 50 characters")
    private String returnStorageBatch;
    
    // Reuse Assessment
    private Boolean isReusable;
    
    @Size(max = 20, message = "Reusability grade must not exceed 20 characters")
    private String reusabilityGrade; // Excellent, Good, Fair, Poor, NotReusable
    
    private String reusabilityRemarks;
    private String reuseRecommendations;
    
    // Performance Analysis
    @DecimalMin(value = "1.0", message = "Performance rating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "Performance rating cannot exceed 5.0")
    private BigDecimal performanceRating;
    
    @DecimalMin(value = "1.0", message = "Durability rating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "Durability rating cannot exceed 5.0")
    private BigDecimal durabilityRating;
    
    @DecimalMin(value = "1.0", message = "Cost efficiency rating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "Cost efficiency rating cannot exceed 5.0")
    private BigDecimal costEfficiencyRating;
    
    // Quality Assessment
    private String qualityAssessmentNotes;
    private String usageNotes;
    
    // Vendor Performance Impact
    private String vendorPerformanceImpact;
    
    // Learning and Improvement
    private String lessonsLearned;
    private String improvementSuggestions;
    
    // System Fields
    private Boolean inventoryUpdated;
    private LocalDateTime inventoryUpdateDate;
    
    private String itemNotes;
    private String lineItemMetadata; // JSON metadata
    
    // Constructor
    public IssueReturnItemDTO() {
        super();
    }
    
    // Getters and Setters
    public String getIssueReturnId() {
        return issueReturnId;
    }
    
    public void setIssueReturnId(String issueReturnId) {
        this.issueReturnId = issueReturnId;
    }
    
    public String getReturnNumber() {
        return returnNumber;
    }
    
    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }
    
    public String getIssueItemId() {
        return issueItemId;
    }
    
    public void setIssueItemId(String issueItemId) {
        this.issueItemId = issueItemId;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }
    
    public String getItemMasterId() {
        return itemMasterId;
    }
    
    public void setItemMasterId(String itemMasterId) {
        this.itemMasterId = itemMasterId;
    }
    
    public String getItemCode() {
        return itemCode;
    }
    
    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public String getItemDescription() {
        return itemDescription;
    }
    
    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }
    
    public String getItemCategoryName() {
        return itemCategoryName;
    }
    
    public void setItemCategoryName(String itemCategoryName) {
        this.itemCategoryName = itemCategoryName;
    }
    
    public String getItemSpecifications() {
        return itemSpecifications;
    }
    
    public void setItemSpecifications(String itemSpecifications) {
        this.itemSpecifications = itemSpecifications;
    }
    
    public BigDecimal getOriginalIssuedQuantity() {
        return originalIssuedQuantity;
    }
    
    public void setOriginalIssuedQuantity(BigDecimal originalIssuedQuantity) {
        this.originalIssuedQuantity = originalIssuedQuantity;
    }
    
    public BigDecimal getReturnedQuantity() {
        return returnedQuantity;
    }
    
    public void setReturnedQuantity(BigDecimal returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }
    
    public BigDecimal getAcceptedQuantity() {
        return acceptedQuantity;
    }
    
    public void setAcceptedQuantity(BigDecimal acceptedQuantity) {
        this.acceptedQuantity = acceptedQuantity;
    }
    
    public BigDecimal getRejectedQuantity() {
        return rejectedQuantity;
    }
    
    public void setRejectedQuantity(BigDecimal rejectedQuantity) {
        this.rejectedQuantity = rejectedQuantity;
    }
    
    public BigDecimal getDamagedQuantity() {
        return damagedQuantity;
    }
    
    public void setDamagedQuantity(BigDecimal damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }
    
    public BigDecimal getConsumedQuantity() {
        return consumedQuantity;
    }
    
    public void setConsumedQuantity(BigDecimal consumedQuantity) {
        this.consumedQuantity = consumedQuantity;
    }
    
    public BigDecimal getWastedQuantity() {
        return wastedQuantity;
    }
    
    public void setWastedQuantity(BigDecimal wastedQuantity) {
        this.wastedQuantity = wastedQuantity;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public String getReturnCondition() {
        return returnCondition;
    }
    
    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }
    
    public String getUsageLevel() {
        return usageLevel;
    }
    
    public void setUsageLevel(String usageLevel) {
        this.usageLevel = usageLevel;
    }
    
    public String getQualityGrade() {
        return qualityGrade;
    }
    
    public void setQualityGrade(String qualityGrade) {
        this.qualityGrade = qualityGrade;
    }
    
    public BigDecimal getExpectedConsumption() {
        return expectedConsumption;
    }
    
    public void setExpectedConsumption(BigDecimal expectedConsumption) {
        this.expectedConsumption = expectedConsumption;
    }
    
    public BigDecimal getActualConsumption() {
        return actualConsumption;
    }
    
    public void setActualConsumption(BigDecimal actualConsumption) {
        this.actualConsumption = actualConsumption;
    }
    
    public BigDecimal getConsumptionVariance() {
        return consumptionVariance;
    }
    
    public void setConsumptionVariance(BigDecimal consumptionVariance) {
        this.consumptionVariance = consumptionVariance;
    }
    
    public BigDecimal getConsumptionEfficiency() {
        return consumptionEfficiency;
    }
    
    public void setConsumptionEfficiency(BigDecimal consumptionEfficiency) {
        this.consumptionEfficiency = consumptionEfficiency;
    }
    
    public String getUsageRemarks() {
        return usageRemarks;
    }
    
    public void setUsageRemarks(String usageRemarks) {
        this.usageRemarks = usageRemarks;
    }
    
    public String getVisualInspectionResult() {
        return visualInspectionResult;
    }
    
    public void setVisualInspectionResult(String visualInspectionResult) {
        this.visualInspectionResult = visualInspectionResult;
    }
    
    public String getFunctionalTestResult() {
        return functionalTestResult;
    }
    
    public void setFunctionalTestResult(String functionalTestResult) {
        this.functionalTestResult = functionalTestResult;
    }
    
    public String getDamageDescription() {
        return damageDescription;
    }
    
    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }
    
    public String getWastageReason() {
        return wastageReason;
    }
    
    public void setWastageReason(String wastageReason) {
        this.wastageReason = wastageReason;
    }
    
    public String getBatchNumber() {
        return batchNumber;
    }
    
    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }
    
    public String getSerialNumbers() {
        return serialNumbers;
    }
    
    public void setSerialNumbers(String serialNumbers) {
        this.serialNumbers = serialNumbers;
    }
    
    public String getQrCode() {
        return qrCode;
    }
    
    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }
    
    public BigDecimal getOriginalValue() {
        return originalValue;
    }
    
    public void setOriginalValue(BigDecimal originalValue) {
        this.originalValue = originalValue;
    }
    
    public BigDecimal getReturnValue() {
        return returnValue;
    }
    
    public void setReturnValue(BigDecimal returnValue) {
        this.returnValue = returnValue;
    }
    
    public BigDecimal getDamageValue() {
        return damageValue;
    }
    
    public void setDamageValue(BigDecimal damageValue) {
        this.damageValue = damageValue;
    }
    
    public BigDecimal getWastageValue() {
        return wastageValue;
    }
    
    public void setWastageValue(BigDecimal wastageValue) {
        this.wastageValue = wastageValue;
    }
    
    public String getAcceptanceStatus() {
        return acceptanceStatus;
    }
    
    public void setAcceptanceStatus(String acceptanceStatus) {
        this.acceptanceStatus = acceptanceStatus;
    }
    
    public LocalDate getAcceptanceDate() {
        return acceptanceDate;
    }
    
    public void setAcceptanceDate(LocalDate acceptanceDate) {
        this.acceptanceDate = acceptanceDate;
    }
    
    public String getAcceptedBy() {
        return acceptedBy;
    }
    
    public void setAcceptedBy(String acceptedBy) {
        this.acceptedBy = acceptedBy;
    }
    
    public String getAcceptedByName() {
        return acceptedByName;
    }
    
    public void setAcceptedByName(String acceptedByName) {
        this.acceptedByName = acceptedByName;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public String getReturnStorageLocation() {
        return returnStorageLocation;
    }
    
    public void setReturnStorageLocation(String returnStorageLocation) {
        this.returnStorageLocation = returnStorageLocation;
    }
    
    public String getReturnStorageBatch() {
        return returnStorageBatch;
    }
    
    public void setReturnStorageBatch(String returnStorageBatch) {
        this.returnStorageBatch = returnStorageBatch;
    }
    
    public Boolean getIsReusable() {
        return isReusable;
    }
    
    public void setIsReusable(Boolean isReusable) {
        this.isReusable = isReusable;
    }
    
    public String getReusabilityGrade() {
        return reusabilityGrade;
    }
    
    public void setReusabilityGrade(String reusabilityGrade) {
        this.reusabilityGrade = reusabilityGrade;
    }
    
    public String getReusabilityRemarks() {
        return reusabilityRemarks;
    }
    
    public void setReusabilityRemarks(String reusabilityRemarks) {
        this.reusabilityRemarks = reusabilityRemarks;
    }
    
    public String getReuseRecommendations() {
        return reuseRecommendations;
    }
    
    public void setReuseRecommendations(String reuseRecommendations) {
        this.reuseRecommendations = reuseRecommendations;
    }
    
    public BigDecimal getPerformanceRating() {
        return performanceRating;
    }
    
    public void setPerformanceRating(BigDecimal performanceRating) {
        this.performanceRating = performanceRating;
    }
    
    public BigDecimal getDurabilityRating() {
        return durabilityRating;
    }
    
    public void setDurabilityRating(BigDecimal durabilityRating) {
        this.durabilityRating = durabilityRating;
    }
    
    public BigDecimal getCostEfficiencyRating() {
        return costEfficiencyRating;
    }
    
    public void setCostEfficiencyRating(BigDecimal costEfficiencyRating) {
        this.costEfficiencyRating = costEfficiencyRating;
    }
    
    public String getQualityAssessmentNotes() {
        return qualityAssessmentNotes;
    }
    
    public void setQualityAssessmentNotes(String qualityAssessmentNotes) {
        this.qualityAssessmentNotes = qualityAssessmentNotes;
    }
    
    public String getUsageNotes() {
        return usageNotes;
    }
    
    public void setUsageNotes(String usageNotes) {
        this.usageNotes = usageNotes;
    }
    
    public String getVendorPerformanceImpact() {
        return vendorPerformanceImpact;
    }
    
    public void setVendorPerformanceImpact(String vendorPerformanceImpact) {
        this.vendorPerformanceImpact = vendorPerformanceImpact;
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
    
    public Boolean getInventoryUpdated() {
        return inventoryUpdated;
    }
    
    public void setInventoryUpdated(Boolean inventoryUpdated) {
        this.inventoryUpdated = inventoryUpdated;
    }
    
    public LocalDateTime getInventoryUpdateDate() {
        return inventoryUpdateDate;
    }
    
    public void setInventoryUpdateDate(LocalDateTime inventoryUpdateDate) {
        this.inventoryUpdateDate = inventoryUpdateDate;
    }
    
    public String getItemNotes() {
        return itemNotes;
    }
    
    public void setItemNotes(String itemNotes) {
        this.itemNotes = itemNotes;
    }
    
    public String getLineItemMetadata() {
        return lineItemMetadata;
    }
    
    public void setLineItemMetadata(String lineItemMetadata) {
        this.lineItemMetadata = lineItemMetadata;
    }
}