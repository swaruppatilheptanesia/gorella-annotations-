package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class IndentItemsDTO {
    
    private String recCode;
    private String indentId;
    private Integer lineNumber;
    
    // Item Information
    private String itemMasterId;
    private String itemName;
    private String itemCode;
    private String itemDescription;
    private String customItemName;
    private String customItemDescription;
    private String itemSpecifications;
    
    // Quantity and Units
    private BigDecimal requiredQuantity;
    private String unit;
    private String alternateUnit;
    private BigDecimal alternateQuantity;
    
    // Quality and Testing Requirements
    private String qualitySpecifications;
    private Boolean isTestingRequired;
    private String testingRequirements;
    private Boolean isSampleRequired;
    private BigDecimal sampleQuantity;
    
    // Preferred Vendor and Estimates
    private String preferredVendorId;
    private String preferredVendorName;
    private BigDecimal estimatedRate;
    private BigDecimal estimatedAmount;
    
    // Technical Requirements
    private Boolean technicalDrawingRequired;
    private String technicalDrawingPath;
    private String brandPreference;
    private String gradePreference;
    private Boolean isExactSpecRequired;
    
    // Timeline
    private LocalDate requiredByDate;
    private Boolean isUrgentItem;
    
    // Procurement Tracking
    private String processingStatus;
    private BigDecimal quantityOrdered;
    private BigDecimal quantityReceived;
    private BigDecimal quantityPending;
    
    // Approval
    private Boolean isApproved;
    private BigDecimal approvedQuantity;
    private String approvalNotes;
    
    // Purpose and Justification
    private String purposeOfItem;
    private String consumptionPlan;
    
    // Metadata
    private String itemNotes;
    private Map<String, Object> lineItemMetadata;
    
    // Audit fields
    private Boolean activeFlag;
    private LocalDateTime insertDate;
    private LocalDateTime updateDate;
    
    // Computed fields
    private BigDecimal pendingQuantity;
    private BigDecimal receivedPercentage;
    private Boolean isFullyReceived;
    private Boolean requiresApproval;
    private String itemCategory;
    private String itemCategoryName;
    
    // Constructors
    public IndentItemsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getIndentId() {
        return indentId;
    }
    
    public void setIndentId(String indentId) {
        this.indentId = indentId;
    }
    
    public Integer getLineNumber() {
        return lineNumber;
    }
    
    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }
    
    public String getItemMasterId() {
        return itemMasterId;
    }
    
    public void setItemMasterId(String itemMasterId) {
        this.itemMasterId = itemMasterId;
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
    
    public String getItemDescription() {
        return itemDescription;
    }
    
    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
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
    
    public String getPreferredVendorId() {
        return preferredVendorId;
    }
    
    public void setPreferredVendorId(String preferredVendorId) {
        this.preferredVendorId = preferredVendorId;
    }
    
    public String getPreferredVendorName() {
        return preferredVendorName;
    }
    
    public void setPreferredVendorName(String preferredVendorName) {
        this.preferredVendorName = preferredVendorName;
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
    
    public Map<String, Object> getLineItemMetadata() {
        return lineItemMetadata;
    }
    
    public void setLineItemMetadata(Map<String, Object> lineItemMetadata) {
        this.lineItemMetadata = lineItemMetadata;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
    
    public BigDecimal getPendingQuantity() {
        return pendingQuantity;
    }
    
    public void setPendingQuantity(BigDecimal pendingQuantity) {
        this.pendingQuantity = pendingQuantity;
    }
    
    public BigDecimal getReceivedPercentage() {
        return receivedPercentage;
    }
    
    public void setReceivedPercentage(BigDecimal receivedPercentage) {
        this.receivedPercentage = receivedPercentage;
    }
    
    public Boolean getIsFullyReceived() {
        return isFullyReceived;
    }
    
    public void setIsFullyReceived(Boolean isFullyReceived) {
        this.isFullyReceived = isFullyReceived;
    }
    
    public Boolean getRequiresApproval() {
        return requiresApproval;
    }
    
    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
    
    public String getItemCategory() {
        return itemCategory;
    }
    
    public void setItemCategory(String itemCategory) {
        this.itemCategory = itemCategory;
    }
    
    public String getItemCategoryName() {
        return itemCategoryName;
    }
    
    public void setItemCategoryName(String itemCategoryName) {
        this.itemCategoryName = itemCategoryName;
    }
}