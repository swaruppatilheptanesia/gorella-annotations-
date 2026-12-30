package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ItemsMaster", indexes = {
    @Index(name = "uk_item_code", columnList = "ItemCode", unique = true),
    @Index(name = "idx_item_category", columnList = "ItemCategoryId,ItemStatus"),
    @Index(name = "idx_item_name", columnList = "ItemName"),
    @Index(name = "idx_hsn_code", columnList = "HSNCode"),
    @Index(name = "idx_testing_requirements", columnList = "IsTestingRequired,IsSampleRequired,IsQRTrackingRequired"),
    @Index(name = "idx_preferred_vendor", columnList = "PreferredVendorId"),
    @Index(name = "idx_item_status", columnList = "ItemStatus,ActiveFlag"),
    @Index(name = "idx_item_search", columnList = "ItemName,ItemStatus,ActiveFlag"),
    @Index(name = "idx_material_grade", columnList = "Material,Grade"),
    @Index(name = "idx_reorder_level", columnList = "ReorderLevel,ItemStatus")
})
public class ItemsMaster extends BaseEntity {
    
    @Column(name = "ItemCode", length = 50, nullable = false, unique = true)
    private String itemCode;
    
    @Column(name = "ItemName", length = 200, nullable = false)
    private String itemName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ItemCategoryId", nullable = false)
    private ItemCategories itemCategory;
    
    // Basic Properties
    @Column(name = "ItemDescription", columnDefinition = "TEXT")
    private String itemDescription;
    
    @Column(name = "TechnicalSpecifications", columnDefinition = "TEXT")
    private String technicalSpecifications;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BaseUnitId", nullable = false)
    private UnitsMaster baseUnit;
    
    @Column(name = "AlternateUnits", columnDefinition = "JSON")
    private String alternateUnits;
    
    // Physical Properties
    @Column(name = "Dimensions", length = 100)
    private String dimensions;
    
    @Column(name = "Weight", precision = 10, scale = 3)
    private BigDecimal weight;
    
    @Column(name = "Volume", precision = 10, scale = 3)
    private BigDecimal volume;
    
    @Column(name = "Material", length = 100)
    private String material;
    
    @Column(name = "Color", length = 50)
    private String color;
    
    @Column(name = "Grade", length = 50)
    private String grade;
    
    // Standards and Compliance
    @Column(name = "ISIStandard", length = 50)
    private String isiStandard;
    
    @Column(name = "BISStandard", length = 50)
    private String bisStandard;
    
    @Column(name = "OtherStandards", columnDefinition = "TEXT")
    private String otherStandards;
    
    @Column(name = "HSNCode", length = 10)
    private String hsnCode;
    
    // Procurement Properties
    @Column(name = "IsTestingRequired")
    private Boolean isTestingRequired = false;
    
    @Column(name = "IsSampleRequired")
    private Boolean isSampleRequired = false;
    
    @Column(name = "IsQRTrackingRequired")
    private Boolean isQRTrackingRequired = false;
    
    @Column(name = "IsSerialNumberRequired")
    private Boolean isSerialNumberRequired = false;
    
    @Column(name = "ShelfLife")
    private Integer shelfLife;
    
    @Column(name = "MinOrderQuantity", precision = 10, scale = 3)
    private BigDecimal minOrderQuantity = BigDecimal.ONE;
    
    // Cost Information
    @Column(name = "EstimatedCost", precision = 15, scale = 2)
    private BigDecimal estimatedCost;
    
    @Column(name = "LastPurchaseRate", precision = 15, scale = 2)
    private BigDecimal lastPurchaseRate;
    
    @Column(name = "LastPurchaseDate")
    private LocalDate lastPurchaseDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PreferredVendorId")
    private Vendors preferredVendor;
    
    // Inventory Properties
    @Column(name = "ReorderLevel", precision = 10, scale = 3)
    private BigDecimal reorderLevel = BigDecimal.ZERO;
    
    @Column(name = "MaxStockLevel", precision = 10, scale = 3)
    private BigDecimal maxStockLevel;
    
    @Column(name = "SafetyStock", precision = 10, scale = 3)
    private BigDecimal safetyStock = BigDecimal.ZERO;
    
    // Status
    @Column(name = "ItemStatus", length = 20)
    private String itemStatus = "Active";
    
    @Column(name = "IsSystemItem")
    private Boolean isSystemItem = false;
    
    // Metadata
    @Column(name = "ItemNotes", columnDefinition = "TEXT")
    private String itemNotes;
    
    @Column(name = "ItemMetadata", columnDefinition = "JSON")
    private String itemMetadata;
    
    // Constructors
    public ItemsMaster() {
        super();
    }
    
    // Helper methods
    public String getItemCategoryId() {
        return itemCategory != null ? itemCategory.getRecCode() : null;
    }
    
    public String getPreferredVendorId() {
        return preferredVendor != null ? preferredVendor.getRecCode() : null;
    }
    
    public String getBaseUnitId() {
        return baseUnit != null ? baseUnit.getRecCode() : null;
    }
    
    public String getBaseUnitName() {
        return baseUnit != null ? baseUnit.getUnitName() : null;
    }
    
    public String getBaseUnitSymbol() {
        return baseUnit != null ? baseUnit.getUnitSymbol() : null;
    }
    
    public String getItemCategoryName() {
        return itemCategory != null ? itemCategory.getCategoryName() : null;
    }
    
    public String getPreferredVendorName() {
        return preferredVendor != null ? preferredVendor.getCompanyName() : null;
    }
    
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
    
    public ItemCategories getItemCategory() {
        return itemCategory;
    }
    
    public void setItemCategory(ItemCategories itemCategory) {
        this.itemCategory = itemCategory;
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
    
    public UnitsMaster getBaseUnit() {
        return baseUnit;
    }
    
    public void setBaseUnit(UnitsMaster baseUnit) {
        this.baseUnit = baseUnit;
    }
    
    public String getAlternateUnits() {
        return alternateUnits;
    }
    
    public void setAlternateUnits(String alternateUnits) {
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
    
    public Vendors getPreferredVendor() {
        return preferredVendor;
    }
    
    public void setPreferredVendor(Vendors preferredVendor) {
        this.preferredVendor = preferredVendor;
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
    
    public String getItemMetadata() {
        return itemMetadata;
    }
    
    public void setItemMetadata(String itemMetadata) {
        this.itemMetadata = itemMetadata;
    }
}