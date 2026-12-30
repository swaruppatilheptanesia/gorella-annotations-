package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RFQItemDTO extends BaseDTO {
    
    private String rfqId;
    private String rfqNumber;
    private Integer lineNumber;
    
    // Source Information
    private String sourceIndentItemId;
    private String itemMasterId;
    private String customItemName;
    private String customItemDescription;
    
    // Item Specifications
    private String itemName;
    private String itemCode;
    private String itemSpecifications;
    private String technicalSpecifications;
    private String qualityRequirements;
    
    // Quantity Requirements
    private BigDecimal requiredQuantity;
    private String unit;
    private String alternateUnit;
    private BigDecimal alternateQuantity;
    
    // Quality and Testing
    private Boolean isTestingRequired;
    private String testingRequirements;
    private Boolean isSampleRequired;
    private BigDecimal sampleQuantity;
    private LocalDate sampleDeadline;
    
    // Commercial Requirements
    private BigDecimal estimatedUnitPrice;
    private BigDecimal maxBudgetRate;
    
    // Technical Requirements
    private String brandPreference;
    private String gradeRequirement;
    private Boolean isAlternativeAllowed;
    private String technicalDrawingPath;
    
    // Delivery Requirements
    private LocalDate requiredByDate;
    private Boolean partialDeliveryAllowed;
    private String deliveryInstructions;
    
    // Evaluation Criteria
    private String evaluationCriteria;
    
    // Status
    private String itemStatus;
    private Integer quotationsReceivedCount;
    
    // Metadata
    private String itemNotes;
    
    // Constructors
    public RFQItemDTO() {
        super();
    }
    
    // Getters and Setters
    public String getRfqId() {
        return rfqId;
    }
    
    public void setRfqId(String rfqId) {
        this.rfqId = rfqId;
    }
    
    public String getRfqNumber() {
        return rfqNumber;
    }
    
    public void setRfqNumber(String rfqNumber) {
        this.rfqNumber = rfqNumber;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }
    
    public String getSourceIndentItemId() {
        return sourceIndentItemId;
    }
    
    public void setSourceIndentItemId(String sourceIndentItemId) {
        this.sourceIndentItemId = sourceIndentItemId;
    }
    
    public String getItemMasterId() {
        return itemMasterId;
    }
    
    public void setItemMasterId(String itemMasterId) {
        this.itemMasterId = itemMasterId;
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
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public String getItemCode() {
        return itemCode;
    }
    
    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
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
    
    public LocalDate getSampleDeadline() {
        return sampleDeadline;
    }
    
    public void setSampleDeadline(LocalDate sampleDeadline) {
        this.sampleDeadline = sampleDeadline;
    }
    
    public BigDecimal getEstimatedUnitPrice() {
        return estimatedUnitPrice;
    }
    
    public void setEstimatedUnitPrice(BigDecimal estimatedUnitPrice) {
        this.estimatedUnitPrice = estimatedUnitPrice;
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
    
    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }
    
    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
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