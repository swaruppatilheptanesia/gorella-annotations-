package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VoiceChatResponse {
    
    private LeadMessagesDTO voiceMessage;
    private String transcription;
    private String detectedLanguage;
    private Double transcriptionDuration;
    private LeadMessagesDTO aiResponse;
    private Boolean success;
    private String error;
    
    // Constructors
    public VoiceChatResponse() {
    }
    
    public VoiceChatResponse(boolean success) {
        this.success = success;
    }
    
    // Getters and Setters
    public LeadMessagesDTO getVoiceMessage() {
        return voiceMessage;
    }
    
    public void setVoiceMessage(LeadMessagesDTO voiceMessage) {
        this.voiceMessage = voiceMessage;
    }
    
    public String getTranscription() {
        return transcription;
    }
    
    public void setTranscription(String transcription) {
        this.transcription = transcription;
    }
    
    public String getDetectedLanguage() {
        return detectedLanguage;
    }
    
    public void setDetectedLanguage(String detectedLanguage) {
        this.detectedLanguage = detectedLanguage;
    }
    
    public Double getTranscriptionDuration() {
        return transcriptionDuration;
    }
    
    public void setTranscriptionDuration(Double transcriptionDuration) {
        this.transcriptionDuration = transcriptionDuration;
    }
    
    public LeadMessagesDTO getAiResponse() {
        return aiResponse;
    }
    
    public void setAiResponse(LeadMessagesDTO aiResponse) {
        this.aiResponse = aiResponse;
    }
    
    public Boolean getSuccess() {
        return success;
    }
    
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
}