package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Request DTO for creating new lead with voice message
 * Used when a user sends their first voice message to create a lead conversation
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateLeadWithVoiceRequest {
    
    @NotBlank(message = "Event ID is required")
    @Size(max = 36, message = "Event ID must not exceed 36 characters")
    private String eventId;
    
    @NotNull(message = "Audio file is required")
    private MultipartFile audioFile;
    
    @NotBlank(message = "Sender type is required")
    @Size(max = 20, message = "Sender type must not exceed 20 characters")
    private String senderType; // TeamMember, ExternalPerson, etc.
    
    @NotBlank(message = "Sender ID is required")
    @Size(max = 36, message = "Sender ID must not exceed 36 characters")
    private String senderId;
    
    @Size(max = 50, message = "Model must not exceed 50 characters")
    private String model; // Optional, for Whisper model selection
    
    @Size(max = 10, message = "Language must not exceed 10 characters")
    private String language; // Optional, language hint for transcription
    
    // Constructors
    public CreateLeadWithVoiceRequest() {
    }
    
    // Getters and Setters
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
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
}