package com.heptanesia.gorealla.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkOperationStatistics {
    
    private Integer totalNodes;
    private Integer totalProjects;
    private Integer deletableNodes;
    private Integer nonDeletableNodes;
    private Map<String, Long> statusCounts;
    private Map<String, Long> typeCounts;
    private Map<String, Long> priorityCounts;
    
    // Getters and Setters
    public Integer getTotalNodes() {
        return totalNodes;
    }
    
    public void setTotalNodes(Integer totalNodes) {
        this.totalNodes = totalNodes;
    }
    
    public Integer getTotalProjects() {
        return totalProjects;
    }
    
    public void setTotalProjects(Integer totalProjects) {
        this.totalProjects = totalProjects;
    }
    
    public Integer getDeletableNodes() {
        return deletableNodes;
    }
    
    public void setDeletableNodes(Integer deletableNodes) {
        this.deletableNodes = deletableNodes;
    }
    
    public Integer getNonDeletableNodes() {
        return nonDeletableNodes;
    }
    
    public void setNonDeletableNodes(Integer nonDeletableNodes) {
        this.nonDeletableNodes = nonDeletableNodes;
    }
    
    public Map<String, Long> getStatusCounts() {
        return statusCounts;
    }
    
    public void setStatusCounts(Map<String, Long> statusCounts) {
        this.statusCounts = statusCounts;
    }
    
    public Map<String, Long> getTypeCounts() {
        return typeCounts;
    }
    
    public void setTypeCounts(Map<String, Long> typeCounts) {
        this.typeCounts = typeCounts;
    }
    
    public Map<String, Long> getPriorityCounts() {
        return priorityCounts;
    }
    
    public void setPriorityCounts(Map<String, Long> priorityCounts) {
        this.priorityCounts = priorityCounts;
    }
}