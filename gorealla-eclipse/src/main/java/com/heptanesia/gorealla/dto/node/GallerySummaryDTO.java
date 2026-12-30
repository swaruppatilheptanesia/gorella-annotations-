package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GallerySummaryDTO {
    private String nodeId;
    private String nodeName;
    private Integer totalMediaCount;
    private Integer imageCount;
    private Integer videoCount;
    private Integer documentCount;
    private Long totalFileSize;
    private List<MediaCategorySummary> categorySummaries;
    
    // Inner class for category summary
    public static class MediaCategorySummary {
        private String category;
        private Integer count;
        private List<String> thumbnailUrls;
        
        // Getters and Setters
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public Integer getCount() {
            return count;
        }
        
        public void setCount(Integer count) {
            this.count = count;
        }
        
        public List<String> getThumbnailUrls() {
            return thumbnailUrls;
        }
        
        public void setThumbnailUrls(List<String> thumbnailUrls) {
            this.thumbnailUrls = thumbnailUrls;
        }
    }
    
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
    
    public Integer getTotalMediaCount() {
        return totalMediaCount;
    }
    
    public void setTotalMediaCount(Integer totalMediaCount) {
        this.totalMediaCount = totalMediaCount;
    }
    
    public Integer getImageCount() {
        return imageCount;
    }
    
    public void setImageCount(Integer imageCount) {
        this.imageCount = imageCount;
    }
    
    public Integer getVideoCount() {
        return videoCount;
    }
    
    public void setVideoCount(Integer videoCount) {
        this.videoCount = videoCount;
    }
    
    public Integer getDocumentCount() {
        return documentCount;
    }
    
    public void setDocumentCount(Integer documentCount) {
        this.documentCount = documentCount;
    }
    
    public Long getTotalFileSize() {
        return totalFileSize;
    }
    
    public void setTotalFileSize(Long totalFileSize) {
        this.totalFileSize = totalFileSize;
    }
    
    public List<MediaCategorySummary> getCategorySummaries() {
        return categorySummaries;
    }
    
    public void setCategorySummaries(List<MediaCategorySummary> categorySummaries) {
        this.categorySummaries = categorySummaries;
    }
}