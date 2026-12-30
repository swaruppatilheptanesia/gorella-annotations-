package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadNotesDTO {
    
    private String recCode;
    
    @NotBlank(message = "Event lead ID is required")
    private String eventLeadId;
    
    private String interactionId;
    
    @NotBlank(message = "Note type is required")
    @Size(max = 20, message = "Note type must not exceed 20 characters")
    private String noteType;
    
    @Size(max = 50, message = "Note category must not exceed 50 characters")
    private String noteCategory;
    
    private String noteText;
    
    @Size(max = 500, message = "Audio path must not exceed 500 characters")
    private String audioPath;
    
    private Integer audioDuration;
    
    private String audioTranscription;
    
    private BigDecimal transcriptionConfidence;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime noteTimestamp;
    
    private Boolean isPrivate;
    
    private Boolean isImportant;
    
    private Boolean isAnalyzedByAI;
    
    private BigDecimal aiSentimentScore;
    
    private String aiKeyInsights;
    
    private String aiBuyingSignals;
    
    private String aiPainPoints;
    
    private BigDecimal aiContributionToScore;
    
    private String noteTags;
    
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
    public LeadNotesDTO() {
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
    
    public String getNoteType() {
        return noteType;
    }
    
    public void setNoteType(String noteType) {
        this.noteType = noteType;
    }
    
    public String getNoteCategory() {
        return noteCategory;
    }
    
    public void setNoteCategory(String noteCategory) {
        this.noteCategory = noteCategory;
    }
    
    public String getNoteText() {
        return noteText;
    }
    
    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }
    
    public String getAudioPath() {
        return audioPath;
    }
    
    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
    
    public Integer getAudioDuration() {
        return audioDuration;
    }
    
    public void setAudioDuration(Integer audioDuration) {
        this.audioDuration = audioDuration;
    }
    
    public String getAudioTranscription() {
        return audioTranscription;
    }
    
    public void setAudioTranscription(String audioTranscription) {
        this.audioTranscription = audioTranscription;
    }
    
    public BigDecimal getTranscriptionConfidence() {
        return transcriptionConfidence;
    }
    
    public void setTranscriptionConfidence(BigDecimal transcriptionConfidence) {
        this.transcriptionConfidence = transcriptionConfidence;
    }
    
    public LocalDateTime getNoteTimestamp() {
        return noteTimestamp;
    }
    
    public void setNoteTimestamp(LocalDateTime noteTimestamp) {
        this.noteTimestamp = noteTimestamp;
    }
    
    public Boolean getIsPrivate() {
        return isPrivate;
    }
    
    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public Boolean getIsImportant() {
        return isImportant;
    }
    
    public void setIsImportant(Boolean isImportant) {
        this.isImportant = isImportant;
    }
    
    public Boolean getIsAnalyzedByAI() {
        return isAnalyzedByAI;
    }
    
    public void setIsAnalyzedByAI(Boolean isAnalyzedByAI) {
        this.isAnalyzedByAI = isAnalyzedByAI;
    }
    
    public BigDecimal getAiSentimentScore() {
        return aiSentimentScore;
    }
    
    public void setAiSentimentScore(BigDecimal aiSentimentScore) {
        this.aiSentimentScore = aiSentimentScore;
    }
    
    public String getAiKeyInsights() {
        return aiKeyInsights;
    }
    
    public void setAiKeyInsights(String aiKeyInsights) {
        this.aiKeyInsights = aiKeyInsights;
    }
    
    public String getAiBuyingSignals() {
        return aiBuyingSignals;
    }
    
    public void setAiBuyingSignals(String aiBuyingSignals) {
        this.aiBuyingSignals = aiBuyingSignals;
    }
    
    public String getAiPainPoints() {
        return aiPainPoints;
    }
    
    public void setAiPainPoints(String aiPainPoints) {
        this.aiPainPoints = aiPainPoints;
    }
    
    public BigDecimal getAiContributionToScore() {
        return aiContributionToScore;
    }
    
    public void setAiContributionToScore(BigDecimal aiContributionToScore) {
        this.aiContributionToScore = aiContributionToScore;
    }
    
    public String getNoteTags() {
        return noteTags;
    }
    
    public void setNoteTags(String noteTags) {
        this.noteTags = noteTags;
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
