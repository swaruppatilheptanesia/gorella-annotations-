package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PurchaseOrderDTO extends BaseDTO {
    
    @NotBlank(message = "PO number is required")
    private String poNumber;
    
    // Source References
    private String rfqId;
    private String quotationId;
    
    @NotBlank(message = "Vendor is required")
    private String vendorId;
    private String vendorName;
    private String vendorCode;
    
    @NotBlank(message = "Project node is required")
    private String projectNodeId;
    private String projectNodeName;
    
    private String locationId;
    private String locationName;
    
    // PO Details
    @NotNull(message = "PO date is required")
    private LocalDate poDate;
    
    @NotBlank(message = "PO title is required")
    private String poTitle;
    private String poDescription;
    private String poType; // Material, Service, Asset, Mixed
    
    // Delivery Information
    @NotNull(message = "Expected delivery start date is required")
    private LocalDate expectedDeliveryStartDate;
    
    @NotNull(message = "Expected delivery end date is required")
    private LocalDate expectedDeliveryEndDate;
    
    private String deliveryAddress;
    private String deliveryInstructions;
    
    // Commercial Terms
    private String paymentTerms;
    private String deliveryTerms;
    private String warrantyTerms;
    
    // Financial Summary
    @DecimalMin(value = "0.0", message = "Subtotal cannot be negative")
    private BigDecimal subtotal;
    
    @DecimalMin(value = "0.0", message = "Tax amount cannot be negative")
    private BigDecimal totalTaxAmount;
    
    @DecimalMin(value = "0.0", message = "Discount amount cannot be negative")
    private BigDecimal totalDiscountAmount;
    
    @DecimalMin(value = "0.0", message = "Other charges cannot be negative")
    private BigDecimal otherCharges;
    
    @DecimalMin(value = "0.0", message = "Grand total cannot be negative")
    private BigDecimal grandTotal;
    
    // Status and Workflow
    private String poStatus; // Draft, Submitted, Approved, Issued, InProgress, Completed, Cancelled
    private String approvalStatus; // Pending, Approved, Rejected
    private String deliveryStatus; // Pending, Partial, Completed, Overdue
    
    private String approvalWorkflowId;
    private Integer currentApprovalStep;
    
    private String approvedBy;
    private LocalDateTime approvedDate;
    
    // Vendor Interaction
    private Boolean vendorAcknowledgment;
    private LocalDateTime vendorAcknowledgedDate;
    
    // Progress Tracking
    @DecimalMin(value = "0.0", message = "Delivery completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Delivery completion percentage cannot exceed 100")
    private BigDecimal deliveryCompletionPercentage;
    
    private Integer totalItems;
    private Integer deliveredItems;
    private Integer pendingItems;
    
    // Amendment Information
    private String originalPOId;
    private Integer amendmentNumber;
    private Boolean isAmendment;
    
    // Additional Information
    private String specialInstructions;
    private String termsAndConditions;
    private String poRemarks;
    private String attachments;
    
    // Computed Fields
    private Boolean isOverdue;
    private Integer daysToDelivery;
    private BigDecimal totalDeliveredValue;
    private BigDecimal pendingDeliveryValue;
    
    // Related Data
    private List<POItemDTO> items;
    private Integer grnCount;
    private Integer amendmentCount;

    // Getters and Setters
    public String getPoNumber() {
        return poNumber;
    }

    public void setPoNumber(String poNumber) {
        this.poNumber = poNumber;
    }

    public String getRfqId() {
        return rfqId;
    }

    public void setRfqId(String rfqId) {
        this.rfqId = rfqId;
    }

    public String getQuotationId() {
        return quotationId;
    }

    public void setQuotationId(String quotationId) {
        this.quotationId = quotationId;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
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

    public LocalDate getPoDate() {
        return poDate;
    }

    public void setPoDate(LocalDate poDate) {
        this.poDate = poDate;
    }

    public String getPoTitle() {
        return poTitle;
    }

    public void setPoTitle(String poTitle) {
        this.poTitle = poTitle;
    }

    public String getPoDescription() {
        return poDescription;
    }

    public void setPoDescription(String poDescription) {
        this.poDescription = poDescription;
    }

    public String getPoType() {
        return poType;
    }

    public void setPoType(String poType) {
        this.poType = poType;
    }

    public LocalDate getExpectedDeliveryStartDate() {
        return expectedDeliveryStartDate;
    }

    public void setExpectedDeliveryStartDate(LocalDate expectedDeliveryStartDate) {
        this.expectedDeliveryStartDate = expectedDeliveryStartDate;
    }

    public LocalDate getExpectedDeliveryEndDate() {
        return expectedDeliveryEndDate;
    }

    public void setExpectedDeliveryEndDate(LocalDate expectedDeliveryEndDate) {
        this.expectedDeliveryEndDate = expectedDeliveryEndDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public String getWarrantyTerms() {
        return warrantyTerms;
    }

    public void setWarrantyTerms(String warrantyTerms) {
        this.warrantyTerms = warrantyTerms;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotalTaxAmount() {
        return totalTaxAmount;
    }

    public void setTotalTaxAmount(BigDecimal totalTaxAmount) {
        this.totalTaxAmount = totalTaxAmount;
    }

    public BigDecimal getTotalDiscountAmount() {
        return totalDiscountAmount;
    }

    public void setTotalDiscountAmount(BigDecimal totalDiscountAmount) {
        this.totalDiscountAmount = totalDiscountAmount;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public String getPoStatus() {
        return poStatus;
    }

    public void setPoStatus(String poStatus) {
        this.poStatus = poStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getApprovalWorkflowId() {
        return approvalWorkflowId;
    }

    public void setApprovalWorkflowId(String approvalWorkflowId) {
        this.approvalWorkflowId = approvalWorkflowId;
    }

    public Integer getCurrentApprovalStep() {
        return currentApprovalStep;
    }

    public void setCurrentApprovalStep(Integer currentApprovalStep) {
        this.currentApprovalStep = currentApprovalStep;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(LocalDateTime approvedDate) {
        this.approvedDate = approvedDate;
    }

    public Boolean getVendorAcknowledgment() {
        return vendorAcknowledgment;
    }

    public void setVendorAcknowledgment(Boolean vendorAcknowledgment) {
        this.vendorAcknowledgment = vendorAcknowledgment;
    }

    public LocalDateTime getVendorAcknowledgedDate() {
        return vendorAcknowledgedDate;
    }

    public void setVendorAcknowledgedDate(LocalDateTime vendorAcknowledgedDate) {
        this.vendorAcknowledgedDate = vendorAcknowledgedDate;
    }

    public BigDecimal getDeliveryCompletionPercentage() {
        return deliveryCompletionPercentage;
    }

    public void setDeliveryCompletionPercentage(BigDecimal deliveryCompletionPercentage) {
        this.deliveryCompletionPercentage = deliveryCompletionPercentage;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Integer getDeliveredItems() {
        return deliveredItems;
    }

    public void setDeliveredItems(Integer deliveredItems) {
        this.deliveredItems = deliveredItems;
    }

    public Integer getPendingItems() {
        return pendingItems;
    }

    public void setPendingItems(Integer pendingItems) {
        this.pendingItems = pendingItems;
    }

    public String getOriginalPOId() {
        return originalPOId;
    }

    public void setOriginalPOId(String originalPOId) {
        this.originalPOId = originalPOId;
    }

    public Integer getAmendmentNumber() {
        return amendmentNumber;
    }

    public void setAmendmentNumber(Integer amendmentNumber) {
        this.amendmentNumber = amendmentNumber;
    }

    public Boolean getIsAmendment() {
        return isAmendment;
    }

    public void setIsAmendment(Boolean isAmendment) {
        this.isAmendment = isAmendment;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }

    public String getPoRemarks() {
        return poRemarks;
    }

    public void setPoRemarks(String poRemarks) {
        this.poRemarks = poRemarks;
    }

    public String getAttachments() {
        return attachments;
    }

    public void setAttachments(String attachments) {
        this.attachments = attachments;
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

    public BigDecimal getTotalDeliveredValue() {
        return totalDeliveredValue;
    }

    public void setTotalDeliveredValue(BigDecimal totalDeliveredValue) {
        this.totalDeliveredValue = totalDeliveredValue;
    }

    public BigDecimal getPendingDeliveryValue() {
        return pendingDeliveryValue;
    }

    public void setPendingDeliveryValue(BigDecimal pendingDeliveryValue) {
        this.pendingDeliveryValue = pendingDeliveryValue;
    }

    public List<POItemDTO> getItems() {
        return items;
    }

    public void setItems(List<POItemDTO> items) {
        this.items = items;
    }

    public Integer getGrnCount() {
        return grnCount;
    }

    public void setGrnCount(Integer grnCount) {
        this.grnCount = grnCount;
    }

    public Integer getAmendmentCount() {
        return amendmentCount;
    }

    public void setAmendmentCount(Integer amendmentCount) {
        this.amendmentCount = amendmentCount;
    }
}