package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeUpdateLogStatsDTO {
    
    // Overall counts
    private Long totalUpdates;
    private Long majorUpdates;
    private Long minorUpdates;
    private Long systemGeneratedUpdates;
    private Long manualUpdates;
    
    // Entity type breakdown
    private Map<String, Long> updatesByEntityType;
    
    // Update type breakdown
    private Map<String, Long> updatesByUpdateType;
    
    // Update category breakdown
    private Map<String, Long> updatesByCategory;
    
    // Update source breakdown
    private Map<String, Long> updatesBySource;
    
    // User activity
    private Map<String, Long> updatesByUser;
    private Map<String, String> topActiveUsers; // userId -> userName
    
    // Time-based statistics
    private Map<String, Long> updatesByDay;
    private Map<String, Long> updatesByHour;
    private Map<Integer, Long> updatesByHourOfDay;
    
    // Node activity
    private Map<String, Long> updatesByNode;
    private Map<String, String> busiestNodes; // nodeId -> nodeName
    
    // Date range
    private LocalDateTime periodStart;
    private LocalDateTime periodEnd;
    
    // Recent activity indicators
    private Long updatesLast24Hours;
    private Long updatesLast7Days;
    private Long updatesLast30Days;
    
    // Average statistics
    private Double averageUpdatesPerDay;
    private Double averageUpdatesPerNode;
    
    // Getters and Setters
    public Long getTotalUpdates() {
        return totalUpdates;
    }
    
    public void setTotalUpdates(Long totalUpdates) {
        this.totalUpdates = totalUpdates;
    }
    
    public Long getMajorUpdates() {
        return majorUpdates;
    }
    
    public void setMajorUpdates(Long majorUpdates) {
        this.majorUpdates = majorUpdates;
    }
    
    public Long getMinorUpdates() {
        return minorUpdates;
    }
    
    public void setMinorUpdates(Long minorUpdates) {
        this.minorUpdates = minorUpdates;
    }
    
    public Long getSystemGeneratedUpdates() {
        return systemGeneratedUpdates;
    }
    
    public void setSystemGeneratedUpdates(Long systemGeneratedUpdates) {
        this.systemGeneratedUpdates = systemGeneratedUpdates;
    }
    
    public Long getManualUpdates() {
        return manualUpdates;
    }
    
    public void setManualUpdates(Long manualUpdates) {
        this.manualUpdates = manualUpdates;
    }
    
    public Map<String, Long> getUpdatesByEntityType() {
        return updatesByEntityType;
    }
    
    public void setUpdatesByEntityType(Map<String, Long> updatesByEntityType) {
        this.updatesByEntityType = updatesByEntityType;
    }
    
    public Map<String, Long> getUpdatesByUpdateType() {
        return updatesByUpdateType;
    }
    
    public void setUpdatesByUpdateType(Map<String, Long> updatesByUpdateType) {
        this.updatesByUpdateType = updatesByUpdateType;
    }
    
    public Map<String, Long> getUpdatesByCategory() {
        return updatesByCategory;
    }
    
    public void setUpdatesByCategory(Map<String, Long> updatesByCategory) {
        this.updatesByCategory = updatesByCategory;
    }
    
    public Map<String, Long> getUpdatesBySource() {
        return updatesBySource;
    }
    
    public void setUpdatesBySource(Map<String, Long> updatesBySource) {
        this.updatesBySource = updatesBySource;
    }
    
    public Map<String, Long> getUpdatesByUser() {
        return updatesByUser;
    }
    
    public void setUpdatesByUser(Map<String, Long> updatesByUser) {
        this.updatesByUser = updatesByUser;
    }
    
    public Map<String, String> getTopActiveUsers() {
        return topActiveUsers;
    }
    
    public void setTopActiveUsers(Map<String, String> topActiveUsers) {
        this.topActiveUsers = topActiveUsers;
    }
    
    public Map<String, Long> getUpdatesByDay() {
        return updatesByDay;
    }
    
    public void setUpdatesByDay(Map<String, Long> updatesByDay) {
        this.updatesByDay = updatesByDay;
    }
    
    public Map<String, Long> getUpdatesByHour() {
        return updatesByHour;
    }
    
    public void setUpdatesByHour(Map<String, Long> updatesByHour) {
        this.updatesByHour = updatesByHour;
    }
    
    public Map<Integer, Long> getUpdatesByHourOfDay() {
        return updatesByHourOfDay;
    }
    
    public void setUpdatesByHourOfDay(Map<Integer, Long> updatesByHourOfDay) {
        this.updatesByHourOfDay = updatesByHourOfDay;
    }
    
    public Map<String, Long> getUpdatesByNode() {
        return updatesByNode;
    }
    
    public void setUpdatesByNode(Map<String, Long> updatesByNode) {
        this.updatesByNode = updatesByNode;
    }
    
    public Map<String, String> getBusiestNodes() {
        return busiestNodes;
    }
    
    public void setBusiestNodes(Map<String, String> busiestNodes) {
        this.busiestNodes = busiestNodes;
    }
    
    public LocalDateTime getPeriodStart() {
        return periodStart;
    }
    
    public void setPeriodStart(LocalDateTime periodStart) {
        this.periodStart = periodStart;
    }
    
    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }
    
    public void setPeriodEnd(LocalDateTime periodEnd) {
        this.periodEnd = periodEnd;
    }
    
    public Long getUpdatesLast24Hours() {
        return updatesLast24Hours;
    }
    
    public void setUpdatesLast24Hours(Long updatesLast24Hours) {
        this.updatesLast24Hours = updatesLast24Hours;
    }
    
    public Long getUpdatesLast7Days() {
        return updatesLast7Days;
    }
    
    public void setUpdatesLast7Days(Long updatesLast7Days) {
        this.updatesLast7Days = updatesLast7Days;
    }
    
    public Long getUpdatesLast30Days() {
        return updatesLast30Days;
    }
    
    public void setUpdatesLast30Days(Long updatesLast30Days) {
        this.updatesLast30Days = updatesLast30Days;
    }
    
    public Double getAverageUpdatesPerDay() {
        return averageUpdatesPerDay;
    }
    
    public void setAverageUpdatesPerDay(Double averageUpdatesPerDay) {
        this.averageUpdatesPerDay = averageUpdatesPerDay;
    }
    
    public Double getAverageUpdatesPerNode() {
        return averageUpdatesPerNode;
    }
    
    public void setAverageUpdatesPerNode(Double averageUpdatesPerNode) {
        this.averageUpdatesPerNode = averageUpdatesPerNode;
    }
}
