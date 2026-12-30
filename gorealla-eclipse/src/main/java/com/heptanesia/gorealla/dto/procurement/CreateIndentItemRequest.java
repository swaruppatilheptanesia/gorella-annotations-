package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateIndentItemRequest {
    
    // Item Information - Either itemMasterId OR customItemName is required
    private String itemMasterId; // NULL if custom item not in master
    
    @Size(max = 200, message = "Custom item name must not exceed 200 characters")
    private String customItemName; // For items not in master catalog
    
    @Size(max = 5000, message = "Custom item description must not exceed 5000 characters")
    private String customItemDescription;
    
    @Size(max = 5000, message = "Item specifications must not exceed 5000 characters")
    private String itemSpecifications; // Additional specs beyond master
    
    // Quantity and Units
    @NotNull(message = "Required quantity is mandatory")
    @DecimalMin(value = "0.001", message = "Required quantity must be greater than 0")
    private BigDecimal requiredQuantity;
    
    @NotBlank(message = "Unit is required")
    // @Size(max = 20, message = "Unit must not exceed 20 characters")
    private String unit;
    
    @Size(max = 20, message = "Alternate unit must not exceed 20 characters")
    private String alternateUnit;
    
    @DecimalMin(value = "0.0", message = "Alternate quantity cannot be negative")
    private BigDecimal alternateQuantity;
    
    // Quality and Testing Requirements
    @Size(max = 5000, message = "Quality specifications must not exceed 5000 characters")
    private String qualitySpecifications;
    
    private Boolean isTestingRequired = false;
    
    @Size(max = 5000, message = "Testing requirements must not exceed 5000 characters")
    private String testingRequirements;
    
    private Boolean isSampleRequired = false;
    
    @DecimalMin(value = "0.0", message = "Sample quantity cannot be negative")
    private BigDecimal sampleQuantity;
    
    // Preferred Vendor and Estimates
    private String preferredVendorId;
    
    @DecimalMin(value = "0.0", message = "Estimated rate cannot be negative")
    private BigDecimal estimatedRate;
    
    @DecimalMin(value = "0.0", message = "Estimated amount cannot be negative")
    private BigDecimal estimatedAmount;
    
    // Technical Requirements
    private Boolean technicalDrawingRequired = false;
    
    @Size(max = 500, message = "Technical drawing path must not exceed 500 characters")
    private String technicalDrawingPath;
    
    @Size(max = 100, message = "Brand preference must not exceed 100 characters")
    private String brandPreference;
    
    @Size(max = 50, message = "Grade preference must not exceed 50 characters")
    private String gradePreference;
    
    private Boolean isExactSpecRequired = false; // Can alternatives be considered
    
    // Timeline
    private LocalDate requiredByDate;
    
    private Boolean isUrgentItem = false;
    
    // Purpose and Justification
    @Size(max = 5000, message = "Purpose of item must not exceed 5000 characters")
    private String purposeOfItem;
    
    @Size(max = 5000, message = "Consumption plan must not exceed 5000 characters")
    private String consumptionPlan; // How will this item be used
    
    // Metadata
    @Size(max = 5000, message = "Item notes must not exceed 5000 characters")
    private String itemNotes;
    
    // Constructors
    public CreateIndentItemRequest() {
    }
    
    // Custom validation method
    @AssertTrue(message = "Either itemMasterId or customItemName must be provided")
    public boolean isValidItemIdentification() {
        return (itemMasterId != null && !itemMasterId.trim().isEmpty()) ||
               (customItemName != null && !customItemName.trim().isEmpty());
    }
    
    // Getters and Setters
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
}