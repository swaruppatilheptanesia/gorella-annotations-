package com.heptanesia.gorealla.model.procurement;

import com.heptanesia.gorealla.model.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "RFQs", indexes = {
    @Index(name = "uk_rfq_number", columnList = "RFQNumber", unique = true),
    @Index(name = "idx_source_indent", columnList = "SourceIndentId"),
    @Index(name = "idx_project_rfqs", columnList = "TreeNodeId,RFQStatus"),
    @Index(name = "idx_rfq_status", columnList = "RFQStatus,EvaluationStatus"),
    @Index(name = "idx_timeline", columnList = "RFQDate,QuotationDueDate,RequiredDeliveryDate"),
    @Index(name = "idx_approval_status", columnList = "ApprovalStatus,ApprovedDate"),
    @Index(name = "idx_vendor_response", columnList = "TotalVendorsInvited,QuotationsReceived")
})
public class RFQs extends BaseEntity {
    
    @Column(name = "RFQNumber", length = 50, nullable = false, unique = true)
    private String rfqNumber;
    
    @Column(name = "RFQTitle", length = 200, nullable = false)
    private String rfqTitle;
    
    @Column(name = "RFQDescription", columnDefinition = "TEXT")
    private String rfqDescription;
    
    // Source Information
    @Column(name = "SourceType", length = 20)
    private String sourceType = "Indent";
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SourceIndentId")
    private Indents sourceIndent;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TreeNodeId", nullable = false)
    private TreeNodes projectNode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LocationId")
    private Locations location;
    
    // RFQ Details
    @Column(name = "RFQType", length = 30)
    private String rfqType = "Material";
    
    @Column(name = "RFQCategory", length = 50)
    private String rfqCategory;
    
    // Timeline
    @Column(name = "RFQDate", nullable = false)
    private LocalDate rfqDate;
    
    @Column(name = "QuotationDueDate", nullable = false)
    private LocalDate quotationDueDate;
    
    @Column(name = "QuotationValidityDays")
    private Integer quotationValidityDays = 30;
    
    // Delivery Requirements
    @Column(name = "RequiredDeliveryDate")
    private LocalDate requiredDeliveryDate;
    
    @Column(name = "TentativeDeliverySchedule", columnDefinition = "TEXT")
    private String tentativeDeliverySchedule;
    
    @Column(name = "DeliveryTerms", columnDefinition = "TEXT")
    private String deliveryTerms;
    
    @Column(name = "PaymentTerms", columnDefinition = "TEXT")
    private String paymentTerms;
    
    // Quality and Compliance
    @Column(name = "QualityRequirements", columnDefinition = "TEXT")
    private String qualityRequirements;
    
    @Column(name = "ComplianceRequirements", columnDefinition = "TEXT")
    private String complianceRequirements;
    
    @Column(name = "TestingRequirements", columnDefinition = "TEXT")
    private String testingRequirements;
    
    @Column(name = "SampleRequirements", columnDefinition = "TEXT")
    private String sampleRequirements;
    
    // Commercial Terms
    @Column(name = "PriceValidityPeriod")
    private Integer priceValidityPeriod = 30;
    
    @Column(name = "WarrantyRequirements", columnDefinition = "TEXT")
    private String warrantyRequirements;
    
    @Column(name = "PackagingRequirements", columnDefinition = "TEXT")
    private String packagingRequirements;
    
    @Column(name = "TransportationRequirements", columnDefinition = "TEXT")
    private String transportationRequirements;
    
    // Status and Workflow
    @Column(name = "RFQStatus", length = 20)
    private String rfqStatus = "Draft";
    
    @Column(name = "ApprovalStatus", length = 20)
    private String approvalStatus = "Pending";
    
    @Column(name = "RequiresApproval")
    private Boolean requiresApproval = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApprovalWorkflowId")
    private ApprovalWorkflows approvalWorkflow;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApprovedBy")
    private User approvedBy;
    
    @Column(name = "ApprovedDate")
    private LocalDateTime approvedDate;
    
    // Vendor Management
    @Column(name = "TotalVendorsInvited")
    private Integer totalVendorsInvited = 0;
    
    @Column(name = "QuotationsReceived")
    private Integer quotationsReceived = 0;
    
    @Column(name = "TotalItems")
    private Integer totalItems = 0;

    @Column(name = "TotalEstimatedValue", precision = 15, scale = 2)
    private BigDecimal totalEstimatedValue;
    
    @Column(name = "EvaluationStatus", length = 20)
    private String evaluationStatus = "Pending";
    
    // Financial Information
    @Column(name = "EstimatedBudget", precision = 15, scale = 2)
    private BigDecimal estimatedBudget;
    
    @Column(name = "CurrencyCode", length = 3)
    private String currencyCode = "INR";
    
    // Special Instructions
    @Column(name = "BiddingInstructions", columnDefinition = "TEXT")
    private String biddingInstructions;
    
    @Column(name = "SpecialTermsAndConditions", columnDefinition = "TEXT")
    private String specialTermsAndConditions;
    
    // Dates
    @Column(name = "SentDate")
    private LocalDateTime sentDate;
    
    @Column(name = "ClosingDate")
    private LocalDateTime closingDate;
    
    @Column(name = "EvaluationCompletedDate")
    private LocalDateTime evaluationCompletedDate;
    
    // Metadata
    @Column(name = "RFQNotes", columnDefinition = "TEXT")
    private String rfqNotes;
    
    @Column(name = "AttachmentCount")
    private Integer attachmentCount = 0;
    
    // Constructors
    public RFQs() {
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
    
    public Indents getSourceIndent() {
        return sourceIndent;
    }
    
    public void setSourceIndent(Indents sourceIndent) {
        this.sourceIndent = sourceIndent;
    }
    
    public TreeNodes getTreeNode() {
        return projectNode;
    }
    
    public void setTreeNode(TreeNodes projectNode) {
        this.projectNode = projectNode;
    }
    
    public Locations getLocation() {
        return location;
    }
    
    public void setLocation(Locations location) {
        this.location = location;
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
    
    public ApprovalWorkflows getApprovalWorkflow() {
        return approvalWorkflow;
    }
    
    public void setApprovalWorkflow(ApprovalWorkflows approvalWorkflow) {
        this.approvalWorkflow = approvalWorkflow;
    }
    
    public User getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(User approvedBy) {
        this.approvedBy = approvedBy;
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
}