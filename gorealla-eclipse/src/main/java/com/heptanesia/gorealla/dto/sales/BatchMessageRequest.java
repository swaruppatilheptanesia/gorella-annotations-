package com.heptanesia.gorealla.dto.sales;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Request DTO for saving messages in batch
 * Used to save conversation history when EventLead is created
 */
public class BatchMessageRequest {
    
    @NotBlank(message = "EventLead ID is required")
    @Size(max = 36, message = "EventLead ID must not exceed 36 characters")
    private String eventLeadId;
    
    @NotEmpty(message = "Messages list cannot be empty")
    @Valid
    private List<BatchMessageItem> messages;
    
    // Constructors
    public BatchMessageRequest() {
    }
    
    public BatchMessageRequest(String eventLeadId, List<BatchMessageItem> messages) {
        this.eventLeadId = eventLeadId;
        this.messages = messages;
    }
    
    // Getters and Setters
    public String getEventLeadId() {
        return eventLeadId;
    }
    
    public void setEventLeadId(String eventLeadId) {
        this.eventLeadId = eventLeadId;
    }
    
    public List<BatchMessageItem> getMessages() {
        return messages;
    }
    
    public void setMessages(List<BatchMessageItem> messages) {
        this.messages = messages;
    }
}