package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "TagDefinitions", indexes = {
    @Index(name = "idx_tag_category", columnList = "TagCategoryId,DisplayOrder"),
    @Index(name = "idx_tag_value", columnList = "TagValue"),
    @Index(name = "idx_default_tags", columnList = "IsDefault,DisplayOrder")
})
public class TagDefinitions extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagCategoryId", nullable = false)
    private TagCategories tagCategory;
    
    @Column(name = "TagName", length = 100, nullable = false)
    private String tagName;
    
    @Column(name = "TagDisplayName", length = 150)
    private String tagDisplayName;
    
    @Column(name = "TagDescription", columnDefinition = "TEXT")
    private String tagDescription;
    
    @Column(name = "TagValue", length = 200, nullable = false)
    private String tagValue;
    
    @Column(name = "IconName", length = 50)
    private String iconName;
    
    @Column(name = "ColorCode", length = 7)
    private String colorCode;
    
    @Column(name = "IsDefault")
    private Boolean isDefault = false;
    
    @Column(name = "DisplayOrder")
    private Integer displayOrder = 0;
    
    @Column(name = "TagMetadata", columnDefinition = "JSON")
    private String tagMetadata;
    
    // Constructors
    public TagDefinitions() {
        super();
    }
    
    // Getters and Setters
    public TagCategories getTagCategory() {
        return tagCategory;
    }
    
    public void setTagCategory(TagCategories tagCategory) {
        this.tagCategory = tagCategory;
    }
    
    public String getTagName() {
        return tagName;
    }
    
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
    
    public String getTagDisplayName() {
        return tagDisplayName;
    }
    
    public void setTagDisplayName(String tagDisplayName) {
        this.tagDisplayName = tagDisplayName;
    }
    
    public String getTagDescription() {
        return tagDescription;
    }
    
    public void setTagDescription(String tagDescription) {
        this.tagDescription = tagDescription;
    }
    
    public String getTagValue() {
        return tagValue;
    }
    
    public void setTagValue(String tagValue) {
        this.tagValue = tagValue;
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
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getTagMetadata() {
        return tagMetadata;
    }
    
    public void setTagMetadata(String tagMetadata) {
        this.tagMetadata = tagMetadata;
    }
}