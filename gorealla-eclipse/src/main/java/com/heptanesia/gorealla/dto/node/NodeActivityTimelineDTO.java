package com.heptanesia.gorealla.dto.node;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeActivityTimelineDTO {
    
    private String nodeId;
    private String nodeName;
    private String projectId;
    private String projectName;
    
    // Timeline grouping
    private LocalDateTime timelineDate;
    private String timelineGroup; // TODAY, YESTERDAY, THIS_WEEK, THIS_MONTH, OLDER
    
    // Activities for this timeline entry
    private List<NodeUpdateLogDTO> activities;
    private Integer activityCount;
    
    // Summary information
    private Integer majorUpdateCount;
    private Integer minorUpdateCount;
    
    // Quick stats for this timeline group
    private Integer statusChanges;
    private Integer progressUpdates;
    private Integer assignmentChanges;
    private Integer noteUpdates;
    private Integer taskUpdates;
    private Integer galleryUpdates;
    
    // Participants in this timeline group
    private List<String> activeUsers;
    private List<String> activeUserNames;
    
    // Date range for this group
    private LocalDateTime groupStartDate;
    private LocalDateTime groupEndDate;
    
    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }
    
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public LocalDateTime getTimelineDate() {
        return timelineDate;
    }
    
    public void setTimelineDate(LocalDateTime timelineDate) {
        this.timelineDate = timelineDate;
    }
    
    public String getTimelineGroup() {
        return timelineGroup;
    }
    
    public void setTimelineGroup(String timelineGroup) {
        this.timelineGroup = timelineGroup;
    }
    
    public List<NodeUpdateLogDTO> getActivities() {
        return activities;
    }
    
    public void setActivities(List<NodeUpdateLogDTO> activities) {
        this.activities = activities;
    }
    
    public Integer getActivityCount() {
        return activityCount;
    }
    
    public void setActivityCount(Integer activityCount) {
        this.activityCount = activityCount;
    }
    
    public Integer getMajorUpdateCount() {
        return majorUpdateCount;
    }
    
    public void setMajorUpdateCount(Integer majorUpdateCount) {
        this.majorUpdateCount = majorUpdateCount;
    }
    
    public Integer getMinorUpdateCount() {
        return minorUpdateCount;
    }
    
    public void setMinorUpdateCount(Integer minorUpdateCount) {
        this.minorUpdateCount = minorUpdateCount;
    }
    
    public Integer getStatusChanges() {
        return statusChanges;
    }
    
    public void setStatusChanges(Integer statusChanges) {
        this.statusChanges = statusChanges;
    }
    
    public Integer getProgressUpdates() {
        return progressUpdates;
    }
    
    public void setProgressUpdates(Integer progressUpdates) {
        this.progressUpdates = progressUpdates;
    }
    
    public Integer getAssignmentChanges() {
        return assignmentChanges;
    }
    
    public void setAssignmentChanges(Integer assignmentChanges) {
        this.assignmentChanges = assignmentChanges;
    }
    
    public Integer getNoteUpdates() {
        return noteUpdates;
    }
    
    public void setNoteUpdates(Integer noteUpdates) {
        this.noteUpdates = noteUpdates;
    }
    
    public Integer getTaskUpdates() {
        return taskUpdates;
    }
    
    public void setTaskUpdates(Integer taskUpdates) {
        this.taskUpdates = taskUpdates;
    }
    
    public Integer getGalleryUpdates() {
        return galleryUpdates;
    }
    
    public void setGalleryUpdates(Integer galleryUpdates) {
        this.galleryUpdates = galleryUpdates;
    }
    
    public List<String> getActiveUsers() {
        return activeUsers;
    }
    
    public void setActiveUsers(List<String> activeUsers) {
        this.activeUsers = activeUsers;
    }
    
    public List<String> getActiveUserNames() {
        return activeUserNames;
    }
    
    public void setActiveUserNames(List<String> activeUserNames) {
        this.activeUserNames = activeUserNames;
    }
    
    public LocalDateTime getGroupStartDate() {
        return groupStartDate;
    }
    
    public void setGroupStartDate(LocalDateTime groupStartDate) {
        this.groupStartDate = groupStartDate;
    }
    
    public LocalDateTime getGroupEndDate() {
        return groupEndDate;
    }
    
    public void setGroupEndDate(LocalDateTime groupEndDate) {
        this.groupEndDate = groupEndDate;
    }
}
