package com.heptanesia.gorealla.dto.pin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateNoteRequest {
    
    @NotBlank(message = "Note text is required")
    @Size(max = 2000, message = "Note text cannot exceed 2000 characters")
    private String noteText;
    
    // Constructors
    public UpdateNoteRequest() {}
    
    public UpdateNoteRequest(String noteText) {
        this.noteText = noteText;
    }
    
    // Getters and Setters
    public String getNoteText() {
        return noteText;
    }
    
    public void setNoteText(String noteText) {
        this.noteText = noteText;
    }
}