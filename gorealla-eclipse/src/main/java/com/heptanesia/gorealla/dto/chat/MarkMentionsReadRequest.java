package com.heptanesia.gorealla.dto.chat;

import jakarta.validation.constraints.*;
import java.util.List;

public class MarkMentionsReadRequest {
    @NotEmpty(message = "Mention IDs cannot be empty")
    private List<String> mentionIds;
    
    // Getters and Setters
    public List<String> getMentionIds() {
        return mentionIds;
    }
    
    public void setMentionIds(List<String> mentionIds) {
        this.mentionIds = mentionIds;
    }
}