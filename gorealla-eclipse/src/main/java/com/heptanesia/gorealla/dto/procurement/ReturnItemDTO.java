package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReturnItemDTO extends BaseDTO {
    
    private String returnId;
    private String returnNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Source Information
    private String grnItemId;
    private String grnNumber;
    private String poItemId;
    private String poNumber;
    private String itemMasterId;
    
    // Item Information
    private String itemCode;
    
    @NotBlank(message = "Item description is required")
    private String itemDescription;
    
    private String itemSpecifications;
    private String brand;
    private String model;
    private String manufacturer;
    private String partNumber;
    
    // Quantity Information
    @DecimalMin(value = "0.001", message = "Available quantity must be greater than 0")
    private BigDecimal availableQuantity; // Quantity available for return
    
    @NotNull(message = "Return quantity is required")
    @DecimalMin(value = "0.001", message = "Return quantity must be greater than 0")
    private BigDecimal returnQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @DecimalMin(value = "0.0", message = "Processed quantity cannot be negative")
    private BigDecimal processedQuantity;
    
    @DecimalMin(value = "0.0", message = "Pending quantity cannot be negative")
    private BigDecimal pendingQuantity;
    
    // Financial Information
    @DecimalMin(value = "0.0", message = "Unit cost cannot be negative")
    private BigDecimal unitCost; // Original cost from PO
    
    @DecimalMin(value = "0.0", message = "Return value cannot be negative")
    private BigDecimal returnValue; // Return Quantity * Unit Cost
    
    @DecimalMin(value = "0.0", message = "Refund amount cannot be negative")
    private BigDecimal refundAmount;
    
    @DecimalMin(value = "0.0", message = "Credit amount cannot be negative")
    private BigDecimal creditAmount;
    
    @DecimalMin(value = "0.0", message = "Replacement cost cannot be negative")
    private BigDecimal replacementCost;
    
    // Return Reason and Details
    @NotBlank(message = "Return reason is required")
    private String returnReason;
    
    private String returnDetails;
    private String defectDescription;
    private String qualityIssues;
    
    // Batch and Serial Information
    private String batchNumber;
    private String lotNumber;
    private String serialNumbers; // JSON array for multiple serial numbers
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    private String vendorBatchNumber;
    
    // Physical Condition
    private String physicalCondition; // Good, Damaged, Defective, Expired
    private String packagingCondition; // Original, Damaged, Missing, Partial
    private String conditionNotes;
    
    // Quality Assessment
    private Boolean qualityInspectionRequired;
    private String qualityInspectionResult; // Pass, Fail, Conditional
    private String qualityInspectedBy;
    private String qualityInspectedByName;
    private LocalDate qualityInspectionDate;
    private String qualityNotes;
    
    @DecimalMin(value = "0.0", message = "Quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Quality rating cannot exceed 5")
    private BigDecimal qualityRating;
    
    // Resolution Information
    @Size(max = 20, message = "Resolution type must not exceed 20 characters")
    private String resolutionType; // Replacement, Refund, Credit, Repair, WriteOff
    
    @Size(max = 20, message = "Resolution status must not exceed 20 characters")
    private String resolutionStatus; // Pending, InProgress, Completed, Escalated
    
    private String resolutionDetails;
    private String resolutionNotes;
    private LocalDate resolutionDate;
    
    // Replacement Information
    private Boolean replacementRequired;
    private String replacementItemId;
    private String replacementItemCode;
    private String replacementPONumber;
    private LocalDate replacementDeliveryDate;
    
    @DecimalMin(value = "0.0", message = "Replacement quantity cannot be negative")
    private BigDecimal replacementQuantity;
    
    // Vendor Response
    private Boolean vendorAcceptance;
    private String vendorResponse;
    private String vendorComments;
    private LocalDate vendorResponseDate;
    
    // Storage and Location
    private String storageLocation; // Where returned item is currently stored
    private String rackNumber;
    private String binNumber;
    private String qrCode;
    
    // Warranty Information
    private Boolean isUnderWarranty;
    private String warrantyPeriod;
    private LocalDate warrantyStartDate;
    private LocalDate warrantyEndDate;
    private String warrantyClaimNumber;
    
    // Disposal Information
    private Boolean requiresDisposal;
    private String disposalMethod; // Scrap, Recycle, Donate, Sell
    private String disposalApprovedBy;
    private String disposalApprovedByName;
    private LocalDate disposalDate;
    private String disposalNotes;
    
    // Root Cause Analysis
    private String rootCause;
    private String contributingFactors;
    private String correctiveActions;
    private String preventiveActions;
    
    // Additional Information
    private String specialHandlingRequired;
    private String handlingInstructions;
    private String returnNotes;
    private String itemRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    @DecimalMin(value = "0.0", message = "Processing percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Processing percentage cannot exceed 100")
    private BigDecimal processingPercentage;
    
    private Boolean isFullyProcessed;
    private Boolean requiresApproval;
    private Boolean isHighValue; // Based on return value threshold
    private Boolean isPriorityItem;
    private Boolean hasQualityIssues;
    private Boolean affectsVendorRating;
    
    // Status Flags
    private Boolean isResolved;
    private Boolean isRefunded;
    private Boolean isReplaced;
    private Boolean isWrittenOff;
    private Boolean requiresFollowUp;

    // Getters and Setters
    public String getReturnId() {
        return returnId;
    }

    public void setReturnId(String returnId) {
        this.returnId = returnId;
    }

    public String getReturnNumber() {
        return returnNumber;
    }

    public void setReturnNumber(String returnNumber) {
        this.returnNumber = returnNumber;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getGrnItemId() {
        return grnItemId;
    }

    public void setGrnItemId(String grnItemId) {
        this.grnItemId = grnItemId;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public String getPoItemId() {
        return poItemId;
    }

    public void setPoItemId(String poItemId) {
        this.poItemId = poItemId;
    }

    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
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

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public String getItemSpecifications() {
        return itemSpecifications;
    }

    public void setItemSpecifications(String itemSpecifications) {
        this.itemSpecifications = itemSpecifications;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getPartNumber() {
        return partNumber;
    }

    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }

    public BigDecimal getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(BigDecimal availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public BigDecimal getReturnQuantity() {
        return returnQuantity;
    }

    public void setReturnQuantity(BigDecimal returnQuantity) {
        this.returnQuantity = returnQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getProcessedQuantity() {
        return processedQuantity;
    }

    public void setProcessedQuantity(BigDecimal processedQuantity) {
        this.processedQuantity = processedQuantity;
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

    public BigDecimal getReturnValue() {
        return returnValue;
    }

    public void setReturnValue(BigDecimal returnValue) {
        this.returnValue = returnValue;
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

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public String getReturnDetails() {
        return returnDetails;
    }

    public void setReturnDetails(String returnDetails) {
        this.returnDetails = returnDetails;
    }

    public String getDefectDescription() {
        return defectDescription;
    }

    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public String getQualityIssues() {
        return qualityIssues;
    }

    public void setQualityIssues(String qualityIssues) {
        this.qualityIssues = qualityIssues;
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

    public String getVendorBatchNumber() {
        return vendorBatchNumber;
    }

    public void setVendorBatchNumber(String vendorBatchNumber) {
        this.vendorBatchNumber = vendorBatchNumber;
    }

    public String getPhysicalCondition() {
        return physicalCondition;
    }

    public void setPhysicalCondition(String physicalCondition) {
        this.physicalCondition = physicalCondition;
    }

    public String getPackagingCondition() {
        return packagingCondition;
    }

    public void setPackagingCondition(String packagingCondition) {
        this.packagingCondition = packagingCondition;
    }

    public String getConditionNotes() {
        return conditionNotes;
    }

    public void setConditionNotes(String conditionNotes) {
        this.conditionNotes = conditionNotes;
    }

    public Boolean getQualityInspectionRequired() {
        return qualityInspectionRequired;
    }

    public void setQualityInspectionRequired(Boolean qualityInspectionRequired) {
        this.qualityInspectionRequired = qualityInspectionRequired;
    }

    public String getQualityInspectionResult() {
        return qualityInspectionResult;
    }

    public void setQualityInspectionResult(String qualityInspectionResult) {
        this.qualityInspectionResult = qualityInspectionResult;
    }

    public String getQualityInspectedBy() {
        return qualityInspectedBy;
    }

    public void setQualityInspectedBy(String qualityInspectedBy) {
        this.qualityInspectedBy = qualityInspectedBy;
    }

    public String getQualityInspectedByName() {
        return qualityInspectedByName;
    }

    public void setQualityInspectedByName(String qualityInspectedByName) {
        this.qualityInspectedByName = qualityInspectedByName;
    }

    public LocalDate getQualityInspectionDate() {
        return qualityInspectionDate;
    }

    public void setQualityInspectionDate(LocalDate qualityInspectionDate) {
        this.qualityInspectionDate = qualityInspectionDate;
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

    public String getResolutionType() {
        return resolutionType;
    }

    public void setResolutionType(String resolutionType) {
        this.resolutionType = resolutionType;
    }

    public String getResolutionStatus() {
        return resolutionStatus;
    }

    public void setResolutionStatus(String resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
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

    public LocalDate getResolutionDate() {
        return resolutionDate;
    }

    public void setResolutionDate(LocalDate resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public Boolean getReplacementRequired() {
        return replacementRequired;
    }

    public void setReplacementRequired(Boolean replacementRequired) {
        this.replacementRequired = replacementRequired;
    }

    public String getReplacementItemId() {
        return replacementItemId;
    }

    public void setReplacementItemId(String replacementItemId) {
        this.replacementItemId = replacementItemId;
    }

    public String getReplacementItemCode() {
        return replacementItemCode;
    }

    public void setReplacementItemCode(String replacementItemCode) {
        this.replacementItemCode = replacementItemCode;
    }

    public String getReplacementPONumber() {
        return replacementPONumber;
    }

    public void setReplacementPONumber(String replacementPONumber) {
        this.replacementPONumber = replacementPONumber;
    }

    public LocalDate getReplacementDeliveryDate() {
        return replacementDeliveryDate;
    }

    public void setReplacementDeliveryDate(LocalDate replacementDeliveryDate) {
        this.replacementDeliveryDate = replacementDeliveryDate;
    }

    public BigDecimal getReplacementQuantity() {
        return replacementQuantity;
    }

    public void setReplacementQuantity(BigDecimal replacementQuantity) {
        this.replacementQuantity = replacementQuantity;
    }

    public Boolean getVendorAcceptance() {
        return vendorAcceptance;
    }

    public void setVendorAcceptance(Boolean vendorAcceptance) {
        this.vendorAcceptance = vendorAcceptance;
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

    public LocalDate getVendorResponseDate() {
        return vendorResponseDate;
    }

    public void setVendorResponseDate(LocalDate vendorResponseDate) {
        this.vendorResponseDate = vendorResponseDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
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

    public Boolean getIsUnderWarranty() {
        return isUnderWarranty;
    }

    public void setIsUnderWarranty(Boolean isUnderWarranty) {
        this.isUnderWarranty = isUnderWarranty;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public LocalDate getWarrantyStartDate() {
        return warrantyStartDate;
    }

    public void setWarrantyStartDate(LocalDate warrantyStartDate) {
        this.warrantyStartDate = warrantyStartDate;
    }

    public LocalDate getWarrantyEndDate() {
        return warrantyEndDate;
    }

    public void setWarrantyEndDate(LocalDate warrantyEndDate) {
        this.warrantyEndDate = warrantyEndDate;
    }

    public String getWarrantyClaimNumber() {
        return warrantyClaimNumber;
    }

    public void setWarrantyClaimNumber(String warrantyClaimNumber) {
        this.warrantyClaimNumber = warrantyClaimNumber;
    }

    public Boolean getRequiresDisposal() {
        return requiresDisposal;
    }

    public void setRequiresDisposal(Boolean requiresDisposal) {
        this.requiresDisposal = requiresDisposal;
    }

    public String getDisposalMethod() {
        return disposalMethod;
    }

    public void setDisposalMethod(String disposalMethod) {
        this.disposalMethod = disposalMethod;
    }

    public String getDisposalApprovedBy() {
        return disposalApprovedBy;
    }

    public void setDisposalApprovedBy(String disposalApprovedBy) {
        this.disposalApprovedBy = disposalApprovedBy;
    }

    public String getDisposalApprovedByName() {
        return disposalApprovedByName;
    }

    public void setDisposalApprovedByName(String disposalApprovedByName) {
        this.disposalApprovedByName = disposalApprovedByName;
    }

    public LocalDate getDisposalDate() {
        return disposalDate;
    }

    public void setDisposalDate(LocalDate disposalDate) {
        this.disposalDate = disposalDate;
    }

    public String getDisposalNotes() {
        return disposalNotes;
    }

    public void setDisposalNotes(String disposalNotes) {
        this.disposalNotes = disposalNotes;
    }

    public String getRootCause() {
        return rootCause;
    }

    public void setRootCause(String rootCause) {
        this.rootCause = rootCause;
    }

    public String getContributingFactors() {
        return contributingFactors;
    }

    public void setContributingFactors(String contributingFactors) {
        this.contributingFactors = contributingFactors;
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

    public String getSpecialHandlingRequired() {
        return specialHandlingRequired;
    }

    public void setSpecialHandlingRequired(String specialHandlingRequired) {
        this.specialHandlingRequired = specialHandlingRequired;
    }

    public String getHandlingInstructions() {
        return handlingInstructions;
    }

    public void setHandlingInstructions(String handlingInstructions) {
        this.handlingInstructions = handlingInstructions;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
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

    public BigDecimal getProcessingPercentage() {
        return processingPercentage;
    }

    public void setProcessingPercentage(BigDecimal processingPercentage) {
        this.processingPercentage = processingPercentage;
    }

    public Boolean getIsFullyProcessed() {
        return isFullyProcessed;
    }

    public void setIsFullyProcessed(Boolean isFullyProcessed) {
        this.isFullyProcessed = isFullyProcessed;
    }

    public Boolean getRequiresApproval() {
        return requiresApproval;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }

    public Boolean getIsHighValue() {
        return isHighValue;
    }

    public void setIsHighValue(Boolean isHighValue) {
        this.isHighValue = isHighValue;
    }

    public Boolean getIsPriorityItem() {
        return isPriorityItem;
    }

    public void setIsPriorityItem(Boolean isPriorityItem) {
        this.isPriorityItem = isPriorityItem;
    }

    public Boolean getHasQualityIssues() {
        return hasQualityIssues;
    }

    public void setHasQualityIssues(Boolean hasQualityIssues) {
        this.hasQualityIssues = hasQualityIssues;
    }

    public Boolean getAffectsVendorRating() {
        return affectsVendorRating;
    }

    public void setAffectsVendorRating(Boolean affectsVendorRating) {
        this.affectsVendorRating = affectsVendorRating;
    }

    public Boolean getIsResolved() {
        return isResolved;
    }

    public void setIsResolved(Boolean isResolved) {
        this.isResolved = isResolved;
    }

    public Boolean getIsRefunded() {
        return isRefunded;
    }

    public void setIsRefunded(Boolean isRefunded) {
        this.isRefunded = isRefunded;
    }

    public Boolean getIsReplaced() {
        return isReplaced;
    }

    public void setIsReplaced(Boolean isReplaced) {
        this.isReplaced = isReplaced;
    }

    public Boolean getIsWrittenOff() {
        return isWrittenOff;
    }

    public void setIsWrittenOff(Boolean isWrittenOff) {
        this.isWrittenOff = isWrittenOff;
    }

    public Boolean getRequiresFollowUp() {
        return requiresFollowUp;
    }

    public void setRequiresFollowUp(Boolean requiresFollowUp) {
        this.requiresFollowUp = requiresFollowUp;
    }
}