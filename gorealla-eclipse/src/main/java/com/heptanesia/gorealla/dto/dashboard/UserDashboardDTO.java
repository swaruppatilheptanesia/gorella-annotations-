package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.notification.UpdateNotificationDTO;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDashboardDTO {
    private String userId;
    private String userName;
    
    // Task Summary
    private Integer assignedTasks;
    private Integer overdueTasks;
    private Integer todayTasks;
    private Integer weekTasks;
    
    // Mention Summary
    private Integer unreadMentions;
    private List<RecentMentionDTO> recentMentions;
    
    // Project Involvement
    private Integer activeProjects;
    private List<ProjectSummaryDTO> myProjects;
    
    // Recent Updates
    private List<UpdateNotificationDTO> recentUpdates;
    
    // Performance Metrics
    private BigDecimal taskCompletionRate;
    private BigDecimal onTimeDeliveryRate;
    private Integer averageTaskDuration;
    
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
    
    public Integer getAssignedTasks() {
        return assignedTasks;
    }
    
    public void setAssignedTasks(Integer assignedTasks) {
        this.assignedTasks = assignedTasks;
    }
    
    public Integer getOverdueTasks() {
        return overdueTasks;
    }
    
    public void setOverdueTasks(Integer overdueTasks) {
        this.overdueTasks = overdueTasks;
    }
    
    public Integer getTodayTasks() {
        return todayTasks;
    }
    
    public void setTodayTasks(Integer todayTasks) {
        this.todayTasks = todayTasks;
    }
    
    public Integer getWeekTasks() {
        return weekTasks;
    }
    
    public void setWeekTasks(Integer weekTasks) {
        this.weekTasks = weekTasks;
    }
    
    public Integer getUnreadMentions() {
        return unreadMentions;
    }
    
    public void setUnreadMentions(Integer unreadMentions) {
        this.unreadMentions = unreadMentions;
    }
    
    public List<RecentMentionDTO> getRecentMentions() {
        return recentMentions;
    }
    
    public void setRecentMentions(List<RecentMentionDTO> recentMentions) {
        this.recentMentions = recentMentions;
    }
    
    public Integer getActiveProjects() {
        return activeProjects;
    }
    
    public void setActiveProjects(Integer activeProjects) {
        this.activeProjects = activeProjects;
    }
    
    public List<ProjectSummaryDTO> getMyProjects() {
        return myProjects;
    }
    
    public void setMyProjects(List<ProjectSummaryDTO> myProjects) {
        this.myProjects = myProjects;
    }
    
    public List<UpdateNotificationDTO> getRecentUpdates() {
        return recentUpdates;
    }
    
    public void setRecentUpdates(List<UpdateNotificationDTO> recentUpdates) {
        this.recentUpdates = recentUpdates;
    }
    
    public BigDecimal getTaskCompletionRate() {
        return taskCompletionRate;
    }
    
    public void setTaskCompletionRate(BigDecimal taskCompletionRate) {
        this.taskCompletionRate = taskCompletionRate;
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
}