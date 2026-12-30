package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalysisHistoryDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    @NotBlank(message = "Analysis ID is required")
    private String analysisId;
    
    @Size(max = 50, message = "Change type must not exceed 50 characters")
    private String changeType;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime changeTimestamp;
    
    @Size(max = 20, message = "Old temperature category must not exceed 20 characters")
    private String oldTemperatureCategory;
    
    @Size(max = 20, message = "New temperature category must not exceed 20 characters")
    private String newTemperatureCategory;
    
    private BigDecimal oldScore;
    
    private BigDecimal newScore;
    
    private BigDecimal scoreDelta;
    
    private String changeReason;
    
    @Size(max = 50, message = "Triggering data type must not exceed 50 characters")
    private String triggeringDataType;
    
    private String triggeringDataId;
    
    @Size(max = 20, message = "Impact level must not exceed 20 characters")
    private String impactLevel;
    
    // Audit fields
    private String insertUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime insertDate;
    
    private String deviceId;
    private String ipAddress;
    private Boolean activeFlag;
    private String updateUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateDate;
    
    // Constructors
    public AnalysisHistoryDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public String getAnalysisId() {
        return analysisId;
    }
    
    public void setAnalysisId(String analysisId) {
        this.analysisId = analysisId;
    }
    
    public String getChangeType() {
        return changeType;
    }
    
    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }
    
    public LocalDateTime getChangeTimestamp() {
        return changeTimestamp;
    }
    
    public void setChangeTimestamp(LocalDateTime changeTimestamp) {
        this.changeTimestamp = changeTimestamp;
    }
    
    public String getOldTemperatureCategory() {
        return oldTemperatureCategory;
    }
    
    public void setOldTemperatureCategory(String oldTemperatureCategory) {
        this.oldTemperatureCategory = oldTemperatureCategory;
    }
    
    public String getNewTemperatureCategory() {
        return newTemperatureCategory;
    }
    
    public void setNewTemperatureCategory(String newTemperatureCategory) {
        this.newTemperatureCategory = newTemperatureCategory;
    }
    
    public BigDecimal getOldScore() {
        return oldScore;
    }
    
    public void setOldScore(BigDecimal oldScore) {
        this.oldScore = oldScore;
    }
    
    public BigDecimal getNewScore() {
        return newScore;
    }
    
    public void setNewScore(BigDecimal newScore) {
        this.newScore = newScore;
    }
    
    public BigDecimal getScoreDelta() {
        return scoreDelta;
    }
    
    public void setScoreDelta(BigDecimal scoreDelta) {
        this.scoreDelta = scoreDelta;
    }
    
    public String getChangeReason() {
        return changeReason;
    }
    
    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }
    
    public String getTriggeringDataType() {
        return triggeringDataType;
    }
    
    public void setTriggeringDataType(String triggeringDataType) {
        this.triggeringDataType = triggeringDataType;
    }
    
    public String getTriggeringDataId() {
        return triggeringDataId;
    }
    
    public void setTriggeringDataId(String triggeringDataId) {
        this.triggeringDataId = triggeringDataId;
    }
    
    public String getImpactLevel() {
        return impactLevel;
    }
    
    public void setImpactLevel(String impactLevel) {
        this.impactLevel = impactLevel;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public String getUpdateUser() {
        return updateUser;
    }
    
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}
    