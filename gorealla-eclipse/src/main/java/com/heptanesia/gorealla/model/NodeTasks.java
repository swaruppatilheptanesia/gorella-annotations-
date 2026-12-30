package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "NodeTasks", indexes = {
    @Index(name = "idx_node_tasks", columnList = "NodeId,Status,ActiveFlag"),
    @Index(name = "idx_assigned_tasks", columnList = "AssignedTo,AssigneeType,Status"),
    @Index(name = "idx_start_date", columnList = "StartDate"),
    @Index(name = "idx_due_date", columnList = "DueDate"),
    @Index(name = "idx_task_priority", columnList = "Priority,Status"),
    @Index(name = "idx_task_type", columnList = "TaskType,Status"),
    @Index(name = "idx_task_dates", columnList = "StartDate,DueDate,Status")
})
public class NodeTasks extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @Column(name = "TaskName", length = 200, nullable = false)
    private String taskName;
    
    @Column(name = "TaskDescription", columnDefinition = "TEXT")
    private String taskDescription;
    
    @Column(name = "TaskType", length = 50)
    private String taskType;
    
    @Column(name = "Priority", length = 20)
    private String priority = "Medium";
    
    @Column(name = "PercentageCompleted")
    private Integer percentageCompleted = 0;
    
    @Column(name = "Status", length = 50)
    private String status = "Pending";
    
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "AssignedTo")
    private String assignedTo;
    
    @Column(name = "AssigneeType", length = 20)
    private String assigneeType;
    
    @Column(name = "StartDate")
    private LocalDate startDate;
    
    @Column(name = "DueDate")
    private LocalDate dueDate;
    
    @Column(name = "CompletedDate")
    private LocalDate completedDate;
    
    @Column(name = "EstimatedHours", precision = 8, scale = 2)
    private BigDecimal estimatedHours;
    
    @Column(name = "ActualHours", precision = 8, scale = 2)
    private BigDecimal actualHours;
    
    @Column(name = "TaskOrder")
    private Integer taskOrder = 0;

    @Transient
	public String assignedToName;
    
    // Constructors
    public NodeTasks() {
        super();
    }
    
    // Helper methods
    public boolean isOverdue() {
        return dueDate != null && 
               LocalDate.now().isAfter(dueDate) && 
               !"Completed".equals(status);
    }
    
    public boolean isActive() {
        return getActiveFlag() && !"Cancelled".equals(status);
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public String getTaskName() {
        return taskName;
    }
    
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
    
    public String getTaskDescription() {
        return taskDescription;
    }
    
    public void setTaskDescription(String taskDescription) {
        this.taskDescription = taskDescription;
    }
    
    public String getTaskType() {
        return taskType;
    }
    
    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Integer getPercentageCompleted() {
        return percentageCompleted;
    }
    
    public void setPercentageCompleted(Integer percentageCompleted) {
        this.percentageCompleted = percentageCompleted;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public String getAssignedToName() {
        return assignedToName;
    }
    
    public void setAssignedToName(String assignedToName) {
        this.assignedToName = assignedToName;
    }
    
    public String getAssigneeType() {
        return assigneeType;
    }
    
    public void setAssigneeType(String assigneeType) {
        this.assigneeType = assigneeType;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    
    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }
    
    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }
    
    public void setEstimatedHours(BigDecimal estimatedHours) {
        this.estimatedHours = estimatedHours;
    }
    
    public BigDecimal getActualHours() {
        return actualHours;
    }
    
    public void setActualHours(BigDecimal actualHours) {
        this.actualHours = actualHours;
    }
    
    public Integer getTaskOrder() {
        return taskOrder;
    }
    
    public void setTaskOrder(Integer taskOrder) {
        this.taskOrder = taskOrder;
    }
}