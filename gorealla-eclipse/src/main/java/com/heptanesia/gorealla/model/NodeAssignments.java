package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "NodeAssignments", indexes = {
    @Index(name = "idx_node_assignments", columnList = "NodeId,IsActive,ActiveFlag"),
    @Index(name = "idx_stakeholder_assignments", columnList = "StakeholderId,IsActive,ActiveFlag"),
    @Index(name = "idx_assignment_dates", columnList = "StartDate,EndDate"),
    @Index(name = "idx_assignment_type", columnList = "AssignmentType,IsActive"),
    @Index(name = "idx_node_assignments_user", columnList = "UserId,IsActive,ActiveFlag"),
    @Index(name = "idx_node_assignments_assignee_type", columnList = "AssigneeType,IsActive,ActiveFlag"),
    @Index(name = "idx_node_assignments_unified", columnList = "NodeId,AssigneeType,IsActive,ActiveFlag")
})
public class NodeAssignments extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "StakeholderId", nullable = true) // Now nullable
    private Stakeholders stakeholder;
    
    // === NEW UNIFIED ASSIGNMENT FIELDS ===
    
    @Enumerated(EnumType.STRING)
    @Column(name = "AssigneeType", length = 20, nullable = false)
    private AssigneeType assigneeType = AssigneeType.STAKEHOLDER;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "UserId", nullable = true)
    private User user;
    
    // === EXISTING FIELDS ===
    
    @Column(name = "AssignmentType", length = 50, nullable = false)
    private String assignmentType;
    
    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "EndDate")
    private LocalDate endDate;
    
    @Column(name = "ContractAmount", precision = 15, scale = 2)
    private BigDecimal contractAmount;
    
    @Column(name = "Notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "IsActive")
    private Boolean isActive = true;
    
    @Transient
    private boolean isDirect = false;
    
    // === ENUM DEFINITION ===
    
    public enum AssigneeType {
        USER,
        STAKEHOLDER
    }
    
    // Constructors
    public NodeAssignments() {
        super();
    }
    
    // === HELPER METHODS ===
    
    public boolean isCurrentlyActive() {
        if (!isActive || !getActiveFlag()) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && (endDate == null || !today.isAfter(endDate));
    }
    
    public String getAssigneeName() {
        if (assigneeType == AssigneeType.USER && user != null) {
            return user.getShortName();
        } else if (assigneeType == AssigneeType.STAKEHOLDER && stakeholder != null) {
            return stakeholder.getCompanyName();
        }
        return "Unknown";
    }
    
    public String getAssigneeId() {
        if (assigneeType == AssigneeType.USER && user != null) {
            return user.getRecCode();
        } else if (assigneeType == AssigneeType.STAKEHOLDER && stakeholder != null) {
            return stakeholder.getRecCode();
        }
        return null;
    }
    
    public String getAssigneeEmail() {
        if (assigneeType == AssigneeType.USER && user != null) {
            return user.getEmail();
        } else if (assigneeType == AssigneeType.STAKEHOLDER && stakeholder != null) {
            return stakeholder.getEmail();
        }
        return null;
    }
    
    public void validateAssignment() {
        if (assigneeType == AssigneeType.USER) {
            if (user == null || stakeholder != null) {
                throw new IllegalStateException("User assignment must have UserId and no StakeholderId");
            }
        } else if (assigneeType == AssigneeType.STAKEHOLDER) {
            if (stakeholder == null || user != null) {
                throw new IllegalStateException("Stakeholder assignment must have StakeholderId and no UserId");
            }
        }
    }
    
    // === GETTERS AND SETTERS ===
    
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public Stakeholders getStakeholder() {
        return stakeholder;
    }
    
    public void setStakeholder(Stakeholders stakeholder) {
        this.stakeholder = stakeholder;
        if (stakeholder != null) {
            this.assigneeType = AssigneeType.STAKEHOLDER;
            this.user = null;
        }
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.assigneeType = AssigneeType.USER;
            this.stakeholder = null;
        }
    }
    
    public AssigneeType getAssigneeType() {
        return assigneeType;
    }
    
    public void setAssigneeType(AssigneeType assigneeType) {
        this.assigneeType = assigneeType;
    }
    
    public String getAssignmentType() {
        return assignmentType;
    }
    
    public void setAssignmentType(String assignmentType) {
        this.assignmentType = assignmentType;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getContractAmount() {
        return contractAmount;
    }
    
    public void setContractAmount(BigDecimal contractAmount) {
        this.contractAmount = contractAmount;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsDirect() {
        return isDirect;
    }
    
    public void setIsDirect(Boolean isDirect) {
        this.isDirect = isDirect;
    }
}