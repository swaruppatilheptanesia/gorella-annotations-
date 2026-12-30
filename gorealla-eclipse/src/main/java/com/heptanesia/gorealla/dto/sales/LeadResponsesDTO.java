package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadResponsesDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    @NotBlank(message = "Interaction ID is required")
    private String interactionId;
    
    @NotBlank(message = "Question ID is required")
    private String questionId;
    
    private String questionText;
    
    private String textResponse;
    
    private BigDecimal numericResponse;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateResponse;
    
    @Size(max = 200, message = "Single choice response must not exceed 200 characters")
    private String singleChoiceResponse;
    
    private String multipleChoiceResponse;
    
    @NotBlank(message = "Response type is required")
    @Size(max = 20, message = "Response type must not exceed 20 characters")
    private String responseType;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime responseTimestamp;
    
    private Integer responseDuration;
    
    @Size(max = 20, message = "Response source must not exceed 20 characters")
    private String responseSource;
    
    private Boolean isEdited;
    
    private String editHistory;
    
    private BigDecimal confidenceScore;
    
    @Size(max = 20, message = "Response quality must not exceed 20 characters")
    private String responseQuality;
    
    private BigDecimal contributionToScore;
    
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
    public LeadResponsesDTO() {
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
    
    public String getInteractionId() {
        return interactionId;
    }
    
    public void setInteractionId(String interactionId) {
        this.interactionId = interactionId;
    }
    
    public String getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public String getTextResponse() {
        return textResponse;
    }
    
    public void setTextResponse(String textResponse) {
        this.textResponse = textResponse;
    }
    
    public BigDecimal getNumericResponse() {
        return numericResponse;
    }
    
    public void setNumericResponse(BigDecimal numericResponse) {
        this.numericResponse = numericResponse;
    }
    
    public LocalDate getDateResponse() {
        return dateResponse;
    }
    
    public void setDateResponse(LocalDate dateResponse) {
        this.dateResponse = dateResponse;
    }
    
    public String getSingleChoiceResponse() {
        return singleChoiceResponse;
    }
    
    public void setSingleChoiceResponse(String singleChoiceResponse) {
        this.singleChoiceResponse = singleChoiceResponse;
    }
    
    public String getMultipleChoiceResponse() {
        return multipleChoiceResponse;
    }
    
    public void setMultipleChoiceResponse(String multipleChoiceResponse) {
        this.multipleChoiceResponse = multipleChoiceResponse;
    }
    
    public String getResponseType() {
        return responseType;
    }
    
    public void setResponseType(String responseType) {
        this.responseType = responseType;
    }
    
    public LocalDateTime getResponseTimestamp() {
        return responseTimestamp;
    }
    
    public void setResponseTimestamp(LocalDateTime responseTimestamp) {
        this.responseTimestamp = responseTimestamp;
    }
    
    public Integer getResponseDuration() {
        return responseDuration;
    }
    
    public void setResponseDuration(Integer responseDuration) {
        this.responseDuration = responseDuration;
    }
    
    public String getResponseSource() {
        return responseSource;
    }
    
    public void setResponseSource(String responseSource) {
        this.responseSource = responseSource;
    }
    
    public Boolean getIsEdited() {
        return isEdited;
    }
    
    public void setIsEdited(Boolean isEdited) {
        this.isEdited = isEdited;
    }
    
    public String getEditHistory() {
        return editHistory;
    }
    
    public void setEditHistory(String editHistory) {
        this.editHistory = editHistory;
    }
    
    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }
    
    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
    
    public String getResponseQuality() {
        return responseQuality;
    }
    
    public void setResponseQuality(String responseQuality) {
        this.responseQuality = responseQuality;
    }
    
    public BigDecimal getContributionToScore() {
        return contributionToScore;
    }
    
    public void setContributionToScore(BigDecimal contributionToScore) {
        this.contributionToScore = contributionToScore;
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
