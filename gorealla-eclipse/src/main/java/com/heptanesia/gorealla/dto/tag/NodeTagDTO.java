package com.heptanesia.gorealla.dto.tag;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeTagDTO extends BaseDTO {
    private String nodeId;
    private String nodeName;
    
    @NotBlank(message = "Tag type is required")
    @Pattern(regexp = "Structured|FreeForm", message = "Invalid tag type")
    private String tagType;
    
    private String tagCategoryId;
    private String categoryName;
    private String tagDefinitionId;
    private String tagValue;
    private String freeFormTagValue;
    private String taggedById;
    private String taggedByName;
    private LocalDateTime taggedDate;
    private String tagNotes;
    
    // Display fields
    private String displayName;
    private String colorCode;
    private String iconName;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getTagType() {
        return tagType;
    }
    
    public void setTagType(String tagType) {
        this.tagType = tagType;
    }
    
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
    
    public String getTagDefinitionId() {
        return tagDefinitionId;
    }
    
    public void setTagDefinitionId(String tagDefinitionId) {
        this.tagDefinitionId = tagDefinitionId;
    }
    
    public String getTagValue() {
        return tagValue;
    }
    
    public void setTagValue(String tagValue) {
        this.tagValue = tagValue;
    }
    
    public String getFreeFormTagValue() {
        return freeFormTagValue;
    }
    
    public void setFreeFormTagValue(String freeFormTagValue) {
        this.freeFormTagValue = freeFormTagValue;
    }
    
    public String getTaggedById() {
        return taggedById;
    }
    
    public void setTaggedById(String taggedById) {
        this.taggedById = taggedById;
    }
    
    public String getTaggedByName() {
        return taggedByName;
    }
    
    public void setTaggedByName(String taggedByName) {
        this.taggedByName = taggedByName;
    }
    
    public LocalDateTime getTaggedDate() {
        return taggedDate;
    }
    
    public void setTaggedDate(LocalDateTime taggedDate) {
        this.taggedDate = taggedDate;
    }
    
    public String getTagNotes() {
        return tagNotes;
    }
    
    public void setTagNotes(String tagNotes) {
        this.tagNotes = tagNotes;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    
    public String getIconName() {
        return iconName;
    }
    
    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
}