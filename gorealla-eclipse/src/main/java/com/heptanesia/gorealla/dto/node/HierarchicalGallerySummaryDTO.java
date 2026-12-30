package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class HierarchicalGallerySummaryDTO {
    
    @JsonProperty("rootNodeId")
    private String rootNodeId;
    
    @JsonProperty("rootNodeName")
    private String rootNodeName;
    
    @JsonProperty("depth")
    private Integer depth;
    
    @JsonProperty("totalMediaCount")
    private Long totalMediaCount;
    
    @JsonProperty("totalImageCount")
    private Long totalImageCount;
    
    @JsonProperty("totalVideoCount")
    private Long totalVideoCount;
    
    @JsonProperty("totalDocumentCount")
    private Long totalDocumentCount;
    
    @JsonProperty("totalAudioCount")
    private Long totalAudioCount;
    
    @JsonProperty("mediaCountByType")
    private Map<String, Long> mediaCountByType;
    
    @JsonProperty("mediaCountByCategory")
    private Map<String, Long> mediaCountByCategory;
    
    @JsonProperty("nodeHierarchy")
    private List<NodeHierarchyDTO> nodeHierarchy;
    
    public HierarchicalGallerySummaryDTO() {}
    
    // Getters and Setters
    public String getRootNodeId() {
        return rootNodeId;
    }
    
    public void setRootNodeId(String rootNodeId) {
        this.rootNodeId = rootNodeId;
    }
    
    public String getRootNodeName() {
        return rootNodeName;
    }
    
    public void setRootNodeName(String rootNodeName) {
        this.rootNodeName = rootNodeName;
    }
    
    public Integer getDepth() {
        return depth;
    }
    
    public void setDepth(Integer depth) {
        this.depth = depth;
    }
    
    public Long getTotalMediaCount() {
        return totalMediaCount;
    }
    
    public void setTotalMediaCount(Long totalMediaCount) {
        this.totalMediaCount = totalMediaCount;
    }
    
    public Long getTotalImageCount() {
        return totalImageCount;
    }
    
    public void setTotalImageCount(Long totalImageCount) {
        this.totalImageCount = totalImageCount;
    }
    
    public Long getTotalVideoCount() {
        return totalVideoCount;
    }
    
    public void setTotalVideoCount(Long totalVideoCount) {
        this.totalVideoCount = totalVideoCount;
    }
    
    public Long getTotalDocumentCount() {
        return totalDocumentCount;
    }
    
    public void setTotalDocumentCount(Long totalDocumentCount) {
        this.totalDocumentCount = totalDocumentCount;
    }
    
    public Long getTotalAudioCount() {
        return totalAudioCount;
    }
    
    public void setTotalAudioCount(Long totalAudioCount) {
        this.totalAudioCount = totalAudioCount;
    }
    
    public Map<String, Long> getMediaCountByType() {
        return mediaCountByType;
    }
    
    public void setMediaCountByType(Map<String, Long> mediaCountByType) {
        this.mediaCountByType = mediaCountByType;
    }
    
    public Map<String, Long> getMediaCountByCategory() {
        return mediaCountByCategory;
    }
    
    public void setMediaCountByCategory(Map<String, Long> mediaCountByCategory) {
        this.mediaCountByCategory = mediaCountByCategory;
    }
    
    public List<NodeHierarchyDTO> getNodeHierarchy() {
        return nodeHierarchy;
    }
    
    public void setNodeHierarchy(List<NodeHierarchyDTO> nodeHierarchy) {
        this.nodeHierarchy = nodeHierarchy;
    }
}