package com.heptanesia.gorealla.dto.master;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemsMasterDTO extends BaseDTO {
    
    @NotBlank(message = "Item code is required")
    @Size(max = 50, message = "Item code must not exceed 50 characters")
    private String itemCode;
    
    @NotBlank(message = "Item name is required")
    @Size(max = 200, message = "Item name must not exceed 200 characters")
    private String itemName;
    
    @NotBlank(message = "Item category is required")
    private String itemCategoryId;
    private String itemCategoryName;
    
    // Basic Properties
    @Size(max = 5000, message = "Item description must not exceed 5000 characters")
    private String itemDescription;
    
    @Size(max = 5000, message = "Technical specifications must not exceed 5000 characters")
    private String technicalSpecifications;
    
    @NotBlank(message = "Base unit is required")
    private String baseUnitId;
    private String baseUnitName;
    private String baseUnitSymbol;
    
    private List<Map<String, Object>> alternateUnits;
    
    // Physical Properties
    @Size(max = 100, message = "Dimensions must not exceed 100 characters")
    private String dimensions;
    
    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    private BigDecimal weight;
    
    @DecimalMin(value = "0.0", message = "Volume cannot be negative")
    private BigDecimal volume;
    
    @Size(max = 100, message = "Material must not exceed 100 characters")
    private String material;
    
    @Size(max = 50, message = "Color must not exceed 50 characters")
    private String color;
    
    @Size(max = 50, message = "Grade must not exceed 50 characters")
    private String grade;
    
    // Standards and Compliance
    @Size(max = 50, message = "ISI standard must not exceed 50 characters")
    private String isiStandard;
    
    @Size(max = 50, message = "BIS standard must not exceed 50 characters")
    private String bisStandard;
    
    @Size(max = 1000, message = "Other standards must not exceed 1000 characters")
    private String otherStandards;
    
    @Size(max = 10, message = "HSN code must not exceed 10 characters")
    private String hsnCode;
    
    // Procurement Properties
    private Boolean isTestingRequired;
    private Boolean isSampleRequired;
    private Boolean isQRTrackingRequired;
    private Boolean isSerialNumberRequired;
    
    @Min(value = 0, message = "Shelf life cannot be negative")
    private Integer shelfLife;
    
    @DecimalMin(value = "0.001", message = "Minimum order quantity must be greater than 0")
    private BigDecimal minOrderQuantity;
    
    // Cost Information
    @DecimalMin(value = "0.0", message = "Estimated cost cannot be negative")
    private BigDecimal estimatedCost;
    
    @DecimalMin(value = "0.0", message = "Last purchase rate cannot be negative")
    private BigDecimal lastPurchaseRate;
    
    private LocalDate lastPurchaseDate;
    
    private String preferredVendorId;
    private String preferredVendorName;
    
    // Inventory Properties
    @DecimalMin(value = "0.0", message = "Reorder level cannot be negative")
    private BigDecimal reorderLevel;
    
    @DecimalMin(value = "0.0", message = "Max stock level cannot be negative")
    private BigDecimal maxStockLevel;
    
    @DecimalMin(value = "0.0", message = "Safety stock cannot be negative")
    private BigDecimal safetyStock;
    
    // Status
    private String itemStatus;
    private Boolean isSystemItem;
    
    // Metadata
    @Size(max = 5000, message = "Item notes must not exceed 5000 characters")
    private String itemNotes;
    
    private Map<String, Object> itemMetadata;
    
    // Additional computed fields
    private Boolean requiresReorder;
    private BigDecimal currentStock;
    private Integer totalVendors;
    private String lastOrderDate;
    
    // Getters and Setters
    public String getItemCode() {
        return itemCode;
    }
    
    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }
    
    public String getItemCategoryId() {
        return itemCategoryId;
    }
    
    public void setItemCategoryId(String itemCategoryId) {
        this.itemCategoryId = itemCategoryId;
    }
    
    public String getItemCategoryName() {
        return itemCategoryName;
    }
    
    public void setItemCategoryName(String itemCategoryName) {
        this.itemCategoryName = itemCategoryName;
    }
    
    public String getItemDescription() {
        return itemDescription;
    }
    
    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }
    
    public String getTechnicalSpecifications() {
        return technicalSpecifications;
    }
    
    public void setTechnicalSpecifications(String technicalSpecifications) {
        this.technicalSpecifications = technicalSpecifications;
    }
    
    public String getBaseUnitId() {
        return baseUnitId;
    }
    
    public void setBaseUnitId(String baseUnitId) {
        this.baseUnitId = baseUnitId;
    }
    
    public String getBaseUnitName() {
        return baseUnitName;
    }
    
    public void setBaseUnitName(String baseUnitName) {
        this.baseUnitName = baseUnitName;
    }
    
    public String getBaseUnitSymbol() {
        return baseUnitSymbol;
    }
    
    public void setBaseUnitSymbol(String baseUnitSymbol) {
        this.baseUnitSymbol = baseUnitSymbol;
    }
    
    public List<Map<String, Object>> getAlternateUnits() {
        return alternateUnits;
    }
    
    public void setAlternateUnits(List<Map<String, Object>> alternateUnits) {
        this.alternateUnits = alternateUnits;
    }
    
    public String getDimensions() {
        return dimensions;
    }
    
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }
    
    public BigDecimal getWeight() {
        return weight;
    }
    
    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }
    
    public BigDecimal getVolume() {
        return volume;
    }
    
    public void setVolume(BigDecimal volume) {
        this.volume = volume;
    }
    
    public String getMaterial() {
        return material;
    }
    
    public void setMaterial(String material) {
        this.material = material;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
    }
    
    public String getIsiStandard() {
        return isiStandard;
    }
    
    public void setIsiStandard(String isiStandard) {
        this.isiStandard = isiStandard;
    }
    
    public String getBisStandard() {
        return bisStandard;
    }
    
    public void setBisStandard(String bisStandard) {
        this.bisStandard = bisStandard;
    }
    
    public String getOtherStandards() {
        return otherStandards;
    }
    
    public void setOtherStandards(String otherStandards) {
        this.otherStandards = otherStandards;
    }
    
    public String getHsnCode() {
        return hsnCode;
    }
    
    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }
    
    public Boolean getIsTestingRequired() {
        return isTestingRequired;
    }
    
    public void setIsTestingRequired(Boolean isTestingRequired) {
        this.isTestingRequired = isTestingRequired;
    }
    
    public Boolean getIsSampleRequired() {
        return isSampleRequired;
    }
    
    public void setIsSampleRequired(Boolean isSampleRequired) {
        this.isSampleRequired = isSampleRequired;
    }
    
    public Boolean getIsQRTrackingRequired() {
        return isQRTrackingRequired;
    }
    
    public void setIsQRTrackingRequired(Boolean isQRTrackingRequired) {
        this.isQRTrackingRequired = isQRTrackingRequired;
    }
    
    public Boolean getIsSerialNumberRequired() {
        return isSerialNumberRequired;
    }
    
    public void setIsSerialNumberRequired(Boolean isSerialNumberRequired) {
        this.isSerialNumberRequired = isSerialNumberRequired;
    }
    
    public Integer getShelfLife() {
        return shelfLife;
    }
    
    public void setShelfLife(Integer shelfLife) {
        this.shelfLife = shelfLife;
    }
    
    public BigDecimal getMinOrderQuantity() {
        return minOrderQuantity;
    }
    
    public void setMinOrderQuantity(BigDecimal minOrderQuantity) {
        this.minOrderQuantity = minOrderQuantity;
    }
    
    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }
    
    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }
    
    public BigDecimal getLastPurchaseRate() {
        return lastPurchaseRate;
    }
    
    public void setLastPurchaseRate(BigDecimal lastPurchaseRate) {
        this.lastPurchaseRate = lastPurchaseRate;
    }
    
    public LocalDate getLastPurchaseDate() {
        return lastPurchaseDate;
    }
    
    public void setLastPurchaseDate(LocalDate lastPurchaseDate) {
        this.lastPurchaseDate = lastPurchaseDate;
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
    
    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }
    
    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
    
    public BigDecimal getMaxStockLevel() {
        return maxStockLevel;
    }
    
    public void setMaxStockLevel(BigDecimal maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }
    
    public BigDecimal getSafetyStock() {
        return safetyStock;
    }
    
    public void setSafetyStock(BigDecimal safetyStock) {
        this.safetyStock = safetyStock;
    }
    
    public String getItemStatus() {
        return itemStatus;
    }
    
    public void setItemStatus(String itemStatus) {
        this.itemStatus = itemStatus;
    }
    
    public Boolean getIsSystemItem() {
        return isSystemItem;
    }
    
    public void setIsSystemItem(Boolean isSystemItem) {
        this.isSystemItem = isSystemItem;
    }
    
    public String getItemNotes() {
        return itemNotes;
    }
    
    public void setItemNotes(String itemNotes) {
        this.itemNotes = itemNotes;
    }
    
    public Map<String, Object> getItemMetadata() {
        return itemMetadata;
    }
    
    public void setItemMetadata(Map<String, Object> itemMetadata) {
        this.itemMetadata = itemMetadata;
    }
    
    public Boolean getRequiresReorder() {
        return requiresReorder;
    }
    
    public void setRequiresReorder(Boolean requiresReorder) {
        this.requiresReorder = requiresReorder;
    }
    
    public BigDecimal getCurrentStock() {
        return currentStock;
    }
    
    public void setCurrentStock(BigDecimal currentStock) {
        this.currentStock = currentStock;
    }
    
    public Integer getTotalVendors() {
        return totalVendors;
    }
    
    public void setTotalVendors(Integer totalVendors) {
        this.totalVendors = totalVendors;
    }
    
    public String getLastOrderDate() {
        return lastOrderDate;
    }
    
    public void setLastOrderDate(String lastOrderDate) {
        this.lastOrderDate = lastOrderDate;
    }
}