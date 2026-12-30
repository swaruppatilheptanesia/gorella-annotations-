package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class POItemDTO extends BaseDTO {
    
    private String purchaseOrderId;
    private String poNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Source Information
    private String rfqItemId;
    private String quotationItemId;
    private String itemMasterId;
    
    // Item Information
    @Size(max = 50, message = "Item code must not exceed 50 characters")
    private String itemCode;
    
    @NotBlank(message = "Item description is required")
    private String itemDescription;
    
    private String itemSpecifications;
    private String technicalSpecifications;
    
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;
    
    @Size(max = 50, message = "Model must not exceed 50 characters")
    private String model;
    
    @Size(max = 100, message = "Manufacturer must not exceed 100 characters")
    private String manufacturer;
    
    @Size(max = 50, message = "Part number must not exceed 50 characters")
    private String partNumber;
    
    @Size(max = 100, message = "Country of origin must not exceed 100 characters")
    private String countryOfOrigin;
    
    // Quantity and Unit
    @NotNull(message = "Ordered quantity is required")
    @DecimalMin(value = "0.001", message = "Ordered quantity must be greater than 0")
    private BigDecimal orderedQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @DecimalMin(value = "0.0", message = "Received quantity cannot be negative")
    private BigDecimal quantityReceived;
    
    @DecimalMin(value = "0.0", message = "Pending quantity cannot be negative")
    private BigDecimal quantityPending;
    
    @DecimalMin(value = "0.0", message = "Returned quantity cannot be negative")
    private BigDecimal quantityReturned;
    
    @DecimalMin(value = "0.0", message = "Accepted quantity cannot be negative")
    private BigDecimal quantityAccepted;
    
    @DecimalMin(value = "0.0", message = "Rejected quantity cannot be negative")
    private BigDecimal quantityRejected;
    
    // Pricing
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    private BigDecimal unitPrice;
    
    @DecimalMin(value = "0.0", message = "Basic amount cannot be negative")
    private BigDecimal basicAmount;
    
    @DecimalMin(value = "0.0", message = "Discount percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Discount percentage cannot exceed 100")
    private BigDecimal discountPercentage;
    
    @DecimalMin(value = "0.0", message = "Discount amount cannot be negative")
    private BigDecimal discountAmount;
    
    @DecimalMin(value = "0.0", message = "Net amount cannot be negative")
    private BigDecimal netAmount;
    
    // Tax Information
    @Size(max = 10, message = "HSN code must not exceed 10 characters")
    private String hsnCode;
    
    @DecimalMin(value = "0.0", message = "Tax percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Tax percentage cannot exceed 100")
    private BigDecimal taxPercentage;
    
    @DecimalMin(value = "0.0", message = "Tax amount cannot be negative")
    private BigDecimal taxAmount;
    
    @DecimalMin(value = "0.0", message = "Total amount cannot be negative")
    private BigDecimal totalAmount;
    
    // Delivery Information
    @NotNull(message = "Expected delivery date is required")
    private LocalDate expectedDeliveryDate;
    
    private LocalDate actualDeliveryDate;
    private LocalDate lastDeliveryDate;
    
    @Size(max = 20, message = "Delivery status must not exceed 20 characters")
    private String deliveryStatus; // Pending, Partial, Completed, Overdue, Cancelled
    
    private String deliveryLocation;
    private String deliveryInstructions;
    
    // Quality Requirements
    private String qualityRequirements;
    private Boolean testingRequired;
    private String testingRequirements;
    private Boolean sampleRequired;
    
    @DecimalMin(value = "0.0", message = "Sample quantity cannot be negative")
    private BigDecimal sampleQuantity;
    
    private String warrantyPeriod;
    private String complianceCertificates;
    
    // Batch and Serial Tracking
    private String batchNumber;
    private String serialNumbers; // JSON array for multiple serial numbers
    private String lotNumber;
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;
    
    // Storage Information
    private String storageLocation;
    private String storageInstructions;
    private String handlingInstructions;
    
    // Progress and Status
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    private Boolean isFullyDelivered;
    private Boolean isPartiallyDelivered;
    private Boolean hasQualityIssues;
    private Boolean requiresInspection;
    
    // Amendment Information
    private Boolean isAmended;
    private String amendmentReason;
    private Integer amendmentNumber;
    
    @DecimalMin(value = "0.0", message = "Original quantity cannot be negative")
    private BigDecimal originalQuantity;
    
    @DecimalMin(value = "0.0", message = "Original unit price cannot be negative")
    private BigDecimal originalUnitPrice;
    
    // Additional Information
    private String packagingRequirements;
    private String transportationInstructions;
    private String specialInstructions;
    private String itemRemarks;
    private String vendorRemarks;
    
    // Computed Fields
    private Boolean isOverdue;
    private Integer daysToDelivery;
    private Integer daysOverdue;
    
    @DecimalMin(value = "0.0", message = "Delivery percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Delivery percentage cannot exceed 100")
    private BigDecimal deliveryPercentage;
    
    private Boolean requiresFollowUp;
    private Boolean hasDeviations;
    
    // Related Counts
    private Integer grnCount; // Number of GRNs created for this item
    private Integer returnCount; // Number of returns for this item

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

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getRfqItemId() {
        return rfqItemId;
    }

    public void setRfqItemId(String rfqItemId) {
        this.rfqItemId = rfqItemId;
    }

    public String getQuotationItemId() {
        return quotationItemId;
    }

    public void setQuotationItemId(String quotationItemId) {
        this.quotationItemId = quotationItemId;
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

    public String getTechnicalSpecifications() {
        return technicalSpecifications;
    }

    public void setTechnicalSpecifications(String technicalSpecifications) {
        this.technicalSpecifications = technicalSpecifications;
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

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    public BigDecimal getOrderedQuantity() {
        return orderedQuantity;
    }

    public void setOrderedQuantity(BigDecimal orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(BigDecimal quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public BigDecimal getQuantityPending() {
        return quantityPending;
    }

    public void setQuantityPending(BigDecimal quantityPending) {
        this.quantityPending = quantityPending;
    }

    public BigDecimal getQuantityReturned() {
        return quantityReturned;
    }

    public void setQuantityReturned(BigDecimal quantityReturned) {
        this.quantityReturned = quantityReturned;
    }

    public BigDecimal getQuantityAccepted() {
        return quantityAccepted;
    }

    public void setQuantityAccepted(BigDecimal quantityAccepted) {
        this.quantityAccepted = quantityAccepted;
    }

    public BigDecimal getQuantityRejected() {
        return quantityRejected;
    }

    public void setQuantityRejected(BigDecimal quantityRejected) {
        this.quantityRejected = quantityRejected;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getBasicAmount() {
        return basicAmount;
    }

    public void setBasicAmount(BigDecimal basicAmount) {
        this.basicAmount = basicAmount;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getHsnCode() {
        return hsnCode;
    }

    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }

    public BigDecimal getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(BigDecimal taxPercentage) {
        this.taxPercentage = taxPercentage;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public LocalDate getActualDeliveryDate() {
        return actualDeliveryDate;
    }

    public void setActualDeliveryDate(LocalDate actualDeliveryDate) {
        this.actualDeliveryDate = actualDeliveryDate;
    }

    public LocalDate getLastDeliveryDate() {
        return lastDeliveryDate;
    }

    public void setLastDeliveryDate(LocalDate lastDeliveryDate) {
        this.lastDeliveryDate = lastDeliveryDate;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }

    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getQualityRequirements() {
        return qualityRequirements;
    }

    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
    }

    public Boolean getTestingRequired() {
        return testingRequired;
    }

    public void setTestingRequired(Boolean testingRequired) {
        this.testingRequired = testingRequired;
    }

    public String getTestingRequirements() {
        return testingRequirements;
    }

    public void setTestingRequirements(String testingRequirements) {
        this.testingRequirements = testingRequirements;
    }

    public Boolean getSampleRequired() {
        return sampleRequired;
    }

    public void setSampleRequired(Boolean sampleRequired) {
        this.sampleRequired = sampleRequired;
    }

    public BigDecimal getSampleQuantity() {
        return sampleQuantity;
    }

    public void setSampleQuantity(BigDecimal sampleQuantity) {
        this.sampleQuantity = sampleQuantity;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getComplianceCertificates() {
        return complianceCertificates;
    }

    public void setComplianceCertificates(String complianceCertificates) {
        this.complianceCertificates = complianceCertificates;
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

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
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

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public String getStorageInstructions() {
        return storageInstructions;
    }

    public void setStorageInstructions(String storageInstructions) {
        this.storageInstructions = storageInstructions;
    }

    public String getHandlingInstructions() {
        return handlingInstructions;
    }

    public void setHandlingInstructions(String handlingInstructions) {
        this.handlingInstructions = handlingInstructions;
    }

    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public Boolean getIsFullyDelivered() {
        return isFullyDelivered;
    }

    public void setIsFullyDelivered(Boolean isFullyDelivered) {
        this.isFullyDelivered = isFullyDelivered;
    }

    public Boolean getIsPartiallyDelivered() {
        return isPartiallyDelivered;
    }

    public void setIsPartiallyDelivered(Boolean isPartiallyDelivered) {
        this.isPartiallyDelivered = isPartiallyDelivered;
    }

    public Boolean getHasQualityIssues() {
        return hasQualityIssues;
    }

    public void setHasQualityIssues(Boolean hasQualityIssues) {
        this.hasQualityIssues = hasQualityIssues;
    }

    public Boolean getRequiresInspection() {
        return requiresInspection;
    }

    public void setRequiresInspection(Boolean requiresInspection) {
        this.requiresInspection = requiresInspection;
    }

    public Boolean getIsAmended() {
        return isAmended;
    }

    public void setIsAmended(Boolean isAmended) {
        this.isAmended = isAmended;
    }

    public String getAmendmentReason() {
        return amendmentReason;
    }

    public void setAmendmentReason(String amendmentReason) {
        this.amendmentReason = amendmentReason;
    }

    public Integer getAmendmentNumber() {
        return amendmentNumber;
    }

    public void setAmendmentNumber(Integer amendmentNumber) {
        this.amendmentNumber = amendmentNumber;
    }

    public BigDecimal getOriginalQuantity() {
        return originalQuantity;
    }

    public void setOriginalQuantity(BigDecimal originalQuantity) {
        this.originalQuantity = originalQuantity;
    }

    public BigDecimal getOriginalUnitPrice() {
        return originalUnitPrice;
    }

    public void setOriginalUnitPrice(BigDecimal originalUnitPrice) {
        this.originalUnitPrice = originalUnitPrice;
    }

    public String getPackagingRequirements() {
        return packagingRequirements;
    }

    public void setPackagingRequirements(String packagingRequirements) {
        this.packagingRequirements = packagingRequirements;
    }

    public String getTransportationInstructions() {
        return transportationInstructions;
    }

    public void setTransportationInstructions(String transportationInstructions) {
        this.transportationInstructions = transportationInstructions;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getItemRemarks() {
        return itemRemarks;
    }

    public void setItemRemarks(String itemRemarks) {
        this.itemRemarks = itemRemarks;
    }

    public String getVendorRemarks() {
        return vendorRemarks;
    }

    public void setVendorRemarks(String vendorRemarks) {
        this.vendorRemarks = vendorRemarks;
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

    public BigDecimal getDeliveryPercentage() {
        return deliveryPercentage;
    }

    public void setDeliveryPercentage(BigDecimal deliveryPercentage) {
        this.deliveryPercentage = deliveryPercentage;
    }

    public Boolean getRequiresFollowUp() {
        return requiresFollowUp;
    }

    public void setRequiresFollowUp(Boolean requiresFollowUp) {
        this.requiresFollowUp = requiresFollowUp;
    }

    public Boolean getHasDeviations() {
        return hasDeviations;
    }

    public void setHasDeviations(Boolean hasDeviations) {
        this.hasDeviations = hasDeviations;
    }

    public Integer getGrnCount() {
        return grnCount;
    }

    public void setGrnCount(Integer grnCount) {
        this.grnCount = grnCount;
    }

    public Integer getReturnCount() {
        return returnCount;
    }

    public void setReturnCount(Integer returnCount) {
        this.returnCount = returnCount;
    }
}