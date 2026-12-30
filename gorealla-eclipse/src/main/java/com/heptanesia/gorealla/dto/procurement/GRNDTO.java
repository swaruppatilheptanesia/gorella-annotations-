package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GRNDTO extends BaseDTO {
    
    @NotBlank(message = "GRN number is required")
    @Size(max = 50, message = "GRN number must not exceed 50 characters")
    private String grnNumber;
    
    @NotBlank(message = "Purchase order ID is required")
    private String purchaseOrderId;
    private String poNumber;
    
    @NotBlank(message = "Vendor ID is required")
    private String vendorId;
    private String vendorName;
    private String vendorCode;
    
    @NotBlank(message = "Location ID is required")
    private String locationId;
    private String locationName;
    
    private String projectNodeId;
    private String projectNodeName;
    
    // GRN Details
    @NotNull(message = "GRN date is required")
    private LocalDate grnDate;
    
    private LocalTime grnTime;
    
    @Size(max = 20, message = "GRN type must not exceed 20 characters")
    private String grnType; // Receipt, Return, Transfer, Adjustment
    
    // Delivery Information
    @Size(max = 100, message = "Delivery challan number must not exceed 100 characters")
    private String deliveryChallanNumber;
    
    private LocalDate deliveryChallanDate;
    private String transporterName;
    private String vehicleNumber;
    private String driverName;
    private String driverPhone;
    
    // Receipt Details
    private String receivedBy;
    private String receivedByName;
    private String checkedBy;
    private String checkedByName;
    private String approvedBy;
    private String approvedByName;
    
    // Status and Processing
    @Size(max = 20, message = "GRN status must not exceed 20 characters")
    private String grnStatus; // Draft, Submitted, Approved, Cancelled
    
    @Size(max = 20, message = "Receipt status must not exceed 20 characters")
    private String receiptStatus; // Pending, Partial, Completed, Rejected
    
    @Size(max = 20, message = "Quality status must not exceed 20 characters")
    private String qualityStatus; // Pending, InProgress, Passed, Failed, Conditional
    
    private Boolean qualityCheckRequired;
    private String qualityCheckBy;
    private String qualityCheckByName;
    private LocalDateTime qualityCheckDate;
    
    // Financial Summary
    @DecimalMin(value = "0.0", message = "Total received value cannot be negative")
    private BigDecimal totalReceivedValue;
    
    @DecimalMin(value = "0.0", message = "Total accepted value cannot be negative")
    private BigDecimal totalAcceptedValue;
    
    @DecimalMin(value = "0.0", message = "Total rejected value cannot be negative")
    private BigDecimal totalRejectedValue;
    
    @DecimalMin(value = "0.0", message = "Total pending value cannot be negative")
    private BigDecimal totalPendingValue;
    
    // Progress Tracking
    @Min(value = 0, message = "Total items cannot be negative")
    private Integer totalItems;
    
    @Min(value = 0, message = "Received items cannot be negative")
    private Integer receivedItems;
    
    @Min(value = 0, message = "Accepted items cannot be negative")
    private Integer acceptedItems;
    
    @Min(value = 0, message = "Rejected items cannot be negative")
    private Integer rejectedItems;
    
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    // Quality Assessment
    @DecimalMin(value = "0.0", message = "Overall quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Overall quality rating cannot exceed 5")
    private BigDecimal overallQualityRating;
    
    private String qualityNotes;
    private String qualityIssues; // JSON array
    private String correctiveActions;
    
    // Discrepancy Management
    private Boolean hasDiscrepancies;
    private String discrepancyDetails;
    private String discrepancyReason;
    private String resolutionNotes;
    
    // Document References
    private String invoiceNumber;
    private LocalDate invoiceDate;
    
    @DecimalMin(value = "0.0", message = "Invoice value cannot be negative")
    private BigDecimal invoiceValue;
    
    private String ewayBillNumber;
    private String lrNumber; // Lorry Receipt Number
    
    // Storage and Location
    private String storageLocation;
    private String rackNumber;
    private String binNumber;
    
    // Additional Information
    private String packagingCondition; // Good, Damaged, Partial
    private String deliveryCondition;
    private String specialHandlingNotes;
    private String grnRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    private Boolean isFullyReceived;
    private Boolean isPartiallyReceived;
    private Boolean hasQualityIssues;
    private Boolean isPendingApproval;
    private Boolean requiresAction;
    
    @DecimalMin(value = "0.0", message = "Acceptance percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Acceptance percentage cannot exceed 100")
    private BigDecimal acceptancePercentage;
    
    @DecimalMin(value = "0.0", message = "Rejection percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Rejection percentage cannot exceed 100")
    private BigDecimal rejectionPercentage;
    
    // Related Data
    private List<GRNItemDTO> items;
    private Integer returnCount; // Number of return documents created
    
    // Getters and Setters
    public String getGrnNumber() {
        return grnNumber;
    }
    
    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }
    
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
    
    public LocalDate getGrnDate() {
        return grnDate;
    }
    
    public void setGrnDate(LocalDate grnDate) {
        this.grnDate = grnDate;
    }
    
    public LocalTime getGrnTime() {
        return grnTime;
    }
    
    public void setGrnTime(LocalTime grnTime) {
        this.grnTime = grnTime;
    }
    
    public String getGrnType() {
        return grnType;
    }
    
    public void setGrnType(String grnType) {
        this.grnType = grnType;
    }
    
    public String getDeliveryChallanNumber() {
        return deliveryChallanNumber;
    }
    
    public void setDeliveryChallanNumber(String deliveryChallanNumber) {
        this.deliveryChallanNumber = deliveryChallanNumber;
    }
    
    public LocalDate getDeliveryChallanDate() {
        return deliveryChallanDate;
    }
    
    public void setDeliveryChallanDate(LocalDate deliveryChallanDate) {
        this.deliveryChallanDate = deliveryChallanDate;
    }
    
    public String getTransporterName() {
        return transporterName;
    }
    
    public void setTransporterName(String transporterName) {
        this.transporterName = transporterName;
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    
    public String getReceivedBy() {
        return receivedBy;
    }
    
    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }
    
    public String getReceivedByName() {
        return receivedByName;
    }
    
    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }
    
    public String getGrnStatus() {
        return grnStatus;
    }
    
    public void setGrnStatus(String grnStatus) {
        this.grnStatus = grnStatus;
    }
    
    public String getReceiptStatus() {
        return receiptStatus;
    }
    
    public void setReceiptStatus(String receiptStatus) {
        this.receiptStatus = receiptStatus;
    }
    
    public String getQualityStatus() {
        return qualityStatus;
    }
    
    public void setQualityStatus(String qualityStatus) {
        this.qualityStatus = qualityStatus;
    }
    
    public Boolean getQualityCheckRequired() {
        return qualityCheckRequired;
    }
    
    public void setQualityCheckRequired(Boolean qualityCheckRequired) {
        this.qualityCheckRequired = qualityCheckRequired;
    }
    
    public BigDecimal getTotalReceivedValue() {
        return totalReceivedValue;
    }
    
    public void setTotalReceivedValue(BigDecimal totalReceivedValue) {
        this.totalReceivedValue = totalReceivedValue;
    }
    
    public BigDecimal getTotalAcceptedValue() {
        return totalAcceptedValue;
    }
    
    public void setTotalAcceptedValue(BigDecimal totalAcceptedValue) {
        this.totalAcceptedValue = totalAcceptedValue;
    }
    
    public BigDecimal getTotalRejectedValue() {
        return totalRejectedValue;
    }
    
    public void setTotalRejectedValue(BigDecimal totalRejectedValue) {
        this.totalRejectedValue = totalRejectedValue;
    }
    
    public Integer getTotalItems() {
        return totalItems;
    }
    
    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }
    
    public Integer getReceivedItems() {
        return receivedItems;
    }
    
    public void setReceivedItems(Integer receivedItems) {
        this.receivedItems = receivedItems;
    }
    
    public Integer getAcceptedItems() {
        return acceptedItems;
    }
    
    public void setAcceptedItems(Integer acceptedItems) {
        this.acceptedItems = acceptedItems;
    }
    
    public Integer getRejectedItems() {
        return rejectedItems;
    }
    
    public void setRejectedItems(Integer rejectedItems) {
        this.rejectedItems = rejectedItems;
    }
    
    public BigDecimal getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(BigDecimal completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public BigDecimal getOverallQualityRating() {
        return overallQualityRating;
    }
    
    public void setOverallQualityRating(BigDecimal overallQualityRating) {
        this.overallQualityRating = overallQualityRating;
    }
    
    public Boolean getHasDiscrepancies() {
        return hasDiscrepancies;
    }
    
    public void setHasDiscrepancies(Boolean hasDiscrepancies) {
        this.hasDiscrepancies = hasDiscrepancies;
    }
    
    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
    
    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }
    
    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }
    
    public BigDecimal getInvoiceValue() {
        return invoiceValue;
    }
    
    public void setInvoiceValue(BigDecimal invoiceValue) {
        this.invoiceValue = invoiceValue;
    }
    
    public String getStorageLocation() {
        return storageLocation;
    }
    
    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }
    
    public String getPackagingCondition() {
        return packagingCondition;
    }
    
    public void setPackagingCondition(String packagingCondition) {
        this.packagingCondition = packagingCondition;
    }
    
    public Boolean getIsFullyReceived() {
        return isFullyReceived;
    }
    
    public void setIsFullyReceived(Boolean isFullyReceived) {
        this.isFullyReceived = isFullyReceived;
    }
    
    public Boolean getHasQualityIssues() {
        return hasQualityIssues;
    }
    
    public void setHasQualityIssues(Boolean hasQualityIssues) {
        this.hasQualityIssues = hasQualityIssues;
    }
    
    public BigDecimal getAcceptancePercentage() {
        return acceptancePercentage;
    }
    
    public void setAcceptancePercentage(BigDecimal acceptancePercentage) {
        this.acceptancePercentage = acceptancePercentage;
    }
    
    public List<GRNItemDTO> getItems() {
        return items;
    }
    
    public void setItems(List<GRNItemDTO> items) {
        this.items = items;
    }
    
    public Integer getReturnCount() {
        return returnCount;
    }
    
    public void setReturnCount(Integer returnCount) {
        this.returnCount = returnCount;
    }

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public String getDriverPhone() {
		return driverPhone;
	}

	public void setDriverPhone(String driverPhone) {
		this.driverPhone = driverPhone;
	}

	public String getCheckedBy() {
		return checkedBy;
	}

	public void setCheckedBy(String checkedBy) {
		this.checkedBy = checkedBy;
	}

	public String getCheckedByName() {
		return checkedByName;
	}

	public void setCheckedByName(String checkedByName) {
		this.checkedByName = checkedByName;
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

	public LocalDateTime getQualityCheckDate() {
		return qualityCheckDate;
	}

	public void setQualityCheckDate(LocalDateTime qualityCheckDate) {
		this.qualityCheckDate = qualityCheckDate;
	}

	public String getQualityNotes() {
		return qualityNotes;
	}

	public void setQualityNotes(String qualityNotes) {
		this.qualityNotes = qualityNotes;
	}

	public String getQualityIssues() {
		return qualityIssues;
	}

	public void setQualityIssues(String qualityIssues) {
		this.qualityIssues = qualityIssues;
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

	public String getResolutionNotes() {
		return resolutionNotes;
	}

	public void setResolutionNotes(String resolutionNotes) {
		this.resolutionNotes = resolutionNotes;
	}

	public String getEwayBillNumber() {
		return ewayBillNumber;
	}

	public void setEwayBillNumber(String ewayBillNumber) {
		this.ewayBillNumber = ewayBillNumber;
	}

	public String getLrNumber() {
		return lrNumber;
	}

	public void setLrNumber(String lrNumber) {
		this.lrNumber = lrNumber;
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

	public String getDeliveryCondition() {
		return deliveryCondition;
	}

	public void setDeliveryCondition(String deliveryCondition) {
		this.deliveryCondition = deliveryCondition;
	}

	public String getSpecialHandlingNotes() {
		return specialHandlingNotes;
	}

	public void setSpecialHandlingNotes(String specialHandlingNotes) {
		this.specialHandlingNotes = specialHandlingNotes;
	}

	public String getGrnRemarks() {
		return grnRemarks;
	}

	public void setGrnRemarks(String grnRemarks) {
		this.grnRemarks = grnRemarks;
	}

	public String getAttachments() {
		return attachments;
	}

	public void setAttachments(String attachments) {
		this.attachments = attachments;
	}

	public Boolean getIsPartiallyReceived() {
		return isPartiallyReceived;
	}

	public void setIsPartiallyReceived(Boolean isPartiallyReceived) {
		this.isPartiallyReceived = isPartiallyReceived;
	}

	public Boolean getIsPendingApproval() {
		return isPendingApproval;
	}

	public void setIsPendingApproval(Boolean isPendingApproval) {
		this.isPendingApproval = isPendingApproval;
	}

	public Boolean getRequiresAction() {
		return requiresAction;
	}

	public void setRequiresAction(Boolean requiresAction) {
		this.requiresAction = requiresAction;
	}

	public String getCorrectiveActions() {
		return correctiveActions;
	}

	public void setCorrectiveActions(String correctiveActions) {
		this.correctiveActions = correctiveActions;
	}
}