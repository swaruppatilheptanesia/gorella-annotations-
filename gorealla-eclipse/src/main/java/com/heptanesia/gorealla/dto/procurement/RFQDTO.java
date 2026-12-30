package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RFQDTO extends BaseDTO {
    
    private String rfqNumber;
    private String rfqTitle;
    private String rfqDescription;
    
    // Source Information
    private String sourceType;
    private String sourceIndentId;
    private String sourceIndentNumber;
    private String projectNodeId;
    private String projectNodeName;
    private String locationId;
    private String locationName;
    
    // RFQ Details
    private String rfqType;
    private String rfqCategory;
    private LocalDate rfqDate;
    private LocalDate quotationDueDate;
    private Integer quotationValidityDays;
    
    // Delivery Requirements
    private LocalDate requiredDeliveryDate;
    private String tentativeDeliverySchedule;
    private String deliveryTerms;
    private String paymentTerms;
    
    // Quality and Compliance
    private String qualityRequirements;
    private String complianceRequirements;
    private String testingRequirements;
    private String sampleRequirements;
    
    // Commercial Terms
    private Integer priceValidityPeriod;
    private String warrantyRequirements;
    private String packagingRequirements;
    private String transportationRequirements;
    
    // Status and Workflow
    private String rfqStatus;
    private String approvalStatus;
    private Boolean requiresApproval;
    private String approvalWorkflowId;
    private String approvedById;
    private String approvedByName;
    private LocalDateTime approvedDate;
    
    // Vendor Management
    private Integer totalVendorsInvited;
    private Integer quotationsReceived;
    private String evaluationStatus;
    
    // Financial Information
    private BigDecimal estimatedBudget;
    private String currencyCode;
    private Integer totalItems;
    private BigDecimal totalEstimatedValue;
    
    // Special Instructions
    private String biddingInstructions;
    private String specialTermsAndConditions;
    
    // Dates
    private LocalDateTime sentDate;
    private LocalDateTime closingDate;
    private LocalDateTime evaluationCompletedDate;
    
    // Metadata
    private String rfqNotes;
    private Integer attachmentCount;
    
    // Computed Fields
    private Boolean hasUrgentItems;
    private Boolean requiresSampling;
    private Boolean requiresTesting;
    private Integer daysToQuotationDue;
    private Boolean isOverdue;
    private Boolean canEdit;
    private Boolean canApprove;
    private Boolean canSend;
    private Boolean canCancel;
    
    // Related Data
    private List<RFQItemDTO> items;
    private List<RFQVendorDTO> vendors;
    private Integer poCount;
    
    // Constructors
    public RFQDTO() {
        super();
    }
    
    // Getters and Setters
    public String getRfqNumber() {
        return rfqNumber;
    }
    
    public void setRfqNumber(String rfqNumber) {
        this.rfqNumber = rfqNumber;
    }
    
    public String getRfqTitle() {
        return rfqTitle;
    }
    
    public void setRfqTitle(String rfqTitle) {
        this.rfqTitle = rfqTitle;
    }
    
    public String getRfqDescription() {
        return rfqDescription;
    }
    
    public void setRfqDescription(String rfqDescription) {
        this.rfqDescription = rfqDescription;
    }
    
    public String getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getSourceIndentId() {
        return sourceIndentId;
    }
    
    public void setSourceIndentId(String sourceIndentId) {
        this.sourceIndentId = sourceIndentId;
    }
    
    public String getSourceIndentNumber() {
        return sourceIndentNumber;
    }
    
    public void setSourceIndentNumber(String sourceIndentNumber) {
        this.sourceIndentNumber = sourceIndentNumber;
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
    
    public String getRfqType() {
        return rfqType;
    }
    
    public void setRfqType(String rfqType) {
        this.rfqType = rfqType;
    }
    
    public String getRfqCategory() {
        return rfqCategory;
    }
    
    public void setRfqCategory(String rfqCategory) {
        this.rfqCategory = rfqCategory;
    }
    
    public LocalDate getRfqDate() {
        return rfqDate;
    }
    
    public void setRfqDate(LocalDate rfqDate) {
        this.rfqDate = rfqDate;
    }
    
    public LocalDate getQuotationDueDate() {
        return quotationDueDate;
    }
    
    public void setQuotationDueDate(LocalDate quotationDueDate) {
        this.quotationDueDate = quotationDueDate;
    }
    
    public Integer getQuotationValidityDays() {
        return quotationValidityDays;
    }
    
    public void setQuotationValidityDays(Integer quotationValidityDays) {
        this.quotationValidityDays = quotationValidityDays;
    }
    
    public LocalDate getRequiredDeliveryDate() {
        return requiredDeliveryDate;
    }
    
    public void setRequiredDeliveryDate(LocalDate requiredDeliveryDate) {
        this.requiredDeliveryDate = requiredDeliveryDate;
    }
    
    public String getTentativeDeliverySchedule() {
        return tentativeDeliverySchedule;
    }
    
    public void setTentativeDeliverySchedule(String tentativeDeliverySchedule) {
        this.tentativeDeliverySchedule = tentativeDeliverySchedule;
    }
    
    public String getDeliveryTerms() {
        return deliveryTerms;
    }
    
    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }
    
    public String getPaymentTerms() {
        return paymentTerms;
    }
    
    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }
    
    public String getQualityRequirements() {
        return qualityRequirements;
    }
    
    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
    }
    
    public String getComplianceRequirements() {
        return complianceRequirements;
    }
    
    public void setComplianceRequirements(String complianceRequirements) {
        this.complianceRequirements = complianceRequirements;
    }
    
    public String getTestingRequirements() {
        return testingRequirements;
    }
    
    public void setTestingRequirements(String testingRequirements) {
        this.testingRequirements = testingRequirements;
    }
    
    public String getSampleRequirements() {
        return sampleRequirements;
    }
    
    public void setSampleRequirements(String sampleRequirements) {
        this.sampleRequirements = sampleRequirements;
    }
    
    public Integer getPriceValidityPeriod() {
        return priceValidityPeriod;
    }
    
    public void setPriceValidityPeriod(Integer priceValidityPeriod) {
        this.priceValidityPeriod = priceValidityPeriod;
    }
    
    public String getWarrantyRequirements() {
        return warrantyRequirements;
    }
    
    public void setWarrantyRequirements(String warrantyRequirements) {
        this.warrantyRequirements = warrantyRequirements;
    }
    
    public String getPackagingRequirements() {
        return packagingRequirements;
    }
    
    public void setPackagingRequirements(String packagingRequirements) {
        this.packagingRequirements = packagingRequirements;
    }
    
    public String getTransportationRequirements() {
        return transportationRequirements;
    }
    
    public void setTransportationRequirements(String transportationRequirements) {
        this.transportationRequirements = transportationRequirements;
    }
    
    public String getRfqStatus() {
        return rfqStatus;
    }
    
    public void setRfqStatus(String rfqStatus) {
        this.rfqStatus = rfqStatus;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public Boolean getRequiresApproval() {
        return requiresApproval;
    }
    
    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
    
    public String getApprovalWorkflowId() {
        return approvalWorkflowId;
    }
    
    public void setApprovalWorkflowId(String approvalWorkflowId) {
        this.approvalWorkflowId = approvalWorkflowId;
    }
    
    public String getApprovedById() {
        return approvedById;
    }
    
    public void setApprovedById(String approvedById) {
        this.approvedById = approvedById;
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
    
    public Integer getTotalVendorsInvited() {
        return totalVendorsInvited;
    }
    
    public void setTotalVendorsInvited(Integer totalVendorsInvited) {
        this.totalVendorsInvited = totalVendorsInvited;
    }
    
    public Integer getQuotationsReceived() {
        return quotationsReceived;
    }
    
    public void setQuotationsReceived(Integer quotationsReceived) {
        this.quotationsReceived = quotationsReceived;
    }
    
    public String getEvaluationStatus() {
        return evaluationStatus;
    }
    
    public void setEvaluationStatus(String evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
    }
    
    public BigDecimal getEstimatedBudget() {
        return estimatedBudget;
    }
    
    public void setEstimatedBudget(BigDecimal estimatedBudget) {
        this.estimatedBudget = estimatedBudget;
    }
    
    public String getCurrencyCode() {
        return currencyCode;
    }
    
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }
    
    public Integer getTotalItems() {
        return totalItems;
    }
    
    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }
    
    public BigDecimal getTotalEstimatedValue() {
        return totalEstimatedValue;
    }
    
    public void setTotalEstimatedValue(BigDecimal totalEstimatedValue) {
        this.totalEstimatedValue = totalEstimatedValue;
    }
    
    public String getBiddingInstructions() {
        return biddingInstructions;
    }
    
    public void setBiddingInstructions(String biddingInstructions) {
        this.biddingInstructions = biddingInstructions;
    }
    
    public String getSpecialTermsAndConditions() {
        return specialTermsAndConditions;
    }
    
    public void setSpecialTermsAndConditions(String specialTermsAndConditions) {
        this.specialTermsAndConditions = specialTermsAndConditions;
    }
    
    public LocalDateTime getSentDate() {
        return sentDate;
    }
    
    public void setSentDate(LocalDateTime sentDate) {
        this.sentDate = sentDate;
    }
    
    public LocalDateTime getClosingDate() {
        return closingDate;
    }
    
    public void setClosingDate(LocalDateTime closingDate) {
        this.closingDate = closingDate;
    }
    
    public LocalDateTime getEvaluationCompletedDate() {
        return evaluationCompletedDate;
    }
    
    public void setEvaluationCompletedDate(LocalDateTime evaluationCompletedDate) {
        this.evaluationCompletedDate = evaluationCompletedDate;
    }
    
    public String getRfqNotes() {
        return rfqNotes;
    }
    
    public void setRfqNotes(String rfqNotes) {
        this.rfqNotes = rfqNotes;
    }
    
    public Integer getAttachmentCount() {
        return attachmentCount;
    }
    
    public void setAttachmentCount(Integer attachmentCount) {
        this.attachmentCount = attachmentCount;
    }
    
    public Boolean getHasUrgentItems() {
        return hasUrgentItems;
    }
    
    public void setHasUrgentItems(Boolean hasUrgentItems) {
        this.hasUrgentItems = hasUrgentItems;
    }
    
    public Boolean getRequiresSampling() {
        return requiresSampling;
    }
    
    public void setRequiresSampling(Boolean requiresSampling) {
        this.requiresSampling = requiresSampling;
    }
    
    public Boolean getRequiresTesting() {
        return requiresTesting;
    }
    
    public void setRequiresTesting(Boolean requiresTesting) {
        this.requiresTesting = requiresTesting;
    }
    
    public Integer getDaysToQuotationDue() {
        return daysToQuotationDue;
    }
    
    public void setDaysToQuotationDue(Integer daysToQuotationDue) {
        this.daysToQuotationDue = daysToQuotationDue;
    }
    
    public Boolean getIsOverdue() {
        return isOverdue;
    }
    
    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }
    
    public void setOverdue(Boolean overdue) {
        this.isOverdue = overdue;
    }
    
    public Boolean getCanEdit() {
        return canEdit;
    }
    
    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }
    
    public Boolean getCanApprove() {
        return canApprove;
    }
    
    public void setCanApprove(Boolean canApprove) {
        this.canApprove = canApprove;
    }
    
    public Boolean getCanSend() {
        return canSend;
    }
    
    public void setCanSend(Boolean canSend) {
        this.canSend = canSend;
    }
    
    public Boolean getCanCancel() {
        return canCancel;
    }
    
    public void setCanCancel(Boolean canCancel) {
        this.canCancel = canCancel;
    }
    
    public List<RFQItemDTO> getItems() {
        return items;
    }
    
    public void setItems(List<RFQItemDTO> items) {
        this.items = items;
    }
    
    public List<RFQVendorDTO> getVendors() {
        return vendors;
    }
    
    public void setVendors(List<RFQVendorDTO> vendors) {
        this.vendors = vendors;
    }
    
    public Integer getPoCount() {
        return poCount;
    }
    
    public void setPoCount(Integer poCount) {
        this.poCount = poCount;
    }
}