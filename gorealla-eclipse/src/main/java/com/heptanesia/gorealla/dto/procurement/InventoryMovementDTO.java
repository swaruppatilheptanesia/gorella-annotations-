package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventoryMovementDTO extends BaseDTO {
    
    @NotBlank(message = "Movement number is required")
    @Size(max = 50, message = "Movement number must not exceed 50 characters")
    private String movementNumber;
    
    // Item Information
    @NotBlank(message = "Item master ID is required")
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemDescription;
    private String itemCategoryName;
    
    // Location Information
    @NotBlank(message = "Location ID is required")
    private String locationId;
    private String locationName;
    private String locationCode;
    
    // Movement Details
    @NotNull(message = "Movement date is required")
    private LocalDateTime movementDate;
    
    @NotBlank(message = "Movement type is required")
    @Size(max = 30, message = "Movement type must not exceed 30 characters")
    private String movementType; // Receipt, Issue, Transfer_In, Transfer_Out, Return_In, Return_Out, Adjustment, Scrap, Opening
    
    @Size(max = 30, message = "Transaction type must not exceed 30 characters")
    private String transactionType; // GRN, Issue, StockTransfer, Return, PhysicalCount, WriteOff
    
    @NotNull(message = "Movement quantity is required")
    private BigDecimal movementQuantity; // Can be positive or negative
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    // Stock Levels
    @DecimalMin(value = "0.0", message = "Stock before cannot be negative")
    private BigDecimal stockBefore;
    
    @DecimalMin(value = "0.0", message = "Stock after cannot be negative")
    private BigDecimal stockAfter;
    
    // Financial Information
    @DecimalMin(value = "0.0", message = "Unit cost cannot be negative")
    private BigDecimal unitCost;
    
    private BigDecimal totalValue; // Movement Quantity * Unit Cost (can be negative)
    
    @DecimalMin(value = "0.0", message = "Stock value before cannot be negative")
    private BigDecimal stockValueBefore;
    
    @DecimalMin(value = "0.0", message = "Stock value after cannot be negative")
    private BigDecimal stockValueAfter;
    
    // Source Document Information
    private String sourceDocumentType; // PO, GRN, Issue, Transfer, Return, Adjustment
    private String sourceDocumentId;
    private String sourceDocumentNumber;
    private Integer sourceDocumentLineNumber;
    
    // Transaction Party Information
    private String transactionPartyType; // Vendor, Project, Location, User, Customer
    private String transactionPartyId;
    private String transactionPartyName;
    
    // User and Authorization
    @NotBlank(message = "Performed by is required")
    private String performedBy;
    private String performedByName;
    private String authorizedBy;
    private String authorizedByName;
    private String department;
    
    // Batch and Serial Information
    private String batchNumber;
    private String lotNumber;
    private String serialNumbers; // JSON array for multiple serial numbers
    
    // Storage Location Details
    private String storageLocation;
    private String fromRackNumber;
    private String toRackNumber;
    private String fromBinNumber;
    private String toBinNumber;
    
    // Quality Information
    private String qualityStatus; // Good, Damaged, Expired, Quarantined, Rejected
    private String qualityNotes;
    private Boolean affectsQualityStock;
    
    // Transfer Information (if applicable)
    private String fromLocationId;
    private String fromLocationName;
    private String toLocationId;
    private String toLocationName;
    
    // Project Information
    private String projectNodeId;
    private String projectNodeName;
    
    // Movement Reason and Details
    @NotBlank(message = "Movement reason is required")
    private String movementReason;
    
    private String movementDescription;
    private String movementNotes;
    private String referenceNumber;
    
    // Approval Information
    private Boolean requiresApproval;
    private String approvedBy;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String approvalComments;
    
    // Cost Center and Budget
    private String costCenter;
    private String budgetCode;
    private String accountingCode;
    
    // Physical Verification
    private Boolean physicallyVerified;
    private String verifiedBy;
    private String verifiedByName;
    private LocalDateTime verificationDate;
    
    // System Information
    private String movementStatus; // Completed, Pending, Cancelled, Reversed
    private Boolean isReversalEntry;
    private String originalMovementId;
    private String reversalReason;
    
    // Impact Assessment
    private Boolean affectsStockLevel;
    private Boolean affectsStockValue;
    private Boolean triggersReorderAlert;
    private Boolean affectsReservations;
    
    // Document References
    private String gatePassNumber;
    private String weighBridgeTicket;
    private String qualityCertificate;
    private String transportDocument;
    
    // Additional Information
    private String specialInstructions;
    private String handlingNotes;
    private String discrepancyNotes;
    private String attachments; // JSON array
    
    // Computed Fields
    private Boolean isInwardMovement; // Positive quantity
    private Boolean isOutwardMovement; // Negative quantity
    private Boolean isHighValueMovement;
    private Boolean requiresSpecialApproval;
    private Boolean affectsABC_Classification;
    private Boolean createsStockAlert;
    
    // Movement Category for Analysis
    private String movementCategory; // Normal, Emergency, Bulk, Sample, Return
    private String businessProcess; // Procurement, Production, Sales, Maintenance, Transfer

    // Getters and Setters
    public String getMovementNumber() {
        return movementNumber;
    }

    public void setMovementNumber(String movementNumber) {
        this.movementNumber = movementNumber;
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

    public String getLocationCode() {
        return locationCode;
    }

    public void setLocationCode(String locationCode) {
        this.locationCode = locationCode;
    }

    public LocalDateTime getMovementDate() {
        return movementDate;
    }

    public void setMovementDate(LocalDateTime movementDate) {
        this.movementDate = movementDate;
    }

    public String getMovementType() {
        return movementType;
    }

    public void setMovementType(String movementType) {
        this.movementType = movementType;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getMovementQuantity() {
        return movementQuantity;
    }

    public void setMovementQuantity(BigDecimal movementQuantity) {
        this.movementQuantity = movementQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getStockBefore() {
        return stockBefore;
    }

    public void setStockBefore(BigDecimal stockBefore) {
        this.stockBefore = stockBefore;
    }

    public BigDecimal getStockAfter() {
        return stockAfter;
    }

    public void setStockAfter(BigDecimal stockAfter) {
        this.stockAfter = stockAfter;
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

    public BigDecimal getStockValueBefore() {
        return stockValueBefore;
    }

    public void setStockValueBefore(BigDecimal stockValueBefore) {
        this.stockValueBefore = stockValueBefore;
    }

    public BigDecimal getStockValueAfter() {
        return stockValueAfter;
    }

    public void setStockValueAfter(BigDecimal stockValueAfter) {
        this.stockValueAfter = stockValueAfter;
    }

    public String getSourceDocumentType() {
        return sourceDocumentType;
    }

    public void setSourceDocumentType(String sourceDocumentType) {
        this.sourceDocumentType = sourceDocumentType;
    }

    public String getSourceDocumentId() {
        return sourceDocumentId;
    }

    public void setSourceDocumentId(String sourceDocumentId) {
        this.sourceDocumentId = sourceDocumentId;
    }

    public String getSourceDocumentNumber() {
        return sourceDocumentNumber;
    }

    public void setSourceDocumentNumber(String sourceDocumentNumber) {
        this.sourceDocumentNumber = sourceDocumentNumber;
    }

    public Integer getSourceDocumentLineNumber() {
        return sourceDocumentLineNumber;
    }

    public void setSourceDocumentLineNumber(Integer sourceDocumentLineNumber) {
        this.sourceDocumentLineNumber = sourceDocumentLineNumber;
    }

    public String getTransactionPartyType() {
        return transactionPartyType;
    }

    public void setTransactionPartyType(String transactionPartyType) {
        this.transactionPartyType = transactionPartyType;
    }

    public String getTransactionPartyId() {
        return transactionPartyId;
    }

    public void setTransactionPartyId(String transactionPartyId) {
        this.transactionPartyId = transactionPartyId;
    }

    public String getTransactionPartyName() {
        return transactionPartyName;
    }

    public void setTransactionPartyName(String transactionPartyName) {
        this.transactionPartyName = transactionPartyName;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getPerformedByName() {
        return performedByName;
    }

    public void setPerformedByName(String performedByName) {
        this.performedByName = performedByName;
    }

    public String getAuthorizedBy() {
        return authorizedBy;
    }

    public void setAuthorizedBy(String authorizedBy) {
        this.authorizedBy = authorizedBy;
    }

    public String getAuthorizedByName() {
        return authorizedByName;
    }

    public void setAuthorizedByName(String authorizedByName) {
        this.authorizedByName = authorizedByName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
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

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public String getFromRackNumber() {
        return fromRackNumber;
    }

    public void setFromRackNumber(String fromRackNumber) {
        this.fromRackNumber = fromRackNumber;
    }

    public String getToRackNumber() {
        return toRackNumber;
    }

    public void setToRackNumber(String toRackNumber) {
        this.toRackNumber = toRackNumber;
    }

    public String getFromBinNumber() {
        return fromBinNumber;
    }

    public void setFromBinNumber(String fromBinNumber) {
        this.fromBinNumber = fromBinNumber;
    }

    public String getToBinNumber() {
        return toBinNumber;
    }

    public void setToBinNumber(String toBinNumber) {
        this.toBinNumber = toBinNumber;
    }

    public String getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(String qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public String getQualityNotes() {
        return qualityNotes;
    }

    public void setQualityNotes(String qualityNotes) {
        this.qualityNotes = qualityNotes;
    }

    public Boolean getAffectsQualityStock() {
        return affectsQualityStock;
    }

    public void setAffectsQualityStock(Boolean affectsQualityStock) {
        this.affectsQualityStock = affectsQualityStock;
    }

    public String getFromLocationId() {
        return fromLocationId;
    }

    public void setFromLocationId(String fromLocationId) {
        this.fromLocationId = fromLocationId;
    }

    public String getFromLocationName() {
        return fromLocationName;
    }

    public void setFromLocationName(String fromLocationName) {
        this.fromLocationName = fromLocationName;
    }

    public String getToLocationId() {
        return toLocationId;
    }

    public void setToLocationId(String toLocationId) {
        this.toLocationId = toLocationId;
    }

    public String getToLocationName() {
        return toLocationName;
    }

    public void setToLocationName(String toLocationName) {
        this.toLocationName = toLocationName;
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

    public String getMovementReason() {
        return movementReason;
    }

    public void setMovementReason(String movementReason) {
        this.movementReason = movementReason;
    }

    public String getMovementDescription() {
        return movementDescription;
    }

    public void setMovementDescription(String movementDescription) {
        this.movementDescription = movementDescription;
    }

    public String getMovementNotes() {
        return movementNotes;
    }

    public void setMovementNotes(String movementNotes) {
        this.movementNotes = movementNotes;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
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

    public String getCostCenter() {
        return costCenter;
    }

    public void setCostCenter(String costCenter) {
        this.costCenter = costCenter;
    }

    public String getBudgetCode() {
        return budgetCode;
    }

    public void setBudgetCode(String budgetCode) {
        this.budgetCode = budgetCode;
    }

    public String getAccountingCode() {
        return accountingCode;
    }

    public void setAccountingCode(String accountingCode) {
        this.accountingCode = accountingCode;
    }

    public Boolean getPhysicallyVerified() {
        return physicallyVerified;
    }

    public void setPhysicallyVerified(Boolean physicallyVerified) {
        this.physicallyVerified = physicallyVerified;
    }

    public String getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(String verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public String getVerifiedByName() {
        return verifiedByName;
    }

    public void setVerifiedByName(String verifiedByName) {
        this.verifiedByName = verifiedByName;
    }

    public LocalDateTime getVerificationDate() {
        return verificationDate;
    }

    public void setVerificationDate(LocalDateTime verificationDate) {
        this.verificationDate = verificationDate;
    }

    public String getMovementStatus() {
        return movementStatus;
    }

    public void setMovementStatus(String movementStatus) {
        this.movementStatus = movementStatus;
    }

    public Boolean getIsReversalEntry() {
        return isReversalEntry;
    }

    public void setIsReversalEntry(Boolean isReversalEntry) {
        this.isReversalEntry = isReversalEntry;
    }

    public String getOriginalMovementId() {
        return originalMovementId;
    }

    public void setOriginalMovementId(String originalMovementId) {
        this.originalMovementId = originalMovementId;
    }

    public String getReversalReason() {
        return reversalReason;
    }

    public void setReversalReason(String reversalReason) {
        this.reversalReason = reversalReason;
    }

    public Boolean getAffectsStockLevel() {
        return affectsStockLevel;
    }

    public void setAffectsStockLevel(Boolean affectsStockLevel) {
        this.affectsStockLevel = affectsStockLevel;
    }

    public Boolean getAffectsStockValue() {
        return affectsStockValue;
    }

    public void setAffectsStockValue(Boolean affectsStockValue) {
        this.affectsStockValue = affectsStockValue;
    }

    public Boolean getTriggersReorderAlert() {
        return triggersReorderAlert;
    }

    public void setTriggersReorderAlert(Boolean triggersReorderAlert) {
        this.triggersReorderAlert = triggersReorderAlert;
    }

    public Boolean getAffectsReservations() {
        return affectsReservations;
    }

    public void setAffectsReservations(Boolean affectsReservations) {
        this.affectsReservations = affectsReservations;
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

    public String getTransportDocument() {
        return transportDocument;
    }

    public void setTransportDocument(String transportDocument) {
        this.transportDocument = transportDocument;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getHandlingNotes() {
        return handlingNotes;
    }

    public void setHandlingNotes(String handlingNotes) {
        this.handlingNotes = handlingNotes;
    }

    public String getDiscrepancyNotes() {
        return discrepancyNotes;
    }

    public void setDiscrepancyNotes(String discrepancyNotes) {
        this.discrepancyNotes = discrepancyNotes;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
    }

    public Boolean getIsInwardMovement() {
        return isInwardMovement;
    }

    public void setIsInwardMovement(Boolean isInwardMovement) {
        this.isInwardMovement = isInwardMovement;
    }

    public Boolean getIsOutwardMovement() {
        return isOutwardMovement;
    }

    public void setIsOutwardMovement(Boolean isOutwardMovement) {
        this.isOutwardMovement = isOutwardMovement;
    }

    public Boolean getIsHighValueMovement() {
        return isHighValueMovement;
    }

    public void setIsHighValueMovement(Boolean isHighValueMovement) {
        this.isHighValueMovement = isHighValueMovement;
    }

    public Boolean getRequiresSpecialApproval() {
        return requiresSpecialApproval;
    }

    public void setRequiresSpecialApproval(Boolean requiresSpecialApproval) {
        this.requiresSpecialApproval = requiresSpecialApproval;
    }

    public Boolean getAffectsABC_Classification() {
        return affectsABC_Classification;
    }

    public void setAffectsABC_Classification(Boolean affectsABC_Classification) {
        this.affectsABC_Classification = affectsABC_Classification;
    }

    public Boolean getCreatesStockAlert() {
        return createsStockAlert;
    }

    public void setCreatesStockAlert(Boolean createsStockAlert) {
        this.createsStockAlert = createsStockAlert;
    }

    public String getMovementCategory() {
        return movementCategory;
    }

    public void setMovementCategory(String movementCategory) {
        this.movementCategory = movementCategory;
    }

    public String getBusinessProcess() {
        return businessProcess;
    }

    public void setBusinessProcess(String businessProcess) {
        this.businessProcess = businessProcess;
    }
}