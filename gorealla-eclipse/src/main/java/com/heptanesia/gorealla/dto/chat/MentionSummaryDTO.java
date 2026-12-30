package com.heptanesia.gorealla.dto.chat;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentionSummaryDTO {
    private String userId;
    private String userName;
    private Integer totalMentions;
    private Integer unreadMentions;
    private Integer commentMentions;
    private Integer taskMentions;
    private Integer chatMentions;
    private LocalDateTime latestMentionDate;
    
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
    
    public Integer getTotalMentions() {
        return totalMentions;
    }
    
    public void setTotalMentions(Integer totalMentions) {
        this.totalMentions = totalMentions;
    }
    
    public Integer getUnreadMentions() {
        return unreadMentions;
    }
    
    public void setUnreadMentions(Integer unreadMentions) {
        this.unreadMentions = unreadMentions;
    }
    
    public Integer getCommentMentions() {
        return commentMentions;
    }
    
    public void setCommentMentions(Integer commentMentions) {
        this.commentMentions = commentMentions;
    }
    
    public Integer getTaskMentions() {
        return taskMentions;
    }
    
    public void setTaskMentions(Integer taskMentions) {
        this.taskMentions = taskMentions;
    }
    
    public Integer getChatMentions() {
        return chatMentions;
    }
    
    public void setChatMentions(Integer chatMentions) {
        this.chatMentions = chatMentions;
    }
    
    public LocalDateTime getLatestMentionDate() {
        return latestMentionDate;
    }
    
    public void setLatestMentionDate(LocalDateTime latestMentionDate) {
        this.latestMentionDate = latestMentionDate;
    }
}