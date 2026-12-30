package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuotationItemDTO extends BaseDTO {
    
    private String quotationId;
    private String quotationNumber;
    
    @NotNull(message = "Line number is required")
    @Min(value = 1, message = "Line number must be at least 1")
    private Integer lineNumber;
    
    // Source Information
    private String rfqItemId;
    private String rfqNumber;
    private String indentItemId;
    private String indentNumber;
    
    // Item Information
    private String itemMasterId;
    private String itemCode;
    private String itemName;
    private String itemCategoryId;
    private String itemCategoryName;
    
    @Size(max = 200, message = "Custom item name must not exceed 200 characters")
    private String customItemName;
    
    private String customItemDescription;
    private String itemDescription;
    private String itemSpecifications;
    private String technicalSpecifications;
    
    // Quantity and Unit
    @NotNull(message = "Quoted quantity is required")
    @DecimalMin(value = "0.001", message = "Quoted quantity must be greater than 0")
    private BigDecimal quotedQuantity;
    
    @NotBlank(message = "Unit is required")
    @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    // Pricing
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    private BigDecimal unitPrice;
    
    @DecimalMin(value = "0.0", message = "Basic amount cannot be negative")
    private BigDecimal basicAmount; // Quantity * Unit Price
    
    @DecimalMin(value = "0.0", message = "Discount percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Discount percentage cannot exceed 100")
    private BigDecimal discountPercentage;
    
    @DecimalMin(value = "0.0", message = "Discount amount cannot be negative")
    private BigDecimal discountAmount;
    
    @DecimalMin(value = "0.0", message = "Net amount cannot be negative")
    private BigDecimal netAmount; // Basic Amount - Discount
    
    // Tax Information
    @Size(max = 10, message = "HSN code must not exceed 10 characters")
    private String hsnCode;
    
    @DecimalMin(value = "0.0", message = "Tax percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Tax percentage cannot exceed 100")
    private BigDecimal taxPercentage;
    
    @DecimalMin(value = "0.0", message = "Tax amount cannot be negative")
    private BigDecimal taxAmount;
    
    @DecimalMin(value = "0.0", message = "Total amount cannot be negative")
    private BigDecimal totalAmount; // Net Amount + Tax
    
    // Brand and Model
    @Size(max = 100, message = "Brand must not exceed 100 characters")
    private String brand;
    
    @Size(max = 50, message = "Model must not exceed 50 characters")
    private String model;
    
    @Size(max = 100, message = "Manufacturer must not exceed 100 characters")
    private String manufacturer;
    
    @Size(max = 100, message = "Country of origin must not exceed 100 characters")
    private String countryOfOrigin;
    
    // Delivery and Timeline
    @NotNull(message = "Promised delivery date is required")
    private LocalDate promisedDeliveryDate;
    
    @Min(value = 0, message = "Delivery lead time cannot be negative")
    private Integer deliveryLeadTimeDays;
    
    private String deliveryTerms;
    private String deliveryRemarks;
    
    // Warranty and Service
    @Size(max = 50, message = "Warranty period must not exceed 50 characters")
    private String warrantyPeriod;
    
    private String warrantyTerms;
    private String serviceSupport;
    private String afterSalesService;
    
    // Technical Compliance
    private Boolean meetsTechnicalSpecs;
    private String technicalDeviations;
    private String complianceNotes;
    
    private Boolean hasComplianceCertificates;
    private String complianceCertificates; // JSON array
    
    private Boolean testCertificateRequired;
    private String testCertificateDetails;
    
    // Sample Information
    private Boolean sampleRequired;
    private String sampleStatus; // NotSubmitted, Submitted, Approved, Rejected
    
    @DecimalMin(value = "0.0", message = "Sample quantity cannot be negative")
    private BigDecimal sampleQuantity;
    
    private String sampleRemarks;
    
    // Evaluation Scores
    @DecimalMin(value = "0.0", message = "Technical score cannot be negative")
    @DecimalMax(value = "100.0", message = "Technical score cannot exceed 100")
    private BigDecimal technicalScore;
    
    @DecimalMin(value = "0.0", message = "Commercial score cannot be negative")
    @DecimalMax(value = "100.0", message = "Commercial score cannot exceed 100")
    private BigDecimal commercialScore;
    
    @DecimalMin(value = "0.0", message = "Delivery score cannot be negative")
    @DecimalMax(value = "100.0", message = "Delivery score cannot exceed 100")
    private BigDecimal deliveryScore;
    
    @DecimalMin(value = "0.0", message = "Overall score cannot be negative")
    @DecimalMax(value = "100.0", message = "Overall score cannot exceed 100")
    private BigDecimal overallScore;
    
    // Status and Selection
    private String evaluationStatus; // Pending, InProgress, Completed, Rejected
    private Boolean isSelected;
    private Boolean isRejected;
    private String selectionReason;
    private String rejectionReason;
    
    // Additional Information
    private String packagingDetails;
    private String transportationDetails;
    private String specialInstructions;
    private String itemRemarks;
    private String vendorRemarks;
    
    // Computed Fields
    private Boolean isCompetitivePricing; // Within competitive range
    private Integer priceRank; // 1 = lowest price for this item
    private Boolean hasDeviations;
    private Boolean requiresNegotiation;
    private Boolean isCompliant;

    // Getters and Setters
    public String getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(String quotationId) {
        this.quotationId = quotationId;
    }

    public String getQuotationNumber() {
        return quotationNumber;
    }

    public void setQuotationNumber(String quotationNumber) {
        this.quotationNumber = quotationNumber;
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

    public String getRfqNumber() {
        return rfqNumber;
    }

    public void setRfqNumber(String rfqNumber) {
        this.rfqNumber = rfqNumber;
    }

    public String getIndentItemId() {
        return indentItemId;
    }

    public void setIndentItemId(String indentItemId) {
        this.indentItemId = indentItemId;
    }

    public String getIndentNumber() {
        return indentNumber;
    }

    public void setIndentNumber(String indentNumber) {
        this.indentNumber = indentNumber;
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

    public String getCustomItemName() {
        return customItemName;
    }

    public void setCustomItemName(String customItemName) {
        this.customItemName = customItemName;
    }

    public String getCustomItemDescription() {
        return customItemDescription;
    }

    public void setCustomItemDescription(String customItemDescription) {
        this.customItemDescription = customItemDescription;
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

    public BigDecimal getQuotedQuantity() {
        return quotedQuantity;
    }

    public void setQuotedQuantity(BigDecimal quotedQuantity) {
        this.quotedQuantity = quotedQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    public LocalDate getPromisedDeliveryDate() {
        return promisedDeliveryDate;
    }

    public void setPromisedDeliveryDate(LocalDate promisedDeliveryDate) {
        this.promisedDeliveryDate = promisedDeliveryDate;
    }

    public Integer getDeliveryLeadTimeDays() {
        return deliveryLeadTimeDays;
    }

    public void setDeliveryLeadTimeDays(Integer deliveryLeadTimeDays) {
        this.deliveryLeadTimeDays = deliveryLeadTimeDays;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public String getDeliveryRemarks() {
        return deliveryRemarks;
    }

    public void setDeliveryRemarks(String deliveryRemarks) {
        this.deliveryRemarks = deliveryRemarks;
    }

    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }

    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }

    public String getWarrantyTerms() {
        return warrantyTerms;
    }

    public void setWarrantyTerms(String warrantyTerms) {
        this.warrantyTerms = warrantyTerms;
    }

    public String getServiceSupport() {
        return serviceSupport;
    }

    public void setServiceSupport(String serviceSupport) {
        this.serviceSupport = serviceSupport;
    }

    public String getAfterSalesService() {
        return afterSalesService;
    }

    public void setAfterSalesService(String afterSalesService) {
        this.afterSalesService = afterSalesService;
    }

    public Boolean getMeetsTechnicalSpecs() {
        return meetsTechnicalSpecs;
    }

    public void setMeetsTechnicalSpecs(Boolean meetsTechnicalSpecs) {
        this.meetsTechnicalSpecs = meetsTechnicalSpecs;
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

    public Boolean getHasComplianceCertificates() {
        return hasComplianceCertificates;
    }

    public void setHasComplianceCertificates(Boolean hasComplianceCertificates) {
        this.hasComplianceCertificates = hasComplianceCertificates;
    }

    public String getComplianceCertificates() {
        return complianceCertificates;
    }

    public void setComplianceCertificates(String complianceCertificates) {
        this.complianceCertificates = complianceCertificates;
    }

    public Boolean getTestCertificateRequired() {
        return testCertificateRequired;
    }

    public void setTestCertificateRequired(Boolean testCertificateRequired) {
        this.testCertificateRequired = testCertificateRequired;
    }

    public String getTestCertificateDetails() {
        return testCertificateDetails;
    }

    public void setTestCertificateDetails(String testCertificateDetails) {
        this.testCertificateDetails = testCertificateDetails;
    }

    public Boolean getSampleRequired() {
        return sampleRequired;
    }

    public void setSampleRequired(Boolean sampleRequired) {
        this.sampleRequired = sampleRequired;
    }

    public String getSampleStatus() {
        return sampleStatus;
    }

    public void setSampleStatus(String sampleStatus) {
        this.sampleStatus = sampleStatus;
    }

    public BigDecimal getSampleQuantity() {
        return sampleQuantity;
    }

    public void setSampleQuantity(BigDecimal sampleQuantity) {
        this.sampleQuantity = sampleQuantity;
    }

    public String getSampleRemarks() {
        return sampleRemarks;
    }

    public void setSampleRemarks(String sampleRemarks) {
        this.sampleRemarks = sampleRemarks;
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

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(BigDecimal overallScore) {
        this.overallScore = overallScore;
    }

    public String getEvaluationStatus() {
        return evaluationStatus;
    }

    public void setEvaluationStatus(String evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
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

    public Boolean getIsCompetitivePricing() {
        return isCompetitivePricing;
    }

    public void setIsCompetitivePricing(Boolean isCompetitivePricing) {
        this.isCompetitivePricing = isCompetitivePricing;
    }

    public Integer getPriceRank() {
        return priceRank;
    }

    public void setPriceRank(Integer priceRank) {
        this.priceRank = priceRank;
    }

    public Boolean getHasDeviations() {
        return hasDeviations;
    }

    public void setHasDeviations(Boolean hasDeviations) {
        this.hasDeviations = hasDeviations;
    }

    public Boolean getRequiresNegotiation() {
        return requiresNegotiation;
    }

    public void setRequiresNegotiation(Boolean requiresNegotiation) {
        this.requiresNegotiation = requiresNegotiation;
    }

    public Boolean getIsCompliant() {
        return isCompliant;
    }

    public void setIsCompliant(Boolean isCompliant) {
        this.isCompliant = isCompliant;
    }
}