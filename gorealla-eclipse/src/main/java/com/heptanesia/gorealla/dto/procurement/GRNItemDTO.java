package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GRNItemDTO extends BaseDTO {
    
    private String grnId;
    private String grnNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Source Information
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
    @NotNull(message = "PO quantity is required")
    @DecimalMin(value = "0.001", message = "PO quantity must be greater than 0")
    private BigDecimal poQuantity;
    
    @NotNull(message = "Unit is required")
    // @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @NotNull(message = "Received quantity is required")
    @DecimalMin(value = "0.0", message = "Received quantity cannot be negative")
    private BigDecimal receivedQuantity;
    
    @DecimalMin(value = "0.0", message = "Accepted quantity cannot be negative")
    private BigDecimal acceptedQuantity;
    
    @DecimalMin(value = "0.0", message = "Rejected quantity cannot be negative")
    private BigDecimal rejectedQuantity;
    
    @DecimalMin(value = "0.0", message = "Pending quantity cannot be negative")
    private BigDecimal pendingQuantity;
    
    // Pricing (from PO)
    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    private BigDecimal unitPrice;
    
    @DecimalMin(value = "0.0", message = "Received value cannot be negative")
    private BigDecimal receivedValue;
    
    @DecimalMin(value = "0.0", message = "Accepted value cannot be negative")
    private BigDecimal acceptedValue;
    
    @DecimalMin(value = "0.0", message = "Rejected value cannot be negative")
    private BigDecimal rejectedValue;
    
    // Quality Assessment
    @Size(max = 20, message = "Quality status must not exceed 20 characters")
    private String qualityStatus; // Pending, Passed, Failed, Conditional, Waived
    
    @DecimalMin(value = "0.0", message = "Quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Quality rating cannot exceed 5")
    private BigDecimal qualityRating;
    
    private String qualityNotes;
    private String qualityCheckBy;
    private String qualityCheckByName;
    private LocalDate qualityCheckDate;
    
    // Inspection Details
    private Boolean inspectionRequired;
    private String inspectionResult; // Pass, Fail, Conditional
    private String inspectionNotes;
    private String inspectedBy;
    private String inspectedByName;
    private LocalDate inspectionDate;
    
    // Testing Information
    private Boolean testingRequired;
    private String testResult; // Pass, Fail, Pending
    private String testCertificateNumber;
    private LocalDate testDate;
    private String testingLab;
    private String testRemarks;
    
    // Batch and Serial Information
    private String batchNumber;
    private String lotNumber;
    private String serialNumbers; // JSON array for multiple serial numbers
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    private String vendorBatchNumber;
    
    // Physical Condition
    private String packagingCondition; // Good, Damaged, Partial, Missing
    private String physicalCondition; // New, Refurbished, Damaged
    private String conditionNotes;
    
    // Storage Information
    private String storageLocation;
    private String rackNumber;
    private String binNumber;
    private String qrCode; // Generated QR code for tracking
    private String barcode;
    
    // Discrepancy Management
    private Boolean hasDiscrepancy;
    private String discrepancyType; // Quantity, Quality, Specification, Documentation
    private String discrepancyDetails;
    private String discrepancyReason;
    private String resolutionStatus; // Open, InProgress, Resolved, Escalated
    private String resolutionNotes;
    
    // Return Information
    private Boolean isReturnable;
    private String returnReason;
    private Boolean isReturned;
    private BigDecimal returnedQuantity;
    private LocalDate returnDate;
    
    // Warranty Information
    private String warrantyPeriod;
    private LocalDate warrantyStartDate;
    private LocalDate warrantyEndDate;
    private String warrantyTerms;
    
    // Compliance and Certification
    private String complianceCertificates; // JSON array
    private Boolean complianceVerified;
    private String complianceNotes;
    
    // Additional Information
    private String specialHandlingNotes;
    private String storageInstructions;
    private String usageInstructions;
    private String itemRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    @DecimalMin(value = "0.0", message = "Receipt percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Receipt percentage cannot exceed 100")
    private BigDecimal receiptPercentage;
    
    @DecimalMin(value = "0.0", message = "Acceptance percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Acceptance percentage cannot exceed 100")
    private BigDecimal acceptancePercentage;
    
    @DecimalMin(value = "0.0", message = "Rejection percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Rejection percentage cannot exceed 100")
    private BigDecimal rejectionPercentage;
    
    private Boolean isFullyReceived;
    private Boolean isFullyAccepted;
    private Boolean hasQualityIssues;
    private Boolean requiresAction;
    private Boolean isPendingInspection;
    private Boolean isPendingTesting;

    // Getters and Setters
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

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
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

    public BigDecimal getPoQuantity() {
        return poQuantity;
    }

    public void setPoQuantity(BigDecimal poQuantity) {
        this.poQuantity = poQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getReceivedValue() {
        return receivedValue;
    }

    public void setReceivedValue(BigDecimal receivedValue) {
        this.receivedValue = receivedValue;
    }

    public BigDecimal getAcceptedValue() {
        return acceptedValue;
    }

    public void setAcceptedValue(BigDecimal acceptedValue) {
        this.acceptedValue = acceptedValue;
    }

    public BigDecimal getRejectedValue() {
        return rejectedValue;
    }

    public void setRejectedValue(BigDecimal rejectedValue) {
        this.rejectedValue = rejectedValue;
    }

    public String getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(String qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public BigDecimal getQualityRating() {
        return qualityRating;
    }

    public void setQualityRating(BigDecimal qualityRating) {
        this.qualityRating = qualityRating;
    }

    public String getQualityNotes() {
        return qualityNotes;
    }

    public void setQualityNotes(String qualityNotes) {
        this.qualityNotes = qualityNotes;
    }

    public String getQualityCheckBy() {
        return qualityCheckBy;
    }

    public void setQualityCheckBy(String qualityCheckBy) {
        this.qualityCheckBy = qualityCheckBy;
    }

    public String getQualityCheckByName() {
        return qualityCheckByName;
    }

    public void setQualityCheckByName(String qualityCheckByName) {
        this.qualityCheckByName = qualityCheckByName;
    }

    public LocalDate getQualityCheckDate() {
        return qualityCheckDate;
    }

    public void setQualityCheckDate(LocalDate qualityCheckDate) {
        this.qualityCheckDate = qualityCheckDate;
    }

    public Boolean getInspectionRequired() {
        return inspectionRequired;
    }

    public void setInspectionRequired(Boolean inspectionRequired) {
        this.inspectionRequired = inspectionRequired;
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

    public String getInspectedBy() {
        return inspectedBy;
    }

    public void setInspectedBy(String inspectedBy) {
        this.inspectedBy = inspectedBy;
    }

    public String getInspectedByName() {
        return inspectedByName;
    }

    public void setInspectedByName(String inspectedByName) {
        this.inspectedByName = inspectedByName;
    }

    public LocalDate getInspectionDate() {
        return inspectionDate;
    }

    public void setInspectionDate(LocalDate inspectionDate) {
        this.inspectionDate = inspectionDate;
    }

    public Boolean getTestingRequired() {
        return testingRequired;
    }

    public void setTestingRequired(Boolean testingRequired) {
        this.testingRequired = testingRequired;
    }

    public String getTestResult() {
        return testResult;
    }

    public void setTestResult(String testResult) {
        this.testResult = testResult;
    }

    public String getTestCertificateNumber() {
        return testCertificateNumber;
    }

    public void setTestCertificateNumber(String testCertificateNumber) {
        this.testCertificateNumber = testCertificateNumber;
    }

    public LocalDate getTestDate() {
        return testDate;
    }

    public void setTestDate(LocalDate testDate) {
        this.testDate = testDate;
    }

    public String getTestingLab() {
        return testingLab;
    }

    public void setTestingLab(String testingLab) {
        this.testingLab = testingLab;
    }

    public String getTestRemarks() {
        return testRemarks;
    }

    public void setTestRemarks(String testRemarks) {
        this.testRemarks = testRemarks;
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

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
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

    public String getWarrantyTerms() {
        return warrantyTerms;
    }

    public void setWarrantyTerms(String warrantyTerms) {
        this.warrantyTerms = warrantyTerms;
    }

    public String getComplianceCertificates() {
        return complianceCertificates;
    }

    public void setComplianceCertificates(String complianceCertificates) {
        this.complianceCertificates = complianceCertificates;
    }

    public Boolean getComplianceVerified() {
        return complianceVerified;
    }

    public void setComplianceVerified(Boolean complianceVerified) {
        this.complianceVerified = complianceVerified;
    }

    public String getComplianceNotes() {
        return complianceNotes;
    }

    public void setComplianceNotes(String complianceNotes) {
        this.complianceNotes = complianceNotes;
    }

    public String getSpecialHandlingNotes() {
        return specialHandlingNotes;
    }

    public void setSpecialHandlingNotes(String specialHandlingNotes) {
        this.specialHandlingNotes = specialHandlingNotes;
    }

    public String getStorageInstructions() {
        return storageInstructions;
    }

    public void setStorageInstructions(String storageInstructions) {
        this.storageInstructions = storageInstructions;
    }

    public String getUsageInstructions() {
        return usageInstructions;
    }

    public void setUsageInstructions(String usageInstructions) {
        this.usageInstructions = usageInstructions;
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

    public BigDecimal getRejectionPercentage() {
        return rejectionPercentage;
    }

    public void setRejectionPercentage(BigDecimal rejectionPercentage) {
        this.rejectionPercentage = rejectionPercentage;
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

    public Boolean getIsPendingInspection() {
        return isPendingInspection;
    }

    public void setIsPendingInspection(Boolean isPendingInspection) {
        this.isPendingInspection = isPendingInspection;
    }

    public Boolean getIsPendingTesting() {
        return isPendingTesting;
    }

    public void setIsPendingTesting(Boolean isPendingTesting) {
        this.isPendingTesting = isPendingTesting;
    }
}