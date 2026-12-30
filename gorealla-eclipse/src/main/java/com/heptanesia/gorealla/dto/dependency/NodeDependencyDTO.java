package com.heptanesia.gorealla.dto.dependency;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeDependencyDTO extends BaseDTO {
    private String dependentNodeId;
    private String dependentNodeName;
    private String prerequisiteNodeId;
    private String prerequisiteNodeName;
    
    @NotBlank(message = "Dependency type is required")
    @Pattern(regexp = "Must Finish Before|Can Start After|Must Start Together", 
             message = "Invalid dependency type")
    private String dependencyType;
    
    @Min(value = 0, message = "Lag days cannot be negative")
    private Integer lagDays;
    
    @Pattern(regexp = "Hard|Soft", message = "Invalid dependency strength")
    private String dependencyStrength;
    
    private Boolean isActive;
    private String createdReason;
    private Boolean canOverride;
    private String overrideReason;
    private String overriddenById;
    private String overriddenByName;
    private LocalDateTime overriddenDate;
    
    // Computed fields
    private Boolean isOverridden;
    private Boolean isEffective;
    private Boolean isBlocking;
    private String blockingReason;
    
    // Getters and Setters
    public String getDependentNodeId() {
        return dependentNodeId;
    }
    
    public void setDependentNodeId(String dependentNodeId) {
        this.dependentNodeId = dependentNodeId;
    }
    
    public String getDependentNodeName() {
        return dependentNodeName;
    }
    
    public void setDependentNodeName(String dependentNodeName) {
        this.dependentNodeName = dependentNodeName;
    }
    
    public String getPrerequisiteNodeId() {
        return prerequisiteNodeId;
    }
    
    public void setPrerequisiteNodeId(String prerequisiteNodeId) {
        this.prerequisiteNodeId = prerequisiteNodeId;
    }
    
    public String getPrerequisiteNodeName() {
        return prerequisiteNodeName;
    }
    
    public void setPrerequisiteNodeName(String prerequisiteNodeName) {
        this.prerequisiteNodeName = prerequisiteNodeName;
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
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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
    
    public String getOverrideReason() {
        return overrideReason;
    }
    
    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }
    
    public String getOverriddenById() {
        return overriddenById;
    }
    
    public void setOverriddenById(String overriddenById) {
        this.overriddenById = overriddenById;
    }
    
    public String getOverriddenByName() {
        return overriddenByName;
    }
    
    public void setOverriddenByName(String overriddenByName) {
        this.overriddenByName = overriddenByName;
    }
    
    public LocalDateTime getOverriddenDate() {
        return overriddenDate;
    }
    
    public void setOverriddenDate(LocalDateTime overriddenDate) {
        this.overriddenDate = overriddenDate;
    }
    
    public Boolean getIsOverridden() {
        return isOverridden;
    }
    
    public void setIsOverridden(Boolean isOverridden) {
        this.isOverridden = isOverridden;
    }
    
    public Boolean getIsEffective() {
        return isEffective;
    }
    
    public void setIsEffective(Boolean isEffective) {
        this.isEffective = isEffective;
    }
    
    public Boolean getIsBlocking() {
        return isBlocking;
    }
    
    public void setIsBlocking(Boolean isBlocking) {
        this.isBlocking = isBlocking;
    }
    
    public String getBlockingReason() {
        return blockingReason;
    }
    
    public void setBlockingReason(String blockingReason) {
        this.blockingReason = blockingReason;
    }
}