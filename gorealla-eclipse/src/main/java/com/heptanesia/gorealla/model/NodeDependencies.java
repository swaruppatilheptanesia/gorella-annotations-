package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "NodeDependencies", indexes = {
    @Index(name = "idx_dependent_node", columnList = "DependentNodeId,IsActive,ActiveFlag"),
    @Index(name = "idx_prerequisite_node", columnList = "PrerequisiteNodeId,IsActive,ActiveFlag"),
    @Index(name = "idx_dependency_type", columnList = "DependencyType,DependencyStrength"),
    @Index(name = "idx_dependency_validation", columnList = "IsActive,CanOverride,DependencyStrength"),
    @Index(name = "idx_overridden_by", columnList = "OverriddenBy,OverriddenDate")
})
public class NodeDependencies extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DependentNodeId", nullable = false)
    private TreeNodes dependentNode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PrerequisiteNodeId", nullable = false)
    private TreeNodes prerequisiteNode;
    
    @Column(name = "DependencyType", length = 50, nullable = false)
    private String dependencyType;
    
    @Column(name = "LagDays")
    private Integer lagDays = 0;
    
    @Column(name = "DependencyStrength", length = 20)
    private String dependencyStrength = "Hard";
    
    @Column(name = "IsActive")
    private Boolean isActive = true;
    
    @Column(name = "CreatedReason", columnDefinition = "TEXT")
    private String createdReason;
    
    @Column(name = "CanOverride")
    private Boolean canOverride = false;
    
    @Column(name = "OverrideReason", columnDefinition = "TEXT")
    private String overrideReason;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OverriddenBy")
    private User overriddenBy;
    
    @Column(name = "OverriddenDate")
    private LocalDateTime overriddenDate;
    
    // Constructors
    public NodeDependencies() {
        super();
    }
    
    // Helper methods
    public boolean isOverridden() {
        return overriddenBy != null && overriddenDate != null;
    }
    
    public boolean isEffective() {
        return isActive && !isOverridden() && getActiveFlag();
    }
    
    // Getters and Setters
    public TreeNodes getDependentNode() {
        return dependentNode;
    }
    
    public void setDependentNode(TreeNodes dependentNode) {
        this.dependentNode = dependentNode;
    }
    
    public TreeNodes getPrerequisiteNode() {
        return prerequisiteNode;
    }
    
    public void setPrerequisiteNode(TreeNodes prerequisiteNode) {
        this.prerequisiteNode = prerequisiteNode;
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
    
    public User getOverriddenBy() {
        return overriddenBy;
    }
    
    public void setOverriddenBy(User overriddenBy) {
        this.overriddenBy = overriddenBy;
    }
    
    public LocalDateTime getOverriddenDate() {
        return overriddenDate;
    }
    
    public void setOverriddenDate(LocalDateTime overriddenDate) {
        this.overriddenDate = overriddenDate;
    }
}