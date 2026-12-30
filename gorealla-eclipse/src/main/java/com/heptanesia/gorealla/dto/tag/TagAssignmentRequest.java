package com.heptanesia.gorealla.dto.tag;

import jakarta.validation.constraints.*;

public class TagAssignmentRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @NotBlank(message = "Tag type is required")
    @Pattern(regexp = "Structured|FreeForm", message = "Invalid tag type")
    private String tagType;
    
    // For structured tags
    private String tagCategoryId;
    private String tagDefinitionId;
    
    // For free-form tags
    @Size(max = 200, message = "Free-form tag value must not exceed 200 characters")
    private String freeFormTagValue;
    
    private String tagNotes;
    
    // Validation
    @AssertTrue(message = "Either tagDefinitionId or freeFormTagValue must be provided")
    private boolean isValidTag() {
        if ("Structured".equals(tagType)) {
            return tagDefinitionId != null && !tagDefinitionId.isEmpty();
        } else if ("FreeForm".equals(tagType)) {
            return freeFormTagValue != null && !freeFormTagValue.isEmpty();
        }
        return false;
    }
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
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
    
    public String getTagDefinitionId() {
        return tagDefinitionId;
    }
    
    public void setTagDefinitionId(String tagDefinitionId) {
        this.tagDefinitionId = tagDefinitionId;
    }
    
    public String getFreeFormTagValue() {
        return freeFormTagValue;
    }
    
    public void setFreeFormTagValue(String freeFormTagValue) {
        this.freeFormTagValue = freeFormTagValue;
    }
    
    public String getTagNotes() {
        return tagNotes;
    }
    
    public void setTagNotes(String tagNotes) {
        this.tagNotes = tagNotes;
    }
}