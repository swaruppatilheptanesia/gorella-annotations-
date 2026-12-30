package com.heptanesia.gorealla.dto.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class VoiceNoteRequest {
    
    @NotNull(message = "Audio file is required")
    private MultipartFile audioFile;
    
    @NotBlank(message = "Sender type is required")
    private String senderType;
    
    @NotBlank(message = "Sender ID is required")
    private String senderId;
    
    private String model; // Whisper model (optional)
    
    private String language; // Language hint (optional)
    
    private Boolean transcribeOnly; // If true, only transcribe without AI response
    
    // Constructors
    public VoiceNoteRequest() {
    }
    
    // Getters and Setters
    public MultipartFile getAudioFile() {
        return audioFile;
    }
    
    public void setAudioFile(MultipartFile audioFile) {
        this.audioFile = audioFile;
    }
    
    public String getSenderType() {
        return senderType;
    }
    
    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }
    
    public String getSenderId() {
        return senderId;
    }
    
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public Boolean getTranscribeOnly() {
        return transcribeOnly;
    }
    
    public void setTranscribeOnly(Boolean transcribeOnly) {
        this.transcribeOnly = transcribeOnly;
    }
}