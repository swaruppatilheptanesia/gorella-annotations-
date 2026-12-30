package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserPerformanceDTO {
    private String userId;
    private String userName;
    private String userRole;
    private Integer tasksCompleted;
    private Integer tasksAssigned;
    private BigDecimal completionRate;
    private BigDecimal onTimeDeliveryRate;
    private Integer averageTaskDuration;
    private BigDecimal productivityScore;
    private Integer projectsInvolved;
    private BigDecimal qualityScore;
    
    // Getters and Setters
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    public Integer getTasksCompleted() {
        return tasksCompleted;
    }
    
    public void setTasksCompleted(Integer tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }
    
    public Integer getTasksAssigned() {
        return tasksAssigned;
    }
    
    public void setTasksAssigned(Integer tasksAssigned) {
        this.tasksAssigned = tasksAssigned;
    }
    
    public BigDecimal getCompletionRate() {
        return completionRate;
    }
    
    public void setCompletionRate(BigDecimal completionRate) {
        this.completionRate = completionRate;
    }
    
    public BigDecimal getOnTimeDeliveryRate() {
        return onTimeDeliveryRate;
    }
    
    public void setOnTimeDeliveryRate(BigDecimal onTimeDeliveryRate) {
        this.onTimeDeliveryRate = onTimeDeliveryRate;
    }
    
    public Integer getAverageTaskDuration() {
        return averageTaskDuration;
    }
    
    public void setAverageTaskDuration(Integer averageTaskDuration) {
        this.averageTaskDuration = averageTaskDuration;
    }
    
    public BigDecimal getProductivityScore() {
        return productivityScore;
    }
    
    public void setProductivityScore(BigDecimal productivityScore) {
        this.productivityScore = productivityScore;
    }
    
    public Integer getProjectsInvolved() {
        return projectsInvolved;
    }
    
    public void setProjectsInvolved(Integer projectsInvolved) {
        this.projectsInvolved = projectsInvolved;
    }
    
    public BigDecimal getQualityScore() {
        return qualityScore;
    }
    
    public void setQualityScore(BigDecimal qualityScore) {
        this.qualityScore = qualityScore;
    }
}