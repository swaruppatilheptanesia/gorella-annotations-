package com.heptanesia.gorealla.model.procurement;

import com.heptanesia.gorealla.model.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "RFQItems", indexes = {
    @Index(name = "uk_rfq_line", columnList = "RFQId,LineNumber", unique = true),
    @Index(name = "idx_rfq_items", columnList = "RFQId,LineNumber"),
    @Index(name = "idx_source_indent_item", columnList = "SourceIndentItemId"),
    @Index(name = "idx_item_master", columnList = "ItemMasterId"),
    @Index(name = "idx_item_status", columnList = "ItemStatus,RequiredDeliveryDate"),
    @Index(name = "idx_testing_requirements", columnList = "IsTestingRequired,IsSampleRequired"),
    @Index(name = "idx_quotation_status", columnList = "QuotationsReceivedCount")
})
public class RFQItems extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RFQId", nullable = false)
    private RFQs rfq;
    
    @Column(name = "LineNumber", nullable = false)
    private Integer lineNumber;
    
    // Source Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SourceIndentItemId")
    private IndentItems sourceIndentItem;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ItemMasterId")
    private ItemsMaster itemMaster;
    
    @Column(name = "CustomItemName", length = 200)
    private String customItemName;
    
    @Column(name = "CustomItemDescription", columnDefinition = "TEXT")
    private String customItemDescription;
    
    // Item Specifications
    @Column(name = "ItemSpecifications", columnDefinition = "TEXT")
    private String itemSpecifications;
    
    @Column(name = "TechnicalSpecifications", columnDefinition = "TEXT")
    private String technicalSpecifications;
    
    @Column(name = "QualityRequirements", columnDefinition = "TEXT")
    private String qualityRequirements;
    
    // Quantity Requirements
    @Column(name = "RequiredQuantity", precision = 12, scale = 3, nullable = false)
    private BigDecimal requiredQuantity;
    
    @Column(name = "Unit", length = 20, nullable = false)
    private String unit;
    
    @Column(name = "AlternateUnit", length = 20)
    private String alternateUnit;
    
    @Column(name = "AlternateQuantity", precision = 12, scale = 3)
    private BigDecimal alternateQuantity;
    
    // Quality and Testing
    @Column(name = "IsTestingRequired")
    private Boolean isTestingRequired = false;
    
    @Column(name = "TestingDetails", columnDefinition = "TEXT")
    private String testingDetails;
    
    @Column(name = "IsSampleRequired")
    private Boolean isSampleRequired = false;
    
    @Column(name = "SampleQuantity", precision = 12, scale = 3)
    private BigDecimal sampleQuantity;
    
    @Column(name = "SampleDeadline")
    private LocalDate sampleDeadline;
    
    // Commercial Requirements
    @Column(name = "EstimatedRate", precision = 15, scale = 2)
    private BigDecimal estimatedRate;
    
    @Column(name = "MaxBudgetRate", precision = 15, scale = 2)
    private BigDecimal maxBudgetRate;
    
    // Technical Requirements
    @Column(name = "BrandPreference", length = 100)
    private String brandPreference;
    
    @Column(name = "GradeRequirement", length = 50)
    private String gradeRequirement;
    
    @Column(name = "IsAlternativeAllowed")
    private Boolean isAlternativeAllowed = true;
    
    @Column(name = "TechnicalDrawingPath", length = 500)
    private String technicalDrawingPath;
    
    // Delivery Requirements
    @Column(name = "RequiredDeliveryDate")
    private LocalDate requiredDeliveryDate;
    
    @Column(name = "PartialDeliveryAllowed")
    private Boolean partialDeliveryAllowed = true;
    
    @Column(name = "DeliveryInstructions", columnDefinition = "TEXT")
    private String deliveryInstructions;
    
    // Evaluation Criteria
    @Column(name = "EvaluationCriteria", columnDefinition = "TEXT")
    private String evaluationCriteria;
    
    // Status
    @Column(name = "ItemStatus", length = 20)
    private String itemStatus = "Active";
    
    @Column(name = "QuotationsReceivedCount")
    private Integer quotationsReceivedCount = 0;
    
    // Metadata
    @Column(name = "ItemNotes", columnDefinition = "TEXT")
    private String itemNotes;
    
    // Constructors
    public RFQItems() {
        super();
    }
    
    // Getters and Setters
    public RFQs getRfq() {
        return rfq;
    }
    
    public void setRfq(RFQs rfq) {
        this.rfq = rfq;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }
    
    public IndentItems getSourceIndentItem() {
        return sourceIndentItem;
    }
    
    public void setSourceIndentItem(IndentItems sourceIndentItem) {
        this.sourceIndentItem = sourceIndentItem;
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
    
    public String getTechnicalSpecifications() {
        return technicalSpecifications;
    }
    
    public void setTechnicalSpecifications(String technicalSpecifications) {
        this.technicalSpecifications = technicalSpecifications;
    }
    
    public String getQualityRequirements() {
        return qualityRequirements;
    }
    
    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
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
    
    public Boolean getIsTestingRequired() {
        return isTestingRequired;
    }
    
    public void setIsTestingRequired(Boolean isTestingRequired) {
        this.isTestingRequired = isTestingRequired;
    }
    
    public String getTestingDetails() {
        return testingDetails;
    }
    
    public void setTestingDetails(String testingDetails) {
        this.testingDetails = testingDetails;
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
    
    public LocalDate getSampleDeadline() {
        return sampleDeadline;
    }
    
    public void setSampleDeadline(LocalDate sampleDeadline) {
        this.sampleDeadline = sampleDeadline;
    }
    
    public BigDecimal getEstimatedRate() {
        return estimatedRate;
    }
    
    public void setEstimatedRate(BigDecimal estimatedRate) {
        this.estimatedRate = estimatedRate;
    }
    
    public BigDecimal getMaxBudgetRate() {
        return maxBudgetRate;
    }
    
    public void setMaxBudgetRate(BigDecimal maxBudgetRate) {
        this.maxBudgetRate = maxBudgetRate;
    }
    
    public String getBrandPreference() {
        return brandPreference;
    }
    
    public void setBrandPreference(String brandPreference) {
        this.brandPreference = brandPreference;
    }
    
    public String getGradeRequirement() {
        return gradeRequirement;
    }
    
    public void setGradeRequirement(String gradeRequirement) {
        this.gradeRequirement = gradeRequirement;
    }
    
    public Boolean getIsAlternativeAllowed() {
        return isAlternativeAllowed;
    }
    
    public void setIsAlternativeAllowed(Boolean isAlternativeAllowed) {
        this.isAlternativeAllowed = isAlternativeAllowed;
    }
    
    public String getTechnicalDrawingPath() {
        return technicalDrawingPath;
    }
    
    public void setTechnicalDrawingPath(String technicalDrawingPath) {
        this.technicalDrawingPath = technicalDrawingPath;
    }
    
    public LocalDate getRequiredDeliveryDate() {
        return requiredDeliveryDate;
    }
    
    public void setRequiredDeliveryDate(LocalDate requiredDeliveryDate) {
        this.requiredDeliveryDate = requiredDeliveryDate;
    }
    
    public Boolean getPartialDeliveryAllowed() {
        return partialDeliveryAllowed;
    }
    
    public void setPartialDeliveryAllowed(Boolean partialDeliveryAllowed) {
        this.partialDeliveryAllowed = partialDeliveryAllowed;
    }
    
    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }
    
    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }
    
    public String getEvaluationCriteria() {
        return evaluationCriteria;
    }
    
    public void setEvaluationCriteria(String evaluationCriteria) {
        this.evaluationCriteria = evaluationCriteria;
    }
    
    public String getItemStatus() {
        return itemStatus;
    }
    
    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }
    
    public Integer getQuotationsReceivedCount() {
        return quotationsReceivedCount;
    }
    
    public void setQuotationsReceivedCount(Integer quotationsReceivedCount) {
        this.quotationsReceivedCount = quotationsReceivedCount;
    }
    
    public String getItemNotes() {
        return itemNotes;
    }
    
    public void setItemNotes(String itemNotes) {
        this.itemNotes = itemNotes;
    }
}