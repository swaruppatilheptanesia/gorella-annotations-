package com.heptanesia.gorealla.dto.dependency;

import jakarta.validation.constraints.*;

public class OverrideDependencyRequest {
    @NotBlank(message = "Dependency ID is required")
    private String dependencyId;
    
    @NotBlank(message = "Override reason is required")
    @Size(min = 10, message = "Override reason must be at least 10 characters")
    private String overrideReason;
    
    // Getters and Setters
    public String getDependencyId() {
        return dependencyId;
    }
    
    public void setDependencyId(String dependencyId) {
        this.dependencyId = dependencyId;
    }
    
    public String getOverrideReason() {
        return overrideReason;
    }
    
    public void setOverrideReason(String overrideReason) {
        this.overrideReason = overrideReason;
    }
}