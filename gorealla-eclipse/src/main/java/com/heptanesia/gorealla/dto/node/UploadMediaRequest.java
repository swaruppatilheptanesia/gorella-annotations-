package com.heptanesia.gorealla.dto.node;

import jakarta.validation.constraints.*;

public class UploadMediaRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @Pattern(regexp = "Progress|Issue|Before|After|Blueprint", message = "Invalid media category")
    private String mediaCategory;
    
    private String caption;
    private Boolean isPublic = true;
    private Integer sortOrder;
    private String metadata;
    // private Map<String, Object> metadata;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getMediaCategory() {
        return mediaCategory;
    }
    
    public void setMediaCategory(String mediaCategory) {
        this.mediaCategory = mediaCategory;
    }
    
    public String getCaption() {
        return caption;
    }
    
    public void setCaption(String caption) {
        this.caption = caption;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
}