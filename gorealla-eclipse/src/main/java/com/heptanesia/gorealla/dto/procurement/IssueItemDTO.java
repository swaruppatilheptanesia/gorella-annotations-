package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IssueItemDTO extends BaseDTO {
    
    private String issueId;
    private String issueNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Item Information
    @NotBlank(message = "Item master ID is required")
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemDescription;
    private String itemCategoryName;
    
    // Quantity Information
    @NotNull(message = "Issue quantity is required")
    @DecimalMin(value = "0.001", message = "Issue quantity must be greater than 0")
    private BigDecimal issueQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @DecimalMin(value = "0.0", message = "Return quantity cannot be negative")
    private BigDecimal returnQuantity;
    
    @DecimalMin(value = "0.0", message = "Consumed quantity cannot be negative")
    private BigDecimal consumedQuantity;
    
    @DecimalMin(value = "0.0", message = "Wastage quantity cannot be negative")
    private BigDecimal wastageQuantity;
    
    @DecimalMin(value = "0.0", message = "Pending return quantity cannot be negative")
    private BigDecimal pendingReturnQuantity;
    
    // Financial Information
    @DecimalMin(value = "0.0", message = "Unit cost cannot be negative")
    private BigDecimal unitCost;
    
    @DecimalMin(value = "0.0", message = "Total issue value cannot be negative")
    private BigDecimal totalIssueValue;
    
    // Purpose and Usage
    @NotBlank(message = "Purpose is required")
    private String purpose;
    
    private String usageDescription;
    private String usageLocation;
    private String workOrderNumber;
    
    // Batch and Serial Information
    private String batchNumber;
    private String lotNumber;
    private String serialNumbers; // JSON array
    
    // Storage Information
    private String issuedFromLocation;
    private String rackNumber;
    private String binNumber;
    private String qrCode;
    
    // Quality and Condition
    private String qualityStatus; // Good, Acceptable, Below_Standard
    private String conditionNotes;
    private Boolean inspectionRequired;
    private String inspectionNotes;
    
    // Return Management
    private Boolean isReturnable;
    private Boolean returnRequired;
    private LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;
    private String returnCondition; // Good, Damaged, Partial, Not_Returnable
    private String returnNotes;
    
    // Performance Tracking
    private Boolean isConsumed;
    private Boolean isReturned;
    private LocalDate consumptionDate;
    private String consumptionNotes;
    
    @DecimalMin(value = "0.0", message = "Return percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Return percentage cannot exceed 100")
    private BigDecimal returnPercentage;
    
    @DecimalMin(value = "0.0", message = "Wastage percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Wastage percentage cannot exceed 100")
    private BigDecimal wastagePercentage;
    
    // Safety and Compliance
    private Boolean requiresSafetyCheck;
    private String safetyInstructions;
    private Boolean isHazardous;
    private String hazardousHandlingNotes;
    private String complianceRequirements;
    
    // Approval and Authorization
    private Boolean requiresApproval;
    private String approvedBy;
    private String approvedByName;
    private LocalDate approvedDate;
    private String approvalComments;
    
    // Performance Rating
    @DecimalMin(value = "0.0", message = "Usage efficiency cannot be negative")
    @DecimalMax(value = "100.0", message = "Usage efficiency cannot exceed 100")
    private BigDecimal usageEfficiency;
    
    @DecimalMin(value = "0.0", message = "Material performance rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Material performance rating cannot exceed 5")
    private BigDecimal materialPerformanceRating;
    
    // Additional Information
    private String specialInstructions;
    private String handlingInstructions;
    private String storageAfterIssue;
    private String itemRemarks;
    private String attachments; // JSON array
    
    // Status Tracking
    private String issueStatus; // Issued, PartialReturn, FullyReturned, Consumed, Lost
    private String returnStatus; // NotRequired, Pending, Partial, Completed, Overdue
    
    // Computed Fields
    private Boolean isOverdueReturn;
    private Integer daysToExpectedReturn;
    private Boolean hasWastage;
    private Boolean isFullyConsumed;
    private Boolean requiresFollowUp;
    
    // Cost Analysis
    private BigDecimal returnValue;
    private BigDecimal consumedValue;
    private BigDecimal wastageValue;
    private BigDecimal netIssueValue; // Issue - Return

    // Getters and Setters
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

    public BigDecimal getIssueQuantity() {
        return issueQuantity;
    }

    public void setIssueQuantity(BigDecimal issueQuantity) {
        this.issueQuantity = issueQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getReturnQuantity() {
        return returnQuantity;
    }

    public void setReturnQuantity(BigDecimal returnQuantity) {
        this.returnQuantity = returnQuantity;
    }

    public BigDecimal getConsumedQuantity() {
        return consumedQuantity;
    }

    public void setConsumedQuantity(BigDecimal consumedQuantity) {
        this.consumedQuantity = consumedQuantity;
    }

    public BigDecimal getWastageQuantity() {
        return wastageQuantity;
    }

    public void setWastageQuantity(BigDecimal wastageQuantity) {
        this.wastageQuantity = wastageQuantity;
    }

    public BigDecimal getPendingReturnQuantity() {
        return pendingReturnQuantity;
    }

    public void setPendingReturnQuantity(BigDecimal pendingReturnQuantity) {
        this.pendingReturnQuantity = pendingReturnQuantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getTotalIssueValue() {
        return totalIssueValue;
    }

    public void setTotalIssueValue(BigDecimal totalIssueValue) {
        this.totalIssueValue = totalIssueValue;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getUsageDescription() {
        return usageDescription;
    }

    public void setUsageDescription(String usageDescription) {
        this.usageDescription = usageDescription;
    }

    public String getUsageLocation() {
        return usageLocation;
    }

    public void setUsageLocation(String usageLocation) {
        this.usageLocation = usageLocation;
    }

    public String getWorkOrderNumber() {
        return workOrderNumber;
    }

    public void setWorkOrderNumber(String workOrderNumber) {
        this.workOrderNumber = workOrderNumber;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public String getSerialNumbers() {
        return serialNumbers;
    }

    public void setSerialNumbers(String serialNumbers) {
        this.serialNumbers = serialNumbers;
    }

    public String getIssuedFromLocation() {
        return issuedFromLocation;
    }

    public void setIssuedFromLocation(String issuedFromLocation) {
        this.issuedFromLocation = issuedFromLocation;
    }

    public String getRackNumber() {
        return rackNumber;
    }

    public void setRackNumber(String rackNumber) {
        this.rackNumber = rackNumber;
    }

    public String getBinNumber() {
        return binNumber;
    }

    public void setBinNumber(String binNumber) {
        this.binNumber = binNumber;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(String qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public String getConditionNotes() {
        return conditionNotes;
    }

    public void setConditionNotes(String conditionNotes) {
        this.conditionNotes = conditionNotes;
    }

    public Boolean getInspectionRequired() {
        return inspectionRequired;
    }

    public void setInspectionRequired(Boolean inspectionRequired) {
        this.inspectionRequired = inspectionRequired;
    }

    public String getInspectionNotes() {
        return inspectionNotes;
    }

    public void setInspectionNotes(String inspectionNotes) {
        this.inspectionNotes = inspectionNotes;
    }

    public Boolean getIsReturnable() {
        return isReturnable;
    }

    public void setIsReturnable(Boolean isReturnable) {
        this.isReturnable = isReturnable;
    }

    public Boolean getReturnRequired() {
        return returnRequired;
    }

    public void setReturnRequired(Boolean returnRequired) {
        this.returnRequired = returnRequired;
    }

    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public void setExpectedReturnDate(LocalDate expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public Boolean getIsConsumed() {
        return isConsumed;
    }

    public void setIsConsumed(Boolean isConsumed) {
        this.isConsumed = isConsumed;
    }

    public Boolean getIsReturned() {
        return isReturned;
    }

    public void setIsReturned(Boolean isReturned) {
        this.isReturned = isReturned;
    }

    public LocalDate getConsumptionDate() {
        return consumptionDate;
    }

    public void setConsumptionDate(LocalDate consumptionDate) {
        this.consumptionDate = consumptionDate;
    }

    public String getConsumptionNotes() {
        return consumptionNotes;
    }

    public void setConsumptionNotes(String consumptionNotes) {
        this.consumptionNotes = consumptionNotes;
    }

    public BigDecimal getReturnPercentage() {
        return returnPercentage;
    }

    public void setReturnPercentage(BigDecimal returnPercentage) {
        this.returnPercentage = returnPercentage;
    }

    public BigDecimal getWastagePercentage() {
        return wastagePercentage;
    }

    public void setWastagePercentage(BigDecimal wastagePercentage) {
        this.wastagePercentage = wastagePercentage;
    }

    public Boolean getRequiresSafetyCheck() {
        return requiresSafetyCheck;
    }

    public void setRequiresSafetyCheck(Boolean requiresSafetyCheck) {
        this.requiresSafetyCheck = requiresSafetyCheck;
    }

    public String getSafetyInstructions() {
        return safetyInstructions;
    }

    public void setSafetyInstructions(String safetyInstructions) {
        this.safetyInstructions = safetyInstructions;
    }

    public Boolean getIsHazardous() {
        return isHazardous;
    }

    public void setIsHazardous(Boolean isHazardous) {
        this.isHazardous = isHazardous;
    }

    public String getHazardousHandlingNotes() {
        return hazardousHandlingNotes;
    }

    public void setHazardousHandlingNotes(String hazardousHandlingNotes) {
        this.hazardousHandlingNotes = hazardousHandlingNotes;
    }

    public String getComplianceRequirements() {
        return complianceRequirements;
    }

    public void setComplianceRequirements(String complianceRequirements) {
        this.complianceRequirements = complianceRequirements;
    }

    public Boolean getRequiresApproval() {
        return requiresApproval;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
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

    public LocalDate getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(LocalDate approvedDate) {
        this.approvedDate = approvedDate;
    }

    public String getApprovalComments() {
        return approvalComments;
    }

    public void setApprovalComments(String approvalComments) {
        this.approvalComments = approvalComments;
    }

    public BigDecimal getUsageEfficiency() {
        return usageEfficiency;
    }

    public void setUsageEfficiency(BigDecimal usageEfficiency) {
        this.usageEfficiency = usageEfficiency;
    }

    public BigDecimal getMaterialPerformanceRating() {
        return materialPerformanceRating;
    }

    public void setMaterialPerformanceRating(BigDecimal materialPerformanceRating) {
        this.materialPerformanceRating = materialPerformanceRating;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getHandlingInstructions() {
        return handlingInstructions;
    }

    public void setHandlingInstructions(String handlingInstructions) {
        this.handlingInstructions = handlingInstructions;
    }

    public String getStorageAfterIssue() {
        return storageAfterIssue;
    }

    public void setStorageAfterIssue(String storageAfterIssue) {
        this.storageAfterIssue = storageAfterIssue;
    }

    public String getItemRemarks() {
        return itemRemarks;
    }

    public void setItemRemarks(String itemRemarks) {
        this.itemRemarks = itemRemarks;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public String getIssueStatus() {
        return issueStatus;
    }

    public void setIssueStatus(String issueStatus) {
        this.issueStatus = issueStatus;
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }

    public Boolean getIsOverdueReturn() {
        return isOverdueReturn;
    }

    public void setIsOverdueReturn(Boolean isOverdueReturn) {
        this.isOverdueReturn = isOverdueReturn;
    }

    public Integer getDaysToExpectedReturn() {
        return daysToExpectedReturn;
    }

    public void setDaysToExpectedReturn(Integer daysToExpectedReturn) {
        this.daysToExpectedReturn = daysToExpectedReturn;
    }

    public Boolean getHasWastage() {
        return hasWastage;
    }

    public void setHasWastage(Boolean hasWastage) {
        this.hasWastage = hasWastage;
    }

    public Boolean getIsFullyConsumed() {
        return isFullyConsumed;
    }

    public void setIsFullyConsumed(Boolean isFullyConsumed) {
        this.isFullyConsumed = isFullyConsumed;
    }

    public Boolean getRequiresFollowUp() {
        return requiresFollowUp;
    }

    public void setRequiresFollowUp(Boolean requiresFollowUp) {
        this.requiresFollowUp = requiresFollowUp;
    }

    public BigDecimal getReturnValue() {
        return returnValue;
    }

    public void setReturnValue(BigDecimal returnValue) {
        this.returnValue = returnValue;
    }

    public BigDecimal getConsumedValue() {
        return consumedValue;
    }

    public void setConsumedValue(BigDecimal consumedValue) {
        this.consumedValue = consumedValue;
    }

    public BigDecimal getWastageValue() {
        return wastageValue;
    }

    public void setWastageValue(BigDecimal wastageValue) {
        this.wastageValue = wastageValue;
    }

    public BigDecimal getNetIssueValue() {
        return netIssueValue;
    }

    public void setNetIssueValue(BigDecimal netIssueValue) {
        this.netIssueValue = netIssueValue;
    }
}