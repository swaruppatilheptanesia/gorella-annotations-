package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ItemCategories", indexes = {
    @Index(name = "uk_category_code", columnList = "CategoryCode", unique = true),
    @Index(name = "idx_parent_category", columnList = "ParentCategoryId,DisplayOrder"),
    @Index(name = "idx_category_level", columnList = "CategoryLevel,DisplayOrder"),
    @Index(name = "idx_testing_requirements", columnList = "IsTestingRequired,IsSampleRequired,IsQRTrackingRequired"),
    @Index(name = "idx_category_search", columnList = "CategoryName,ActiveFlag"),
    @Index(name = "idx_display_order", columnList = "DisplayOrder,ActiveFlag")
})
public class ItemCategories extends BaseEntity {
    
    @Column(name = "CategoryCode", length = 50, nullable = false, unique = true)
    private String categoryCode;
    
    @Column(name = "CategoryName", length = 100, nullable = false)
    private String categoryName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentCategoryId")
    private ItemCategories parentCategory;
    
    @Column(name = "CategoryDescription", columnDefinition = "TEXT")
    private String categoryDescription;
    
    @Column(name = "CategoryLevel")
    private Integer categoryLevel = 0;
    
    // Category Properties
    @Column(name = "IconName", length = 50)
    private String iconName;
    
    @Column(name = "ColorCode", length = 7)
    private String colorCode;
    
    @Column(name = "IsTestingRequired")
    private Boolean isTestingRequired = false;
    
    @Column(name = "IsSampleRequired")
    private Boolean isSampleRequired = false;
    
    @Column(name = "IsQRTrackingRequired")
    private Boolean isQRTrackingRequired = false;
    
    @Column(name = "DefaultUnit", length = 20)
    private String defaultUnit;
    
    // Compliance and Quality
    @Column(name = "ComplianceStandards", columnDefinition = "TEXT")
    private String complianceStandards;
    
    @Column(name = "QualityCheckPoints", columnDefinition = "TEXT")
    private String qualityCheckPoints;
    
    @Column(name = "StorageRequirements", columnDefinition = "TEXT")
    private String storageRequirements;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    // Constructors
    public ItemCategories() {
        super();
    }
    
    // Helper methods
    public String getParentCategoryId() {
        return parentCategory != null ? parentCategory.getRecCode() : null;
    }
    
    // Getters and Setters
    public String getCategoryCode() {
        return categoryCode;
    }
    
    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public ItemCategories getParentCategory() {
        return parentCategory;
    }
    
    public void setParentCategory(ItemCategories parentCategory) {
        this.parentCategory = parentCategory;
    }
    
    public String getCategoryDescription() {
        return categoryDescription;
    }
    
    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }
    
    public Integer getCategoryLevel() {
        return categoryLevel;
    }
    
    public void setCategoryLevel(Integer categoryLevel) {
        this.categoryLevel = categoryLevel;
    }
    
    public String getIconName() {
        return iconName;
    }
    
    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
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
    
    public String getDefaultUnit() {
        return defaultUnit;
    }
    
    public void setDefaultUnit(String defaultUnit) {
        this.defaultUnit = defaultUnit;
    }
    
    public String getComplianceStandards() {
        return complianceStandards;
    }
    
    public void setComplianceStandards(String complianceStandards) {
        this.complianceStandards = complianceStandards;
    }
    
    public String getQualityCheckPoints() {
        return qualityCheckPoints;
    }
    
    public void setQualityCheckPoints(String qualityCheckPoints) {
        this.qualityCheckPoints = qualityCheckPoints;
    }
    
    public String getStorageRequirements() {
        return storageRequirements;
    }
    
    public void setStorageRequirements(String storageRequirements) {
        this.storageRequirements = storageRequirements;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}