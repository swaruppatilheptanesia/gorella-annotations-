package com.heptanesia.gorealla.dto.task;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateTaskRequest {
    @NotBlank(message = "Node ID is required")
    private String nodeId;
    
    @NotBlank(message = "Task name is required")
    @Size(max = 200, message = "Task name must not exceed 200 characters")
    private String taskName;
    
    private String taskDescription;
    private String taskType;
    
    @Pattern(regexp = "Urgent|High|Medium|Low", message = "Invalid priority")
    private String priority = "Medium";
    
    private Integer percentageCompleted;
    
    private String assignedToId;
    private String assigneeType;
    
    private LocalDate startDate;
    private LocalDate dueDate;
    
    @DecimalMin(value = "0.0", message = "Estimated hours cannot be negative")
    private BigDecimal estimatedHours;
    
    private Integer taskOrder;
    
    // Getters and setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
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
    
    public String getAssignedToId() {
        return assignedToId;
    }
    
    public void setAssignedToId(String assignedToId) {
        this.assignedToId = assignedToId;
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
    
    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }
    
    public void setEstimatedHours(BigDecimal estimatedHours) {
        this.estimatedHours = estimatedHours;
    }
    
    public Integer getTaskOrder() {
        return taskOrder;
    }
    
    public void setTaskOrder(Integer taskOrder) {
        this.taskOrder = taskOrder;
    }

	public Integer getPercentageCompleted() {
		return percentageCompleted;
	}

	public void setPercentageCompleted(Integer percentageCompleted) {
		this.percentageCompleted = percentageCompleted;
	}
}