package com.heptanesia.gorealla.dto.dependency;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DependencyChainDTO {
    private String nodeId;
    private String nodeName;
    private List<DependencyNode> upstreamDependencies;
    private List<DependencyNode> downstreamDependencies;
    private Integer totalUpstreamCount;
    private Integer totalDownstreamCount;
    private Integer criticalPathLength;
    private List<String> blockingNodes;
    
    // Inner class for dependency nodes
    public static class DependencyNode {
        private String nodeId;
        private String nodeName;
        private String dependencyType;
        private String status;
        private Boolean isBlocking;
        private Integer level; // Distance from source node
        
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
        
        public String getDependencyType() {
            return dependencyType;
        }
        
        public void setDependencyType(String dependencyType) {
            this.dependencyType = dependencyType;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public Boolean getIsBlocking() {
            return isBlocking;
        }
        
        public void setIsBlocking(Boolean isBlocking) {
            this.isBlocking = isBlocking;
        }
        
        public Integer getLevel() {
            return level;
        }
        
        public void setLevel(Integer level) {
            this.level = level;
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
    
    public List<DependencyNode> getUpstreamDependencies() {
        return upstreamDependencies;
    }
    
    public void setUpstreamDependencies(List<DependencyNode> upstreamDependencies) {
        this.upstreamDependencies = upstreamDependencies;
    }
    
    public List<DependencyNode> getDownstreamDependencies() {
        return downstreamDependencies;
    }
    
    public void setDownstreamDependencies(List<DependencyNode> downstreamDependencies) {
        this.downstreamDependencies = downstreamDependencies;
    }
    
    public Integer getTotalUpstreamCount() {
        return totalUpstreamCount;
    }
    
    public void setTotalUpstreamCount(Integer totalUpstreamCount) {
        this.totalUpstreamCount = totalUpstreamCount;
    }
    
    public Integer getTotalDownstreamCount() {
        return totalDownstreamCount;
    }
    
    public void setTotalDownstreamCount(Integer totalDownstreamCount) {
        this.totalDownstreamCount = totalDownstreamCount;
    }
    
    public Integer getCriticalPathLength() {
        return criticalPathLength;
    }
    
    public void setCriticalPathLength(Integer criticalPathLength) {
        this.criticalPathLength = criticalPathLength;
    }
    
    public List<String> getBlockingNodes() {
        return blockingNodes;
    }
    
    public void setBlockingNodes(List<String> blockingNodes) {
        this.blockingNodes = blockingNodes;
    }
}