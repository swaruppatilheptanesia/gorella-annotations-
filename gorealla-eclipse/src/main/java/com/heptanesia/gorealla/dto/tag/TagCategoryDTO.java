package com.heptanesia.gorealla.dto.tag;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TagCategoryDTO extends BaseDTO {
    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must not exceed 100 characters")
    private String categoryName;
    
    private String categoryDescription;
    
    @Pattern(regexp = "Structured|FreeForm", message = "Invalid category type")
    private String categoryType;
    
    private String iconName;
    
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Invalid color code format")
    private String colorCode;
    
    private Boolean isSystemCategory;
    private Boolean isMultiSelect;
    private Integer displayOrder;
    private Map<String, Object> categoryMetadata;
    private List<TagDefinitionDTO> tags; // Child tags
    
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
    
    public Map<String, Object> getCategoryMetadata() {
        return categoryMetadata;
    }
    
    public void setCategoryMetadata(Map<String, Object> categoryMetadata) {
        this.categoryMetadata = categoryMetadata;
    }
    
    public List<TagDefinitionDTO> getTags() {
        return tags;
    }
    
    public void setTags(List<TagDefinitionDTO> tags) {
        this.tags = tags;
    }
}