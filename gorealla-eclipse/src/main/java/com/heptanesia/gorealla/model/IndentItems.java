package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "IndentItems", indexes = {
    @Index(name = "uk_indent_line", columnList = "IndentId,LineNumber", unique = true),
    @Index(name = "idx_indent_items", columnList = "IndentId,LineNumber"),
    @Index(name = "idx_item_master", columnList = "ItemMasterId,ProcessingStatus"),
    @Index(name = "idx_processing_status", columnList = "ProcessingStatus,RequiredByDate"),
    @Index(name = "idx_preferred_vendor", columnList = "PreferredVendorId"),
    @Index(name = "idx_testing_requirements", columnList = "IsTestingRequired,IsSampleRequired"),
    @Index(name = "idx_urgent_items", columnList = "IsUrgentItem,RequiredByDate"),
    @Index(name = "idx_approval_status", columnList = "IsApproved,ProcessingStatus")
})
public class IndentItems extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IndentId", nullable = false)
    private Indents indent;
    
    @Column(name = "LineNumber", nullable = false)
    private Integer lineNumber;
    
    // Item Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ItemMasterId")
    private ItemsMaster itemMaster; // NULL if custom item not in master
    
    @Column(name = "CustomItemName", length = 200)
    private String customItemName; // For items not in master catalog
    
    @Column(name = "CustomItemDescription", columnDefinition = "TEXT")
    private String customItemDescription;
    
    @Column(name = "ItemSpecifications", columnDefinition = "TEXT")
    private String itemSpecifications; // Additional specs beyond master
    
    // Quantity and Units
    @Column(name = "RequiredQuantity", precision = 12, scale = 3, nullable = false)
    private BigDecimal requiredQuantity;
    
    @Column(name = "Unit", length = 20, nullable = false)
    private String unit;
    
    @Column(name = "AlternateUnit", length = 20)
    private String alternateUnit;
    
    @Column(name = "AlternateQuantity", precision = 12, scale = 3)
    private BigDecimal alternateQuantity;
    
    // Quality and Testing Requirements
    @Column(name = "QualitySpecifications", columnDefinition = "TEXT")
    private String qualitySpecifications;
    
    @Column(name = "IsTestingRequired")
    private Boolean isTestingRequired = false;
    
    @Column(name = "TestingRequirements", columnDefinition = "TEXT")
    private String testingRequirements;
    
    @Column(name = "IsSampleRequired")
    private Boolean isSampleRequired = false;
    
    @Column(name = "SampleQuantity", precision = 12, scale = 3)
    private BigDecimal sampleQuantity;
    
    // Preferred Vendor and Estimates
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PreferredVendorId")
    private Vendors preferredVendor;
    
    @Column(name = "EstimatedRate", precision = 15, scale = 2)
    private BigDecimal estimatedRate;
    
    @Column(name = "EstimatedAmount", precision = 15, scale = 2)
    private BigDecimal estimatedAmount;
    
    // Technical Requirements
    @Column(name = "TechnicalDrawingRequired")
    private Boolean technicalDrawingRequired = false;
    
    @Column(name = "TechnicalDrawingPath", length = 500)
    private String technicalDrawingPath;
    
    @Column(name = "BrandPreference", length = 100)
    private String brandPreference;
    
    @Column(name = "GradePreference", length = 50)
    private String gradePreference;
    
    @Column(name = "IsExactSpecRequired")
    private Boolean isExactSpecRequired = false; // Can alternatives be considered
    
    // Timeline
    @Column(name = "RequiredByDate")
    private LocalDate requiredByDate;
    
    @Column(name = "IsUrgentItem")
    private Boolean isUrgentItem = false;
    
    // Procurement Tracking
    @Column(name = "ProcessingStatus", length = 30)
    private String processingStatus = "Pending"; // Pending, InRFQ, Quoted, Ordered, Received, Closed
    
    @Column(name = "QuantityOrdered", precision = 12, scale = 3)
    private BigDecimal quantityOrdered = BigDecimal.ZERO;
    
    @Column(name = "QuantityReceived", precision = 12, scale = 3)
    private BigDecimal quantityReceived = BigDecimal.ZERO;
    
    @Column(name = "QuantityPending", precision = 12, scale = 3)
    private BigDecimal quantityPending = BigDecimal.ZERO;
    
    // Approval
    @Column(name = "IsApproved")
    private Boolean isApproved = false;
    
    @Column(name = "ApprovedQuantity", precision = 12, scale = 3)
    private BigDecimal approvedQuantity;
    
    @Column(name = "ApprovalNotes", columnDefinition = "TEXT")
    private String approvalNotes;
    
    // Purpose and Justification
    @Column(name = "PurposeOfItem", columnDefinition = "TEXT")
    private String purposeOfItem;
    
    @Column(name = "ConsumptionPlan", columnDefinition = "TEXT")
    private String consumptionPlan; // How will this item be used
    
    // Metadata
    @Column(name = "ItemNotes", columnDefinition = "TEXT")
    private String itemNotes;
    
    @Column(name = "LineItemMetadata", columnDefinition = "JSON")
    private String lineItemMetadata;
    
    // Constructors
    public IndentItems() {
        super();
    }
    
    // Getters and Setters
    public Indents getIndent() {
        return indent;
    }
    
    public void setIndent(Indents indent) {
        this.indent = indent;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }
    
    public ItemsMaster getItemMaster() {
        return itemMaster;
    }
    
    public void setItemMaster(ItemsMaster itemMaster) {
        this.itemMaster = itemMaster;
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
    
    public String getItemSpecifications() {
        return itemSpecifications;
    }
    
    public void setItemSpecifications(String itemSpecifications) {
        this.itemSpecifications = itemSpecifications;
    }
    
    public BigDecimal getRequiredQuantity() {
        return requiredQuantity;
    }
    
    public void setRequiredQuantity(BigDecimal requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public String getAlternateUnit() {
        return alternateUnit;
    }
    
    public void setAlternateUnit(String alternateUnit) {
        this.alternateUnit = alternateUnit;
    }
    
    public BigDecimal getAlternateQuantity() {
        return alternateQuantity;
    }
    
    public void setAlternateQuantity(BigDecimal alternateQuantity) {
        this.alternateQuantity = alternateQuantity;
    }
    
    public String getQualitySpecifications() {
        return qualitySpecifications;
    }
    
    public void setQualitySpecifications(String qualitySpecifications) {
        this.qualitySpecifications = qualitySpecifications;
    }
    
    public Boolean getIsTestingRequired() {
        return isTestingRequired;
    }
    
    public void setIsTestingRequired(Boolean isTestingRequired) {
        this.isTestingRequired = isTestingRequired;
    }
    
    public String getTestingRequirements() {
        return testingRequirements;
    }
    
    public void setTestingRequirements(String testingRequirements) {
        this.testingRequirements = testingRequirements;
    }
    
    public Boolean getIsSampleRequired() {
        return isSampleRequired;
    }
    
    public void setIsSampleRequired(Boolean isSampleRequired) {
        this.isSampleRequired = isSampleRequired;
    }
    
    public BigDecimal getSampleQuantity() {
        return sampleQuantity;
    }
    
    public void setSampleQuantity(BigDecimal sampleQuantity) {
        this.sampleQuantity = sampleQuantity;
    }
    
    public Vendors getPreferredVendor() {
        return preferredVendor;
    }
    
    public void setPreferredVendor(Vendors preferredVendor) {
        this.preferredVendor = preferredVendor;
    }
    
    public BigDecimal getEstimatedRate() {
        return estimatedRate;
    }
    
    public void setEstimatedRate(BigDecimal estimatedRate) {
        this.estimatedRate = estimatedRate;
    }
    
    public BigDecimal getEstimatedAmount() {
        return estimatedAmount;
    }
    
    public void setEstimatedAmount(BigDecimal estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }
    
    public Boolean getTechnicalDrawingRequired() {
        return technicalDrawingRequired;
    }
    
    public void setTechnicalDrawingRequired(Boolean technicalDrawingRequired) {
        this.technicalDrawingRequired = technicalDrawingRequired;
    }
    
    public String getTechnicalDrawingPath() {
        return technicalDrawingPath;
    }
    
    public void setTechnicalDrawingPath(String technicalDrawingPath) {
        this.technicalDrawingPath = technicalDrawingPath;
    }
    
    public String getBrandPreference() {
        return brandPreference;
    }
    
    public void setBrandPreference(String brandPreference) {
        this.brandPreference = brandPreference;
    }
    
    public String getGradePreference() {
        return gradePreference;
    }
    
    public void setGradePreference(String gradePreference) {
        this.gradePreference = gradePreference;
    }
    
    public Boolean getIsExactSpecRequired() {
        return isExactSpecRequired;
    }
    
    public void setIsExactSpecRequired(Boolean isExactSpecRequired) {
        this.isExactSpecRequired = isExactSpecRequired;
    }
    
    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }
    
    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
    }
    
    public Boolean getIsUrgentItem() {
        return isUrgentItem;
    }
    
    public void setIsUrgentItem(Boolean isUrgentItem) {
        this.isUrgentItem = isUrgentItem;
    }
    
    public String getProcessingStatus() {
        return processingStatus;
    }
    
    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }
    
    public BigDecimal getQuantityOrdered() {
        return quantityOrdered;
    }
    
    public void setQuantityOrdered(BigDecimal quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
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
    
    public Boolean getIsApproved() {
        return isApproved;
    }
    
    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }
    
    public BigDecimal getApprovedQuantity() {
        return approvedQuantity;
    }
    
    public void setApprovedQuantity(BigDecimal approvedQuantity) {
        this.approvedQuantity = approvedQuantity;
    }
    
    public String getApprovalNotes() {
        return approvalNotes;
    }
    
    public void setApprovalNotes(String approvalNotes) {
        this.approvalNotes = approvalNotes;
    }
    
    public String getPurposeOfItem() {
        return purposeOfItem;
    }
    
    public void setPurposeOfItem(String purposeOfItem) {
        this.purposeOfItem = purposeOfItem;
    }
    
    public String getConsumptionPlan() {
        return consumptionPlan;
    }
    
    public void setConsumptionPlan(String consumptionPlan) {
        this.consumptionPlan = consumptionPlan;
    }
    
    public String getItemNotes() {
        return itemNotes;
    }
    
    public void setItemNotes(String itemNotes) {
        this.itemNotes = itemNotes;
    }
    
    public String getLineItemMetadata() {
        return lineItemMetadata;
    }
    
    public void setLineItemMetadata(String lineItemMetadata) {
        this.lineItemMetadata = lineItemMetadata;
    }
    
    // Helper methods
    public String getIndentId() {
        return indent != null ? indent.getRecCode() : null;
    }
    
    public String getItemMasterId() {
        return itemMaster != null ? itemMaster.getRecCode() : null;
    }
    
    public String getPreferredVendorId() {
        return preferredVendor != null ? preferredVendor.getRecCode() : null;
    }
    
    public String getItemName() {
        if (itemMaster != null) {
            return itemMaster.getItemName();
        }
        return customItemName;
    }
    
    public String getItemDescription() {
        if (itemMaster != null) {
            return itemMaster.getItemDescription();
        }
        return customItemDescription;
    }
}