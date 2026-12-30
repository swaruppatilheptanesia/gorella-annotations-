package com.heptanesia.gorealla.dto.task;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TaskStatusUpdateRequest {
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "Pending|In Progress|Completed|Cancelled|On Hold", message = "Invalid status")
    private String status;
    
    private Integer percentageCompleted;
    private LocalDate completedDate; // Required when status is Completed
    private BigDecimal actualHours;
    private String notes;
    
    // Getters and setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    
    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }
    
    public BigDecimal getActualHours() {
        return actualHours;
    }
    
    public void setActualHours(BigDecimal actualHours) {
        this.actualHours = actualHours;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }

	public Integer getPercentageCompleted() {
		return percentageCompleted;
	}

	public void setPercentageCompleted(Integer percentageCompleted) {
		this.percentageCompleted = percentageCompleted;
	}
}