package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "TagCategories", indexes = {
    @Index(name = "idx_category_type", columnList = "CategoryType,DisplayOrder"),
    @Index(name = "idx_system_categories", columnList = "IsSystemCategory,DisplayOrder")
})
public class TagCategories extends BaseEntity {
    
    @Column(name = "CategoryName", length = 100, nullable = false)
    private String categoryName;
    
    @Column(name = "CategoryDescription", columnDefinition = "TEXT")
    private String categoryDescription;
    
    @Column(name = "CategoryType", length = 20)
    private String categoryType = "Structured";
    
    @Column(name = "IconName", length = 50)
    private String iconName;
    
    @Column(name = "ColorCode", length = 7)
    private String colorCode;
    
    @Column(name = "IsSystemCategory")
    private Boolean isSystemCategory = false;
    
    @Column(name = "IsMultiSelect")
    private Boolean isMultiSelect = true;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    @Column(name = "CategoryMetadata", columnDefinition = "JSON")
    private String categoryMetadata;
    
    // Constructors
    public TagCategories() {
        super();
    }
    
    // Getters and Setters
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getCategoryDescription() {
        return categoryDescription;
    }
    
    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }
    
    public String getCategoryType() {
        return categoryType;
    }
    
    public void setCategoryType(String categoryType) {
        this.categoryType = categoryType;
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
    
    public Boolean getIsSystemCategory() {
        return isSystemCategory;
    }
    
    public void setIsSystemCategory(Boolean isSystemCategory) {
        this.isSystemCategory = isSystemCategory;
    }
    
    public Boolean getIsMultiSelect() {
        return isMultiSelect;
    }
    
    public void setIsMultiSelect(Boolean isMultiSelect) {
        this.isMultiSelect = isMultiSelect;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getCategoryMetadata() {
        return categoryMetadata;
    }
    
    public void setCategoryMetadata(String categoryMetadata) {
        this.categoryMetadata = categoryMetadata;
    }
}