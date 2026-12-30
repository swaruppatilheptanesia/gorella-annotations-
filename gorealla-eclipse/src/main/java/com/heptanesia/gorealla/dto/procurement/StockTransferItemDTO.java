package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockTransferItemDTO extends BaseDTO {
    
    private String stockTransferId;
    private String transferNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Item Information
    @NotBlank(message = "Item master ID is required")
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemDescription;
    private String itemCategoryId;
    private String itemCategoryName;
    
    // Quantity Information
    @NotNull(message = "Transfer quantity is required")
    @DecimalMin(value = "0.001", message = "Transfer quantity must be greater than 0")
    private BigDecimal transferQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @DecimalMin(value = "0.0", message = "Dispatched quantity cannot be negative")
    private BigDecimal dispatchedQuantity;
    
    @DecimalMin(value = "0.0", message = "Received quantity cannot be negative")
    private BigDecimal receivedQuantity;
    
    @DecimalMin(value = "0.0", message = "Accepted quantity cannot be negative")
    private BigDecimal acceptedQuantity;
    
    @DecimalMin(value = "0.0", message = "Rejected quantity cannot be negative")
    private BigDecimal rejectedQuantity;
    
    @DecimalMin(value = "0.0", message = "Pending quantity cannot be negative")
    private BigDecimal pendingQuantity;
    
    // Valuation Information
    @DecimalMin(value = "0.0", message = "Unit cost cannot be negative")
    private BigDecimal unitCost; // Cost at which item is valued
    
    @DecimalMin(value = "0.0", message = "Total value cannot be negative")
    private BigDecimal totalValue; // Transfer Quantity * Unit Cost
    
    @DecimalMin(value = "0.0", message = "Dispatched value cannot be negative")
    private BigDecimal dispatchedValue;
    
    @DecimalMin(value = "0.0", message = "Received value cannot be negative")
    private BigDecimal receivedValue;
    
    // Batch and Serial Tracking
    private String batchNumber;
    private String lotNumber;
    private String serialNumbers; // JSON array for multiple serial numbers
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    
    // Source Location Details
    private String fromStorageLocation;
    private String fromRackNumber;
    private String fromBinNumber;
    private String fromQRCode;
    
    // Destination Location Details  
    private String toStorageLocation;
    private String toRackNumber;
    private String toBinNumber;
    private String toQRCode; // Generated for destination tracking
    
    // Status and Progress
    @Size(max = 20, message = "Dispatch status must not exceed 20 characters")
    private String dispatchStatus; // Pending, Dispatched, InTransit, Delivered
    
    @Size(max = 20, message = "Receipt status must not exceed 20 characters")
    private String receiptStatus; // Pending, Received, Accepted, Rejected
    
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    // Quality Information
    private Boolean qualityCheckRequired;
    private String qualityStatus; // NotRequired, Pending, Passed, Failed, Conditional
    private String qualityCheckedBy;
    private String qualityCheckedByName;
    private LocalDate qualityCheckDate;
    private String qualityNotes;
    
    @DecimalMin(value = "0.0", message = "Quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Quality rating cannot exceed 5")
    private BigDecimal qualityRating;
    
    // Physical Condition Assessment
    private String packagingCondition; // Good, Damaged, Partial
    private String physicalCondition; // Good, Damaged, Deteriorated
    private String conditionNotes;
    
    // Discrepancy Management
    private Boolean hasDiscrepancy;
    private String discrepancyType; // Quantity, Quality, Condition, Documentation
    private String discrepancyDetails;
    private String discrepancyReason;
    private String resolutionStatus; // Open, InProgress, Resolved
    private String resolutionNotes;
    
    // Special Requirements
    private Boolean requiresSpecialHandling;
    private String specialHandlingInstructions;
    private Boolean isHazardous;
    private String hazardousNotes;
    private Boolean isPerishable;
    private String storageRequirements;
    
    // Return Information
    private Boolean isReturnable;
    private String returnReason;
    private Boolean isReturned;
    private BigDecimal returnedQuantity;
    private LocalDate returnDate;
    
    // Additional Information
    private String itemRemarks;
    private String transferNotes;
    private String handlingInstructions;
    private String attachments; // JSON array
    
    // Computed Fields
    @DecimalMin(value = "0.0", message = "Dispatch percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Dispatch percentage cannot exceed 100")
    private BigDecimal dispatchPercentage;
    
    @DecimalMin(value = "0.0", message = "Receipt percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Receipt percentage cannot exceed 100")
    private BigDecimal receiptPercentage;
    
    @DecimalMin(value = "0.0", message = "Acceptance percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Acceptance percentage cannot exceed 100")
    private BigDecimal acceptancePercentage;
    
    private Boolean isFullyDispatched;
    private Boolean isFullyReceived;
    private Boolean isFullyAccepted;
    private Boolean hasQualityIssues;
    private Boolean requiresAction;
    private Boolean isPendingReceipt;

    // Getters and Setters
    public String getStockTransferId() {
        return stockTransferId;
    }

    public void setStockTransferId(String stockTransferId) {
        this.stockTransferId = stockTransferId;
    }

    public String getTransferNumber() {
        return transferNumber;
    }

    public void setTransferNumber(String transferNumber) {
        this.transferNumber = transferNumber;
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

    public String getItemCategoryId() {
        return itemCategoryId;
    }

    public void setItemCategoryId(String itemCategoryId) {
        this.itemCategoryId = itemCategoryId;
    }

    public String getItemCategoryName() {
        return itemCategoryName;
    }

    public void setItemCategoryName(String itemCategoryName) {
        this.itemCategoryName = itemCategoryName;
    }

    public BigDecimal getTransferQuantity() {
        return transferQuantity;
    }

    public void setTransferQuantity(BigDecimal transferQuantity) {
        this.transferQuantity = transferQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getDispatchedQuantity() {
        return dispatchedQuantity;
    }

    public void setDispatchedQuantity(BigDecimal dispatchedQuantity) {
        this.dispatchedQuantity = dispatchedQuantity;
    }

    public BigDecimal getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(BigDecimal receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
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

    public BigDecimal getPendingQuantity() {
        return pendingQuantity;
    }

    public void setPendingQuantity(BigDecimal pendingQuantity) {
        this.pendingQuantity = pendingQuantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public BigDecimal getDispatchedValue() {
        return dispatchedValue;
    }

    public void setDispatchedValue(BigDecimal dispatchedValue) {
        this.dispatchedValue = dispatchedValue;
    }

    public BigDecimal getReceivedValue() {
        return receivedValue;
    }

    public void setReceivedValue(BigDecimal receivedValue) {
        this.receivedValue = receivedValue;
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

    public LocalDate getManufacturingDate() {
        return manufacturingDate;
    }

    public void setManufacturingDate(LocalDate manufacturingDate) {
        this.manufacturingDate = manufacturingDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getFromStorageLocation() {
        return fromStorageLocation;
    }

    public void setFromStorageLocation(String fromStorageLocation) {
        this.fromStorageLocation = fromStorageLocation;
    }

    public String getFromRackNumber() {
        return fromRackNumber;
    }

    public void setFromRackNumber(String fromRackNumber) {
        this.fromRackNumber = fromRackNumber;
    }

    public String getFromBinNumber() {
        return fromBinNumber;
    }

    public void setFromBinNumber(String fromBinNumber) {
        this.fromBinNumber = fromBinNumber;
    }

    public String getFromQRCode() {
        return fromQRCode;
    }

    public void setFromQRCode(String fromQRCode) {
        this.fromQRCode = fromQRCode;
    }

    public String getToStorageLocation() {
        return toStorageLocation;
    }

    public void setToStorageLocation(String toStorageLocation) {
        this.toStorageLocation = toStorageLocation;
    }

    public String getToRackNumber() {
        return toRackNumber;
    }

    public void setToRackNumber(String toRackNumber) {
        this.toRackNumber = toRackNumber;
    }

    public String getToBinNumber() {
        return toBinNumber;
    }

    public void setToBinNumber(String toBinNumber) {
        this.toBinNumber = toBinNumber;
    }

    public String getToQRCode() {
        return toQRCode;
    }

    public void setToQRCode(String toQRCode) {
        this.toQRCode = toQRCode;
    }

    public String getDispatchStatus() {
        return dispatchStatus;
    }

    public void setDispatchStatus(String dispatchStatus) {
        this.dispatchStatus = dispatchStatus;
    }

    public String getReceiptStatus() {
        return receiptStatus;
    }

    public void setReceiptStatus(String receiptStatus) {
        this.receiptStatus = receiptStatus;
    }

    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public Boolean getQualityCheckRequired() {
        return qualityCheckRequired;
    }

    public void setQualityCheckRequired(Boolean qualityCheckRequired) {
        this.qualityCheckRequired = qualityCheckRequired;
    }

    public String getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(String qualityStatus) {
        this.qualityStatus = qualityStatus;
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

    public String getQualityNotes() {
        return qualityNotes;
    }

    public void setQualityNotes(String qualityNotes) {
        this.qualityNotes = qualityNotes;
    }

    public BigDecimal getQualityRating() {
        return qualityRating;
    }

    public void setQualityRating(BigDecimal qualityRating) {
        this.qualityRating = qualityRating;
    }

    public String getPackagingCondition() {
        return packagingCondition;
    }

    public void setPackagingCondition(String packagingCondition) {
        this.packagingCondition = packagingCondition;
    }

    public String getPhysicalCondition() {
        return physicalCondition;
    }

    public void setPhysicalCondition(String physicalCondition) {
        this.physicalCondition = physicalCondition;
    }

    public String getConditionNotes() {
        return conditionNotes;
    }

    public void setConditionNotes(String conditionNotes) {
        this.conditionNotes = conditionNotes;
    }

    public Boolean getHasDiscrepancy() {
        return hasDiscrepancy;
    }

    public void setHasDiscrepancy(Boolean hasDiscrepancy) {
        this.hasDiscrepancy = hasDiscrepancy;
    }

    public String getDiscrepancyType() {
        return discrepancyType;
    }

    public void setDiscrepancyType(String discrepancyType) {
        this.discrepancyType = discrepancyType;
    }

    public String getDiscrepancyDetails() {
        return discrepancyDetails;
    }

    public void setDiscrepancyDetails(String discrepancyDetails) {
        this.discrepancyDetails = discrepancyDetails;
    }

    public String getDiscrepancyReason() {
        return discrepancyReason;
    }

    public void setDiscrepancyReason(String discrepancyReason) {
        this.discrepancyReason = discrepancyReason;
    }

    public String getResolutionStatus() {
        return resolutionStatus;
    }

    public void setResolutionStatus(String resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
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

    public Boolean getIsHazardous() {
        return isHazardous;
    }

    public void setIsHazardous(Boolean isHazardous) {
        this.isHazardous = isHazardous;
    }

    public String getHazardousNotes() {
        return hazardousNotes;
    }

    public void setHazardousNotes(String hazardousNotes) {
        this.hazardousNotes = hazardousNotes;
    }

    public Boolean getIsPerishable() {
        return isPerishable;
    }

    public void setIsPerishable(Boolean isPerishable) {
        this.isPerishable = isPerishable;
    }

    public String getStorageRequirements() {
        return storageRequirements;
    }

    public void setStorageRequirements(String storageRequirements) {
        this.storageRequirements = storageRequirements;
    }

    public Boolean getIsReturnable() {
        return isReturnable;
    }

    public void setIsReturnable(Boolean isReturnable) {
        this.isReturnable = isReturnable;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public Boolean getIsReturned() {
        return isReturned;
    }

    public void setIsReturned(Boolean isReturned) {
        this.isReturned = isReturned;
    }

    public BigDecimal getReturnedQuantity() {
        return returnedQuantity;
    }

    public void setReturnedQuantity(BigDecimal returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getItemRemarks() {
        return itemRemarks;
    }

    public void setItemRemarks(String itemRemarks) {
        this.itemRemarks = itemRemarks;
    }

    public String getTransferNotes() {
        return transferNotes;
    }

    public void setTransferNotes(String transferNotes) {
        this.transferNotes = transferNotes;
    }

    public String getHandlingInstructions() {
        return handlingInstructions;
    }

    public void setHandlingInstructions(String handlingInstructions) {
        this.handlingInstructions = handlingInstructions;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public BigDecimal getDispatchPercentage() {
        return dispatchPercentage;
    }

    public void setDispatchPercentage(BigDecimal dispatchPercentage) {
        this.dispatchPercentage = dispatchPercentage;
    }

    public BigDecimal getReceiptPercentage() {
        return receiptPercentage;
    }

    public void setReceiptPercentage(BigDecimal receiptPercentage) {
        this.receiptPercentage = receiptPercentage;
    }

    public BigDecimal getAcceptancePercentage() {
        return acceptancePercentage;
    }

    public void setAcceptancePercentage(BigDecimal acceptancePercentage) {
        this.acceptancePercentage = acceptancePercentage;
    }

    public Boolean getIsFullyDispatched() {
        return isFullyDispatched;
    }

    public void setIsFullyDispatched(Boolean isFullyDispatched) {
        this.isFullyDispatched = isFullyDispatched;
    }

    public Boolean getIsFullyReceived() {
        return isFullyReceived;
    }

    public void setIsFullyReceived(Boolean isFullyReceived) {
        this.isFullyReceived = isFullyReceived;
    }

    public Boolean getIsFullyAccepted() {
        return isFullyAccepted;
    }

    public void setIsFullyAccepted(Boolean isFullyAccepted) {
        this.isFullyAccepted = isFullyAccepted;
    }

    public Boolean getHasQualityIssues() {
        return hasQualityIssues;
    }

    public void setHasQualityIssues(Boolean hasQualityIssues) {
        this.hasQualityIssues = hasQualityIssues;
    }

    public Boolean getRequiresAction() {
        return requiresAction;
    }

    public void setRequiresAction(Boolean requiresAction) {
        this.requiresAction = requiresAction;
    }

    public Boolean getIsPendingReceipt() {
        return isPendingReceipt;
    }

    public void setIsPendingReceipt(Boolean isPendingReceipt) {
        this.isPendingReceipt = isPendingReceipt;
    }
}