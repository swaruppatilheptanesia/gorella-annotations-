package com.heptanesia.gorealla.dto.dashboard;

import java.math.BigDecimal;

public class ResourceUtilizationDTO {
    private String resourceType;
    private String resourceName;
    private BigDecimal plannedHours;
    private BigDecimal actualHours;
    private BigDecimal utilizationPercentage;
    
    // Getters and Setters
    public String getResourceType() {
        return resourceType;
    }
    
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    public String getResourceName() {
        return resourceName;
    }
    
    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }
    
    public BigDecimal getPlannedHours() {
        return plannedHours;
    }
    
    public void setPlannedHours(BigDecimal plannedHours) {
        this.plannedHours = plannedHours;
    }
    
    public BigDecimal getActualHours() {
        return actualHours;
    }
    
    public void setActualHours(BigDecimal actualHours) {
        this.actualHours = actualHours;
    }
    
    public BigDecimal getUtilizationPercentage() {
        return utilizationPercentage;
    }
    
    public void setUtilizationPercentage(BigDecimal utilizationPercentage) {
        this.utilizationPercentage = utilizationPercentage;
    }
}