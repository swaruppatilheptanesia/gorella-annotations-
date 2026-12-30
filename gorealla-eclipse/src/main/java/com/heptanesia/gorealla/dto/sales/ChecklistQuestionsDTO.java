package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChecklistQuestionsDTO {
    
    private String recCode;
    
    @NotBlank(message = "Source type is required")
    @Size(max = 20, message = "Source type must not exceed 20 characters")
    private String sourceType;
    
    private String checklistTemplateId;
    private String checklistTemplateName;
    
    private String eventId;
    private String eventName;
    
    @NotBlank(message = "Question text is required")
    private String questionText;
    
    @NotBlank(message = "Question type is required")
    @Size(max = 20, message = "Question type must not exceed 20 characters")
    private String questionType;
    
    private Boolean isRequired;
    
    private Integer displayOrder;
    
    private String choiceOptions;
    
    private String validationRules;
    
    private String helpText;
    
    @Size(max = 200, message = "Placeholder text must not exceed 200 characters")
    private String placeholderText;
    
    private BigDecimal questionWeight;
    
    private String scoringRules;
    
    @Size(max = 50, message = "Question category must not exceed 50 characters")
    private String questionCategory;
    
    private Boolean isAIAnalyzed;
    
    private Integer questionVersion;
    
    private Boolean modifiedAfterEventStart;
    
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
    public ChecklistQuestionsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getChecklistTemplateId() {
        return checklistTemplateId;
    }
    
    public void setChecklistTemplateId(String checklistTemplateId) {
        this.checklistTemplateId = checklistTemplateId;
    }
    
    public String getChecklistTemplateName() {
        return checklistTemplateName;
    }
    
    public void setChecklistTemplateName(String checklistTemplateName) {
        this.checklistTemplateName = checklistTemplateName;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getEventName() {
        return eventName;
    }
    
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public String getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getChoiceOptions() {
        return choiceOptions;
    }
    
    public void setChoiceOptions(String choiceOptions) {
        this.choiceOptions = choiceOptions;
    }
    
    public String getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(String validationRules) {
        this.validationRules = validationRules;
    }
    
    public String getHelpText() {
        return helpText;
    }
    
    public void setHelpText(String helpText) {
        this.helpText = helpText;
    }
    
    public String getPlaceholderText() {
        return placeholderText;
    }
    
    public void setPlaceholderText(String placeholderText) {
        this.placeholderText = placeholderText;
    }
    
    public BigDecimal getQuestionWeight() {
        return questionWeight;
    }
    
    public void setQuestionWeight(BigDecimal questionWeight) {
        this.questionWeight = questionWeight;
    }
    
    public String getScoringRules() {
        return scoringRules;
    }
    
    public void setScoringRules(String scoringRules) {
        this.scoringRules = scoringRules;
    }
    
    public String getQuestionCategory() {
        return questionCategory;
    }
    
    public void setQuestionCategory(String questionCategory) {
        this.questionCategory = questionCategory;
    }
    
    public Boolean getIsAIAnalyzed() {
        return isAIAnalyzed;
    }
    
    public void setIsAIAnalyzed(Boolean isAIAnalyzed) {
        this.isAIAnalyzed = isAIAnalyzed;
    }
    
    public Integer getQuestionVersion() {
        return questionVersion;
    }
    
    public void setQuestionVersion(Integer questionVersion) {
        this.questionVersion = questionVersion;
    }
    
    public Boolean getModifiedAfterEventStart() {
        return modifiedAfterEventStart;
    }
    
    public void setModifiedAfterEventStart(Boolean modifiedAfterEventStart) {
        this.modifiedAfterEventStart = modifiedAfterEventStart;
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
