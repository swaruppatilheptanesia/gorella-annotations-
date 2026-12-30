package com.heptanesia.gorealla.dto.dependency;

import jakarta.validation.constraints.*;

public class CreateDependencyRequest {
    @NotBlank(message = "Dependent node ID is required")
    private String dependentNodeId;
    
    @NotBlank(message = "Prerequisite node ID is required")
    private String prerequisiteNodeId;
    
    @NotBlank(message = "Dependency type is required")
    @Pattern(regexp = "Must Finish Before|Can Start After|Must Start Together", 
             message = "Invalid dependency type")
    private String dependencyType;
    
    @Min(value = 0, message = "Lag days cannot be negative")
    private Integer lagDays = 0;
    
    @Pattern(regexp = "Hard|Soft", message = "Invalid dependency strength")
    private String dependencyStrength = "Hard";
    
    private String createdReason;
    private Boolean canOverride = false;
    
    // Validation
    @AssertTrue(message = "Cannot create dependency between same node")
    private boolean isDifferentNodes() {
        return !dependentNodeId.equals(prerequisiteNodeId);
    }
    
    // Getters and Setters
    public String getDependentNodeId() {
        return dependentNodeId;
    }
    
    public void setDependentNodeId(String dependentNodeId) {
        this.dependentNodeId = dependentNodeId;
    }
    
    public String getPrerequisiteNodeId() {
        return prerequisiteNodeId;
    }
    
    public void setPrerequisiteNodeId(String prerequisiteNodeId) {
        this.prerequisiteNodeId = prerequisiteNodeId;
    }
    
    public String getDependencyType() {
        return dependencyType;
    }
    
    public void setDependencyType(String dependencyType) {
        this.dependencyType = dependencyType;
    }
    
    public Integer getLagDays() {
        return lagDays;
    }
    
    public void setLagDays(Integer lagDays) {
        this.lagDays = lagDays;
    }
    
    public String getDependencyStrength() {
        return dependencyStrength;
    }
    
    public void setDependencyStrength(String dependencyStrength) {
        this.dependencyStrength = dependencyStrength;
    }
    
    public String getCreatedReason() {
        return createdReason;
    }
    
    public void setCreatedReason(String createdReason) {
        this.createdReason = createdReason;
    }
    
    public Boolean getCanOverride() {
        return canOverride;
    }
    
    public void setCanOverride(Boolean canOverride) {
        this.canOverride = canOverride;
    }
}