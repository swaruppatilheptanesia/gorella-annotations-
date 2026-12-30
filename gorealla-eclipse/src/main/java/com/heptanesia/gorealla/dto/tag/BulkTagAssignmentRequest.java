package com.heptanesia.gorealla.dto.tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public class BulkTagAssignmentRequest {
    @NotEmpty(message = "Node IDs list cannot be empty")
    private List<String> nodeIds;
    
    @NotEmpty(message = "Tags list cannot be empty")
    @Valid
    private List<TagInfo> tags;
    
    // Inner class for tag info
    public static class TagInfo {
        @NotBlank(message = "Tag type is required")
        @Pattern(regexp = "Structured|FreeForm", message = "Invalid tag type")
        private String tagType;
        
        private String tagDefinitionId;
        private String freeFormTagValue;
        private String tagNotes;
        
        // Getters and Setters
        public String getTagType() {
            return tagType;
        }
        
        public void setTagType(String tagType) {
            this.tagType = tagType;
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
    
    // Getters and Setters
    public List<String> getNodeIds() {
        return nodeIds;
    }
    
    public void setNodeIds(List<String> nodeIds) {
        this.nodeIds = nodeIds;
    }
    
    public List<TagInfo> getTags() {
        return tags;
    }
    
    public void setTags(List<TagInfo> tags) {
        this.tags = tags;
    }
}