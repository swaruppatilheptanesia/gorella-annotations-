package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockTransferDTO extends BaseDTO {
    
    @NotBlank(message = "Transfer number is required")
    @Size(max = 50, message = "Transfer number must not exceed 50 characters")
    private String transferNumber;
    
    @Size(max = 30, message = "Transfer type must not exceed 30 characters")
    private String transferType; // Location, Project, Emergency, Balancing
    
    // Transfer Locations
    @NotBlank(message = "From location is required")
    private String fromLocationId;
    private String fromLocationName;
    
    @NotBlank(message = "To location is required")
    private String toLocationId;
    private String toLocationName;
    
    // Project Nodes (optional)
    private String fromTreeNodeId;
    private String fromTreeNodeName;
    private String toTreeNodeId;
    private String toTreeNodeName;
    
    // Transfer Details
    @NotNull(message = "Transfer date is required")
    private LocalDate transferDate;
    
    @NotBlank(message = "Transfer reason is required")
    private String transferReason;
    
    private String transferDescription;
    
    @Size(max = 20, message = "Priority must not exceed 20 characters")
    private String priority; // High, Medium, Low
    
    // Requestor Information
    @NotBlank(message = "Requested by is required")
    private String requestedBy;
    private String requestedByName;
    private LocalDateTime requestedDate;
    private String requestedDepartment;
    
    // Expected Receipt Information
    private LocalDate expectedReceiptDate;
    private LocalDate actualReceiptDate;
    
    // Status and Workflow
    @Size(max = 20, message = "Transfer status must not exceed 20 characters")
    private String transferStatus; // Draft, Submitted, Approved, InTransit, Completed, Cancelled
    
    @Size(max = 20, message = "Approval status must not exceed 20 characters")
    private String approvalStatus; // Pending, Approved, Rejected
    
    private String approvalWorkflowId;
    private Integer currentApprovalStep;
    
    private String approvedBy;
    private String approvedByName;
    private LocalDateTime approvedDate;
    private String approvalComments;
    private String rejectionReason;
    
    // Dispatch and Receipt
    private String dispatchedBy;
    private String dispatchedByName;
    private LocalDateTime dispatchedDate;
    
    private String receivedBy;
    private String receivedByName;
    private LocalDateTime receivedDate;
    
    // Transportation Details
    private String transportationMode; // Manual, Vehicle, Courier, Pipeline
    private String transporterName;
    private String vehicleNumber;
    private String driverName;
    private String driverPhone;
    private String trackingNumber;
    
    // Quality and Inspection
    private Boolean qualityCheckRequired;
    private String qualityStatus; // NotRequired, Pending, Passed, Failed
    private String qualityCheckedBy;
    private String qualityCheckedByName;
    private LocalDateTime qualityCheckDate;
    private String qualityNotes;
    
    // Progress Tracking
    @Min(value = 0, message = "Total items cannot be negative")
    private Integer totalItems;
    
    @Min(value = 0, message = "Dispatched items cannot be negative")
    private Integer dispatchedItems;
    
    @Min(value = 0, message = "Received items cannot be negative")
    private Integer receivedItems;
    
    @Min(value = 0, message = "Accepted items cannot be negative")
    private Integer acceptedItems;
    
    @Min(value = 0, message = "Rejected items cannot be negative")
    private Integer rejectedItems;
    
    @DecimalMin(value = "0.0", message = "Completion percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Completion percentage cannot exceed 100")
    private BigDecimal completionPercentage;
    
    // Financial Summary
    @DecimalMin(value = "0.0", message = "Total transfer value cannot be negative")
    private BigDecimal totalTransferValue;
    
    @DecimalMin(value = "0.0", message = "Dispatched value cannot be negative")
    private BigDecimal dispatchedValue;
    
    @DecimalMin(value = "0.0", message = "Received value cannot be negative")
    private BigDecimal receivedValue;
    
    @DecimalMin(value = "0.0", message = "Transportation cost cannot be negative")
    private BigDecimal transportationCost;
    
    // Discrepancy Management
    private Boolean hasDiscrepancies;
    private String discrepancyDetails;
    private String discrepancyReason;
    private String resolutionStatus; // Open, InProgress, Resolved
    private String resolutionNotes;
    
    // Return Information
    private Boolean hasReturns;
    private Integer returnedItems;
    private String returnReason;
    private String returnNotes;
    
    // Documentation
    private String packingSlipNumber;
    private String deliveryReceiptNumber;
    private String gatePassNumber;
    
    // Additional Information
    private String specialHandlingInstructions;
    private String packagingInstructions;
    private String deliveryInstructions;
    private String transferRemarks;
    private String attachments; // JSON array
    
    // Computed Fields
    private Boolean isOverdue;
    private Integer daysToExpectedReceipt;
    private Integer daysOverdue;
    private Boolean isFullyDispatched;
    private Boolean isFullyReceived;
    private Boolean requiresAction;
    private Boolean isPendingApproval;
    
    @DecimalMin(value = "0.0", message = "Dispatch percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Dispatch percentage cannot exceed 100")
    private BigDecimal dispatchPercentage;
    
    @DecimalMin(value = "0.0", message = "Receipt percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Receipt percentage cannot exceed 100")
    private BigDecimal receiptPercentage;
    
    // Related Data
    private List<StockTransferItemDTO> items;

    // Getters and Setters
    public String getTransferNumber() {
        return transferNumber;
    }

    public void setTransferNumber(String transferNumber) {
        this.transferNumber = transferNumber;
    }

    public String getTransferType() {
        return transferType;
    }

    public void setTransferType(String transferType) {
        this.transferType = transferType;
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

    public String getFromTreeNodeId() {
        return fromTreeNodeId;
    }

    public void setFromTreeNodeId(String fromTreeNodeId) {
        this.fromTreeNodeId = fromTreeNodeId;
    }

    public String getFromTreeNodeName() {
        return fromTreeNodeName;
    }

    public void setFromTreeNodeName(String fromTreeNodeName) {
        this.fromTreeNodeName = fromTreeNodeName;
    }

    public String getToTreeNodeId() {
        return toTreeNodeId;
    }

    public void setToTreeNodeId(String toTreeNodeId) {
        this.toTreeNodeId = toTreeNodeId;
    }

    public String getToTreeNodeName() {
        return toTreeNodeName;
    }

    public void setToTreeNodeName(String toTreeNodeName) {
        this.toTreeNodeName = toTreeNodeName;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(LocalDate transferDate) {
        this.transferDate = transferDate;
    }

    public String getTransferReason() {
        return transferReason;
    }

    public void setTransferReason(String transferReason) {
        this.transferReason = transferReason;
    }

    public String getTransferDescription() {
        return transferDescription;
    }

    public void setTransferDescription(String transferDescription) {
        this.transferDescription = transferDescription;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getRequestedByName() {
        return requestedByName;
    }

    public void setRequestedByName(String requestedByName) {
        this.requestedByName = requestedByName;
    }

    public LocalDateTime getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(LocalDateTime requestedDate) {
        this.requestedDate = requestedDate;
    }

    public String getRequestedDepartment() {
        return requestedDepartment;
    }

    public void setRequestedDepartment(String requestedDepartment) {
        this.requestedDepartment = requestedDepartment;
    }

    public LocalDate getExpectedReceiptDate() {
        return expectedReceiptDate;
    }

    public void setExpectedReceiptDate(LocalDate expectedReceiptDate) {
        this.expectedReceiptDate = expectedReceiptDate;
    }

    public LocalDate getActualReceiptDate() {
        return actualReceiptDate;
    }

    public void setActualReceiptDate(LocalDate actualReceiptDate) {
        this.actualReceiptDate = actualReceiptDate;
    }

    public String getTransferStatus() {
        return transferStatus;
    }

    public void setTransferStatus(String transferStatus) {
        this.transferStatus = transferStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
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

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getDispatchedBy() {
        return dispatchedBy;
    }

    public void setDispatchedBy(String dispatchedBy) {
        this.dispatchedBy = dispatchedBy;
    }

    public String getDispatchedByName() {
        return dispatchedByName;
    }

    public void setDispatchedByName(String dispatchedByName) {
        this.dispatchedByName = dispatchedByName;
    }

    public LocalDateTime getDispatchedDate() {
        return dispatchedDate;
    }

    public void setDispatchedDate(LocalDateTime dispatchedDate) {
        this.dispatchedDate = dispatchedDate;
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

    public LocalDateTime getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getTransportationMode() {
        return transportationMode;
    }

    public void setTransportationMode(String transportationMode) {
        this.transportationMode = transportationMode;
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

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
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

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Integer getDispatchedItems() {
        return dispatchedItems;
    }

    public void setDispatchedItems(Integer dispatchedItems) {
        this.dispatchedItems = dispatchedItems;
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

    public BigDecimal getTotalTransferValue() {
        return totalTransferValue;
    }

    public void setTotalTransferValue(BigDecimal totalTransferValue) {
        this.totalTransferValue = totalTransferValue;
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

    public BigDecimal getTransportationCost() {
        return transportationCost;
    }

    public void setTransportationCost(BigDecimal transportationCost) {
        this.transportationCost = transportationCost;
    }

    public Boolean getHasDiscrepancies() {
        return hasDiscrepancies;
    }

    public void setHasDiscrepancies(Boolean hasDiscrepancies) {
        this.hasDiscrepancies = hasDiscrepancies;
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

    public Boolean getHasReturns() {
        return hasReturns;
    }

    public void setHasReturns(Boolean hasReturns) {
        this.hasReturns = hasReturns;
    }

    public Integer getReturnedItems() {
        return returnedItems;
    }

    public void setReturnedItems(Integer returnedItems) {
        this.returnedItems = returnedItems;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public String getPackingSlipNumber() {
        return packingSlipNumber;
    }

    public void setPackingSlipNumber(String packingSlipNumber) {
        this.packingSlipNumber = packingSlipNumber;
    }

    public String getDeliveryReceiptNumber() {
        return deliveryReceiptNumber;
    }

    public void setDeliveryReceiptNumber(String deliveryReceiptNumber) {
        this.deliveryReceiptNumber = deliveryReceiptNumber;
    }

    public String getGatePassNumber() {
        return gatePassNumber;
    }

    public void setGatePassNumber(String gatePassNumber) {
        this.gatePassNumber = gatePassNumber;
    }

    public String getSpecialHandlingInstructions() {
        return specialHandlingInstructions;
    }

    public void setSpecialHandlingInstructions(String specialHandlingInstructions) {
        this.specialHandlingInstructions = specialHandlingInstructions;
    }

    public String getPackagingInstructions() {
        return packagingInstructions;
    }

    public void setPackagingInstructions(String packagingInstructions) {
        this.packagingInstructions = packagingInstructions;
    }

    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }

    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }

    public String getTransferRemarks() {
        return transferRemarks;
    }

    public void setTransferRemarks(String transferRemarks) {
        this.transferRemarks = transferRemarks;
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

    public Integer getDaysToExpectedReceipt() {
        return daysToExpectedReceipt;
    }

    public void setDaysToExpectedReceipt(Integer daysToExpectedReceipt) {
        this.daysToExpectedReceipt = daysToExpectedReceipt;
    }

    public Integer getDaysOverdue() {
        return daysOverdue;
    }

    public void setDaysOverdue(Integer daysOverdue) {
        this.daysOverdue = daysOverdue;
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

    public Boolean getRequiresAction() {
        return requiresAction;
    }

    public void setRequiresAction(Boolean requiresAction) {
        this.requiresAction = requiresAction;
    }

    public Boolean getIsPendingApproval() {
        return isPendingApproval;
    }

    public void setIsPendingApproval(Boolean isPendingApproval) {
        this.isPendingApproval = isPendingApproval;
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

    public List<StockTransferItemDTO> getItems() {
        return items;
    }

    public void setItems(List<StockTransferItemDTO> items) {
        this.items = items;
    }
}