package com.heptanesia.gorealla.dto.tag;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TagDefinitionDTO extends BaseDTO {
    private String tagCategoryId;
    private String categoryName;
    
    @NotBlank(message = "Tag name is required")
    @Size(max = 100, message = "Tag name must not exceed 100 characters")
    private String tagName;
    
    @Size(max = 150, message = "Tag display name must not exceed 150 characters")
    private String tagDisplayName;
    
    private String tagDescription;
    
    @NotBlank(message = "Tag value is required")
    @Size(max = 200, message = "Tag value must not exceed 200 characters")
    private String tagValue;
    
    private String iconName;
    
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Invalid color code format")
    private String colorCode;
    
    private Boolean isDefault;
    private Integer displayOrder;
    private Map<String, Object> tagMetadata;
    
    // Getters and Setters
    public String getTagCategoryId() {
        return tagCategoryId;
    }
    
    public void setTagCategoryId(String tagCategoryId) {
        this.tagCategoryId = tagCategoryId;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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
    
    public Map<String, Object> getTagMetadata() {
        return tagMetadata;
    }
    
    public void setTagMetadata(Map<String, Object> tagMetadata) {
        this.tagMetadata = tagMetadata;
    }
}