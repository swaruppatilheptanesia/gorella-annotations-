package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventoryDTO extends BaseDTO {
    
    // Primary Keys
    @NotBlank(message = "Item master ID is required")
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemDescription;
    
    @NotBlank(message = "Location ID is required")
    private String locationId;
    private String locationName;
    private String locationCode;
    
    // Item Category Information
    private String itemCategoryId;
    private String itemCategoryName;
    private String itemCategoryPath;
    
    // Quantity Information
    @NotNull(message = "Current stock is required")
    @DecimalMin(value = "0.0", message = "Current stock cannot be negative")
    private BigDecimal currentStock;
    
    @DecimalMin(value = "0.0", message = "Available stock cannot be negative")
    private BigDecimal availableStock; // Current - Reserved - Quarantined
    
    @DecimalMin(value = "0.0", message = "Reserved stock cannot be negative")
    private BigDecimal reservedStock; // Reserved for issues/transfers
    
    @DecimalMin(value = "0.0", message = "Quarantined stock cannot be negative")
    private BigDecimal quarantinedStock; // Held for quality issues
    
    @DecimalMin(value = "0.0", message = "In transit stock cannot be negative")
    private BigDecimal inTransitStock; // Items in transit to this location
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    // Reorder Parameters
    @DecimalMin(value = "0.0", message = "Minimum stock cannot be negative")
    private BigDecimal minimumStock;
    
    @DecimalMin(value = "0.0", message = "Maximum stock cannot be negative")
    private BigDecimal maximumStock;
    
    @DecimalMin(value = "0.0", message = "Reorder level cannot be negative")
    private BigDecimal reorderLevel;
    
    @DecimalMin(value = "0.0", message = "Safety stock cannot be negative")
    private BigDecimal safetyStock;
    
    @DecimalMin(value = "0.0", message = "Economic order quantity cannot be negative")
    private BigDecimal economicOrderQuantity;
    
    // Valuation Information
    @DecimalMin(value = "0.0", message = "Average unit cost cannot be negative")
    private BigDecimal averageUnitCost; // Weighted average cost
    
    @DecimalMin(value = "0.0", message = "Last purchase price cannot be negative")
    private BigDecimal lastPurchasePrice;
    
    @DecimalMin(value = "0.0", message = "Standard cost cannot be negative")
    private BigDecimal standardCost;
    
    @DecimalMin(value = "0.0", message = "Current stock value cannot be negative")
    private BigDecimal currentStockValue; // Current Stock * Average Unit Cost
    
    private String valuationMethod; // FIFO, LIFO, Weighted Average, Standard
    
    // Transaction Dates
    private LocalDateTime lastReceiptDate;
    private LocalDateTime lastIssueDate;
    private LocalDateTime lastMovementDate;
    private LocalDateTime lastStockCountDate;
    
    // Storage Information
    private String primaryStorageLocation;
    private String rackNumber;
    private String binNumber;
    private String qrCode;
    private String barcodes; // JSON array
    
    // Batch and Serial Tracking
    private Boolean isBatchTracked;
    private Boolean isSerialTracked;
    private String activeBatches; // JSON array of active batch details
    private String activeSerialNumbers; // JSON array
    
    // Aging Analysis
    @DecimalMin(value = "0.0", message = "Stock age days cannot be negative")
    private BigDecimal averageStockAgeDays;
    
    @DecimalMin(value = "0.0", message = "Slow moving stock cannot be negative")
    private BigDecimal slowMovingStock; // Stock not moved in X days
    
    @DecimalMin(value = "0.0", message = "Dead stock cannot be negative")
    private BigDecimal deadStock; // Stock not moved in XX days
    
    @Min(value = 0, message = "Days since last movement cannot be negative")
    private Integer daysSinceLastMovement;
    
    // Movement Statistics
    @DecimalMin(value = "0.0", message = "Monthly consumption cannot be negative")
    private BigDecimal monthlyConsumption; // Average monthly usage
    
    @DecimalMin(value = "0.0", message = "Yearly consumption cannot be negative")
    private BigDecimal yearlyConsumption;
    
    @Min(value = 0, message = "Total receipts cannot be negative")
    private Integer totalReceiptsLast12Months;
    
    @Min(value = 0, message = "Total issues cannot be negative")
    private Integer totalIssuesLast12Months;
    
    @DecimalMin(value = "0.0", message = "Turnover ratio cannot be negative")
    private BigDecimal inventoryTurnoverRatio;
    
    // Stock Status Indicators
    private Boolean isLowStock; // Below minimum level
    private Boolean isOutOfStock; // Zero available stock
    private Boolean isOverStock; // Above maximum level
    private Boolean isSlowMoving;
    private Boolean isDeadStock;
    private Boolean hasNegativeStock; // System error indicator
    
    // Quality and Condition
    @DecimalMin(value = "0.0", message = "Expired stock cannot be negative")
    private BigDecimal expiredStock;
    
    @DecimalMin(value = "0.0", message = "Near expiry stock cannot be negative")
    private BigDecimal nearExpiryStock; // Within X days of expiry
    
    @DecimalMin(value = "0.0", message = "Damaged stock cannot be negative")
    private BigDecimal damagedStock;
    
    private LocalDate earliestExpiryDate;
    private LocalDate latestExpiryDate;
    
    // Reservation and Allocation
    private String reservationDetails; // JSON array of reservations
    private String allocationDetails; // JSON array of allocations
    
    @DecimalMin(value = "0.0", message = "Allocated to projects cannot be negative")
    private BigDecimal allocatedToProjects;
    
    @DecimalMin(value = "0.0", message = "Allocated to indents cannot be negative")
    private BigDecimal allocatedToIndents;
    
    // Cycle Count Information
    private LocalDate lastCycleCountDate;
    private String cycleCountFrequency; // Daily, Weekly, Monthly, Quarterly
    private LocalDate nextCycleCountDue;
    
    @DecimalMin(value = "0.0", message = "Physical count variance cannot be negative")
    private BigDecimal lastPhysicalCountVariance;
    
    private String countAccuracy; // A, B, C classification
    
    // Vendor Information
    private String preferredVendorId;
    private String preferredVendorName;
    private String alternateVendors; // JSON array
    
    @Min(value = 0, message = "Lead time cannot be negative")
    private Integer averageLeadTimeDays;
    
    // Project Allocation
    private String projectNodeId;
    private String projectNodeName;
    private String projectAllocationDetails; // JSON array
    
    // Additional Information
    private String inventoryClassification; // A, B, C (ABC analysis)
    private String movementClassification; // Fast, Medium, Slow, Dead
    private String criticalityLevel; // Critical, Important, Normal
    
    private Boolean requiresSpecialStorage;
    private String storageConditions;
    private Boolean isHazardous;
    private Boolean isPerishable;
    
    private String inventoryNotes;
    private String lastAuditNotes;
    
    // Computed Fields - Alerts and Notifications
    private Boolean requiresReorder;
    private Boolean requiresStockCount;
    private Boolean hasDiscrepancy;
    private Boolean requiresAttention;
    private Boolean hasExpiringSoon;

    // Getters and Setters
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

    public String getItemCategoryPath() {
        return itemCategoryPath;
    }

    public void setItemCategoryPath(String itemCategoryPath) {
        this.itemCategoryPath = itemCategoryPath;
    }

    public BigDecimal getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(BigDecimal currentStock) {
        this.currentStock = currentStock;
    }

    public BigDecimal getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(BigDecimal availableStock) {
        this.availableStock = availableStock;
    }

    public BigDecimal getReservedStock() {
        return reservedStock;
    }

    public void setReservedStock(BigDecimal reservedStock) {
        this.reservedStock = reservedStock;
    }

    public BigDecimal getQuarantinedStock() {
        return quarantinedStock;
    }

    public void setQuarantinedStock(BigDecimal quarantinedStock) {
        this.quarantinedStock = quarantinedStock;
    }

    public BigDecimal getInTransitStock() {
        return inTransitStock;
    }

    public void setInTransitStock(BigDecimal inTransitStock) {
        this.inTransitStock = inTransitStock;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(BigDecimal minimumStock) {
        this.minimumStock = minimumStock;
    }

    public BigDecimal getMaximumStock() {
        return maximumStock;
    }

    public void setMaximumStock(BigDecimal maximumStock) {
        this.maximumStock = maximumStock;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public BigDecimal getSafetyStock() {
        return safetyStock;
    }

    public void setSafetyStock(BigDecimal safetyStock) {
        this.safetyStock = safetyStock;
    }

    public BigDecimal getEconomicOrderQuantity() {
        return economicOrderQuantity;
    }

    public void setEconomicOrderQuantity(BigDecimal economicOrderQuantity) {
        this.economicOrderQuantity = economicOrderQuantity;
    }

    public BigDecimal getAverageUnitCost() {
        return averageUnitCost;
    }

    public void setAverageUnitCost(BigDecimal averageUnitCost) {
        this.averageUnitCost = averageUnitCost;
    }

    public BigDecimal getLastPurchasePrice() {
        return lastPurchasePrice;
    }

    public void setLastPurchasePrice(BigDecimal lastPurchasePrice) {
        this.lastPurchasePrice = lastPurchasePrice;
    }

    public BigDecimal getStandardCost() {
        return standardCost;
    }

    public void setStandardCost(BigDecimal standardCost) {
        this.standardCost = standardCost;
    }

    public BigDecimal getCurrentStockValue() {
        return currentStockValue;
    }

    public void setCurrentStockValue(BigDecimal currentStockValue) {
        this.currentStockValue = currentStockValue;
    }

    public String getValuationMethod() {
        return valuationMethod;
    }

    public void setValuationMethod(String valuationMethod) {
        this.valuationMethod = valuationMethod;
    }

    public LocalDateTime getLastReceiptDate() {
        return lastReceiptDate;
    }

    public void setLastReceiptDate(LocalDateTime lastReceiptDate) {
        this.lastReceiptDate = lastReceiptDate;
    }

    public LocalDateTime getLastIssueDate() {
        return lastIssueDate;
    }

    public void setLastIssueDate(LocalDateTime lastIssueDate) {
        this.lastIssueDate = lastIssueDate;
    }

    public LocalDateTime getLastMovementDate() {
        return lastMovementDate;
    }

    public void setLastMovementDate(LocalDateTime lastMovementDate) {
        this.lastMovementDate = lastMovementDate;
    }

    public LocalDateTime getLastStockCountDate() {
        return lastStockCountDate;
    }

    public void setLastStockCountDate(LocalDateTime lastStockCountDate) {
        this.lastStockCountDate = lastStockCountDate;
    }

    public String getPrimaryStorageLocation() {
        return primaryStorageLocation;
    }

    public void setPrimaryStorageLocation(String primaryStorageLocation) {
        this.primaryStorageLocation = primaryStorageLocation;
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

    public String getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(String barcodes) {
        this.barcodes = barcodes;
    }

    public Boolean getIsBatchTracked() {
        return isBatchTracked;
    }

    public void setIsBatchTracked(Boolean isBatchTracked) {
        this.isBatchTracked = isBatchTracked;
    }

    public Boolean getIsSerialTracked() {
        return isSerialTracked;
    }

    public void setIsSerialTracked(Boolean isSerialTracked) {
        this.isSerialTracked = isSerialTracked;
    }

    public String getActiveBatches() {
        return activeBatches;
    }

    public void setActiveBatches(String activeBatches) {
        this.activeBatches = activeBatches;
    }

    public String getActiveSerialNumbers() {
        return activeSerialNumbers;
    }

    public void setActiveSerialNumbers(String activeSerialNumbers) {
        this.activeSerialNumbers = activeSerialNumbers;
    }

    public BigDecimal getAverageStockAgeDays() {
        return averageStockAgeDays;
    }

    public void setAverageStockAgeDays(BigDecimal averageStockAgeDays) {
        this.averageStockAgeDays = averageStockAgeDays;
    }

    public BigDecimal getSlowMovingStock() {
        return slowMovingStock;
    }

    public void setSlowMovingStock(BigDecimal slowMovingStock) {
        this.slowMovingStock = slowMovingStock;
    }

    public BigDecimal getDeadStock() {
        return deadStock;
    }

    public void setDeadStock(BigDecimal deadStock) {
        this.deadStock = deadStock;
    }

    public Integer getDaysSinceLastMovement() {
        return daysSinceLastMovement;
    }

    public void setDaysSinceLastMovement(Integer daysSinceLastMovement) {
        this.daysSinceLastMovement = daysSinceLastMovement;
    }

    public BigDecimal getMonthlyConsumption() {
        return monthlyConsumption;
    }

    public void setMonthlyConsumption(BigDecimal monthlyConsumption) {
        this.monthlyConsumption = monthlyConsumption;
    }

    public BigDecimal getYearlyConsumption() {
        return yearlyConsumption;
    }

    public void setYearlyConsumption(BigDecimal yearlyConsumption) {
        this.yearlyConsumption = yearlyConsumption;
    }

    public Integer getTotalReceiptsLast12Months() {
        return totalReceiptsLast12Months;
    }

    public void setTotalReceiptsLast12Months(Integer totalReceiptsLast12Months) {
        this.totalReceiptsLast12Months = totalReceiptsLast12Months;
    }

    public Integer getTotalIssuesLast12Months() {
        return totalIssuesLast12Months;
    }

    public void setTotalIssuesLast12Months(Integer totalIssuesLast12Months) {
        this.totalIssuesLast12Months = totalIssuesLast12Months;
    }

    public BigDecimal getInventoryTurnoverRatio() {
        return inventoryTurnoverRatio;
    }

    public void setInventoryTurnoverRatio(BigDecimal inventoryTurnoverRatio) {
        this.inventoryTurnoverRatio = inventoryTurnoverRatio;
    }

    public Boolean getIsLowStock() {
        return isLowStock;
    }

    public void setIsLowStock(Boolean isLowStock) {
        this.isLowStock = isLowStock;
    }

    public Boolean getIsOutOfStock() {
        return isOutOfStock;
    }

    public void setIsOutOfStock(Boolean isOutOfStock) {
        this.isOutOfStock = isOutOfStock;
    }

    public Boolean getIsOverStock() {
        return isOverStock;
    }

    public void setIsOverStock(Boolean isOverStock) {
        this.isOverStock = isOverStock;
    }

    public Boolean getIsSlowMoving() {
        return isSlowMoving;
    }

    public void setIsSlowMoving(Boolean isSlowMoving) {
        this.isSlowMoving = isSlowMoving;
    }

    public Boolean getIsDeadStock() {
        return isDeadStock;
    }

    public void setIsDeadStock(Boolean isDeadStock) {
        this.isDeadStock = isDeadStock;
    }

    public Boolean getHasNegativeStock() {
        return hasNegativeStock;
    }

    public void setHasNegativeStock(Boolean hasNegativeStock) {
        this.hasNegativeStock = hasNegativeStock;
    }

    public BigDecimal getExpiredStock() {
        return expiredStock;
    }

    public void setExpiredStock(BigDecimal expiredStock) {
        this.expiredStock = expiredStock;
    }

    public BigDecimal getNearExpiryStock() {
        return nearExpiryStock;
    }

    public void setNearExpiryStock(BigDecimal nearExpiryStock) {
        this.nearExpiryStock = nearExpiryStock;
    }

    public BigDecimal getDamagedStock() {
        return damagedStock;
    }

    public void setDamagedStock(BigDecimal damagedStock) {
        this.damagedStock = damagedStock;
    }

    public LocalDate getEarliestExpiryDate() {
        return earliestExpiryDate;
    }

    public void setEarliestExpiryDate(LocalDate earliestExpiryDate) {
        this.earliestExpiryDate = earliestExpiryDate;
    }

    public LocalDate getLatestExpiryDate() {
        return latestExpiryDate;
    }

    public void setLatestExpiryDate(LocalDate latestExpiryDate) {
        this.latestExpiryDate = latestExpiryDate;
    }

    public String getReservationDetails() {
        return reservationDetails;
    }

    public void setReservationDetails(String reservationDetails) {
        this.reservationDetails = reservationDetails;
    }

    public String getAllocationDetails() {
        return allocationDetails;
    }

    public void setAllocationDetails(String allocationDetails) {
        this.allocationDetails = allocationDetails;
    }

    public BigDecimal getAllocatedToProjects() {
        return allocatedToProjects;
    }

    public void setAllocatedToProjects(BigDecimal allocatedToProjects) {
        this.allocatedToProjects = allocatedToProjects;
    }

    public BigDecimal getAllocatedToIndents() {
        return allocatedToIndents;
    }

    public void setAllocatedToIndents(BigDecimal allocatedToIndents) {
        this.allocatedToIndents = allocatedToIndents;
    }

    public LocalDate getLastCycleCountDate() {
        return lastCycleCountDate;
    }

    public void setLastCycleCountDate(LocalDate lastCycleCountDate) {
        this.lastCycleCountDate = lastCycleCountDate;
    }

    public String getCycleCountFrequency() {
        return cycleCountFrequency;
    }

    public void setCycleCountFrequency(String cycleCountFrequency) {
        this.cycleCountFrequency = cycleCountFrequency;
    }

    public LocalDate getNextCycleCountDue() {
        return nextCycleCountDue;
    }

    public void setNextCycleCountDue(LocalDate nextCycleCountDue) {
        this.nextCycleCountDue = nextCycleCountDue;
    }

    public BigDecimal getLastPhysicalCountVariance() {
        return lastPhysicalCountVariance;
    }

    public void setLastPhysicalCountVariance(BigDecimal lastPhysicalCountVariance) {
        this.lastPhysicalCountVariance = lastPhysicalCountVariance;
    }

    public String getCountAccuracy() {
        return countAccuracy;
    }

    public void setCountAccuracy(String countAccuracy) {
        this.countAccuracy = countAccuracy;
    }

    public String getPreferredVendorId() {
        return preferredVendorId;
    }

    public void setPreferredVendorId(String preferredVendorId) {
        this.preferredVendorId = preferredVendorId;
    }

    public String getPreferredVendorName() {
        return preferredVendorName;
    }

    public void setPreferredVendorName(String preferredVendorName) {
        this.preferredVendorName = preferredVendorName;
    }

    public String getAlternateVendors() {
        return alternateVendors;
    }

    public void setAlternateVendors(String alternateVendors) {
        this.alternateVendors = alternateVendors;
    }

    public Integer getAverageLeadTimeDays() {
        return averageLeadTimeDays;
    }

    public void setAverageLeadTimeDays(Integer averageLeadTimeDays) {
        this.averageLeadTimeDays = averageLeadTimeDays;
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

    public String getProjectAllocationDetails() {
        return projectAllocationDetails;
    }

    public void setProjectAllocationDetails(String projectAllocationDetails) {
        this.projectAllocationDetails = projectAllocationDetails;
    }

    public String getInventoryClassification() {
        return inventoryClassification;
    }

    public void setInventoryClassification(String inventoryClassification) {
        this.inventoryClassification = inventoryClassification;
    }

    public String getMovementClassification() {
        return movementClassification;
    }

    public void setMovementClassification(String movementClassification) {
        this.movementClassification = movementClassification;
    }

    public String getCriticalityLevel() {
        return criticalityLevel;
    }

    public void setCriticalityLevel(String criticalityLevel) {
        this.criticalityLevel = criticalityLevel;
    }

    public Boolean getRequiresSpecialStorage() {
        return requiresSpecialStorage;
    }

    public void setRequiresSpecialStorage(Boolean requiresSpecialStorage) {
        this.requiresSpecialStorage = requiresSpecialStorage;
    }

    public String getStorageConditions() {
        return storageConditions;
    }

    public void setStorageConditions(String storageConditions) {
        this.storageConditions = storageConditions;
    }

    public Boolean getIsHazardous() {
        return isHazardous;
    }

    public void setIsHazardous(Boolean isHazardous) {
        this.isHazardous = isHazardous;
    }

    public Boolean getIsPerishable() {
        return isPerishable;
    }

    public void setIsPerishable(Boolean isPerishable) {
        this.isPerishable = isPerishable;
    }

    public String getInventoryNotes() {
        return inventoryNotes;
    }

    public void setInventoryNotes(String inventoryNotes) {
        this.inventoryNotes = inventoryNotes;
    }

    public String getLastAuditNotes() {
        return lastAuditNotes;
    }

    public void setLastAuditNotes(String lastAuditNotes) {
        this.lastAuditNotes = lastAuditNotes;
    }

    public Boolean getRequiresReorder() {
        return requiresReorder;
    }

    public void setRequiresReorder(Boolean requiresReorder) {
        this.requiresReorder = requiresReorder;
    }

    public Boolean getRequiresStockCount() {
        return requiresStockCount;
    }

    public void setRequiresStockCount(Boolean requiresStockCount) {
        this.requiresStockCount = requiresStockCount;
    }

    public Boolean getHasDiscrepancy() {
        return hasDiscrepancy;
    }

    public void setHasDiscrepancy(Boolean hasDiscrepancy) {
        this.hasDiscrepancy = hasDiscrepancy;
    }

    public Boolean getRequiresAttention() {
        return requiresAttention;
    }

    public void setRequiresAttention(Boolean requiresAttention) {
        this.requiresAttention = requiresAttention;
    }

    public Boolean getHasExpiringSoon() {
        return hasExpiringSoon;
    }

    public void setHasExpiringSoon(Boolean hasExpiringSoon) {
        this.hasExpiringSoon = hasExpiringSoon;
    }
}