package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class NodeHierarchyDTO {
    
    @JsonProperty("nodeId")
    private String nodeId;
    
    @JsonProperty("nodeName")
    private String nodeName;
    
    @JsonProperty("treePath")
    private List<Map<String, Object>> treePath;
    
    @JsonProperty("treeLevel")
    private Integer treeLevel;
    
    @JsonProperty("mediaCount")
    private Long mediaCount;
    
    public NodeHierarchyDTO() {}
    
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
    
    public List<Map<String, Object>> getTreePath() {
        return treePath;
    }
    
    public void setTreePath(List<Map<String, Object>> treePath) {
        this.treePath = treePath;
    }
    
    public Integer getTreeLevel() {
        return treeLevel;
    }
    
    public void setTreeLevel(Integer treeLevel) {
        this.treeLevel = treeLevel;
    }
    
    public Long getMediaCount() {
        return mediaCount;
    }
    
    public void setMediaCount(Long mediaCount) {
        this.mediaCount = mediaCount;
    }
}