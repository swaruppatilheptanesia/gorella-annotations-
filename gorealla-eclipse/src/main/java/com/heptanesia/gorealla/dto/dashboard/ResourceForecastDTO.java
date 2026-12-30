package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceForecastDTO {
    private String resourceType; // USER, STAKEHOLDER, EQUIPMENT
    private String resourceId;
    private String resourceName;
    private LocalDate forecastStartDate;
    private LocalDate forecastEndDate;
    
    // Current Allocation
    private BigDecimal currentUtilization;
    private Integer currentTaskCount;
    private List<String> currentProjects;
    
    // Forecast Data
    private Map<LocalDate, BigDecimal> utilizationForecast;
    private Map<LocalDate, Integer> taskCountForecast;
    private BigDecimal peakUtilization;
    private LocalDate peakUtilizationDate;
    
    // Capacity Planning
    private BigDecimal availableCapacity;
    private BigDecimal plannedCapacity;
    private BigDecimal capacityGap;
    private List<LocalDate> overloadedDates;
    
    // Recommendations
    private List<String> recommendations;
    private List<String> risks;
    private String optimizationStrategy;
    
    // Getters and Setters
    public String getResourceType() {
        return resourceType;
    }
    
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    public String getResourceId() {
        return resourceId;
    }
    
    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }
    
    public String getResourceName() {
        return resourceName;
    }
    
    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }
    
    public LocalDate getForecastStartDate() {
        return forecastStartDate;
    }
    
    public void setForecastStartDate(LocalDate forecastStartDate) {
        this.forecastStartDate = forecastStartDate;
    }
    
    public LocalDate getForecastEndDate() {
        return forecastEndDate;
    }
    
    public void setForecastEndDate(LocalDate forecastEndDate) {
        this.forecastEndDate = forecastEndDate;
    }
    
    public BigDecimal getCurrentUtilization() {
        return currentUtilization;
    }
    
    public void setCurrentUtilization(BigDecimal currentUtilization) {
        this.currentUtilization = currentUtilization;
    }
    
    public Integer getCurrentTaskCount() {
        return currentTaskCount;
    }
    
    public void setCurrentTaskCount(Integer currentTaskCount) {
        this.currentTaskCount = currentTaskCount;
    }
    
    public List<String> getCurrentProjects() {
        return currentProjects;
    }
    
    public void setCurrentProjects(List<String> currentProjects) {
        this.currentProjects = currentProjects;
    }
    
    public Map<LocalDate, BigDecimal> getUtilizationForecast() {
        return utilizationForecast;
    }
    
    public void setUtilizationForecast(Map<LocalDate, BigDecimal> utilizationForecast) {
        this.utilizationForecast = utilizationForecast;
    }
    
    public Map<LocalDate, Integer> getTaskCountForecast() {
        return taskCountForecast;
    }
    
    public void setTaskCountForecast(Map<LocalDate, Integer> taskCountForecast) {
        this.taskCountForecast = taskCountForecast;
    }
    
    public BigDecimal getPeakUtilization() {
        return peakUtilization;
    }
    
    public void setPeakUtilization(BigDecimal peakUtilization) {
        this.peakUtilization = peakUtilization;
    }
    
    public LocalDate getPeakUtilizationDate() {
        return peakUtilizationDate;
    }
    
    public void setPeakUtilizationDate(LocalDate peakUtilizationDate) {
        this.peakUtilizationDate = peakUtilizationDate;
    }
    
    public BigDecimal getAvailableCapacity() {
        return availableCapacity;
    }
    
    public void setAvailableCapacity(BigDecimal availableCapacity) {
        this.availableCapacity = availableCapacity;
    }
    
    public BigDecimal getPlannedCapacity() {
        return plannedCapacity;
    }
    
    public void setPlannedCapacity(BigDecimal plannedCapacity) {
        this.plannedCapacity = plannedCapacity;
    }
    
    public BigDecimal getCapacityGap() {
        return capacityGap;
    }
    
    public void setCapacityGap(BigDecimal capacityGap) {
        this.capacityGap = capacityGap;
    }
    
    public List<LocalDate> getOverloadedDates() {
        return overloadedDates;
    }
    
    public void setOverloadedDates(List<LocalDate> overloadedDates) {
        this.overloadedDates = overloadedDates;
    }
    
    public List<String> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
    
    public List<String> getRisks() {
        return risks;
    }
    
    public void setRisks(List<String> risks) {
        this.risks = risks;
    }
    
    public String getOptimizationStrategy() {
        return optimizationStrategy;
    }
    
    public void setOptimizationStrategy(String optimizationStrategy) {
        this.optimizationStrategy = optimizationStrategy;
    }
}