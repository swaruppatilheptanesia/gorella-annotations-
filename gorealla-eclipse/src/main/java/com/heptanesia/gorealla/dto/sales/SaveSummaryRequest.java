package com.heptanesia.gorealla.dto.sales;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for saving AI-generated conversation summary
 */
public class SaveSummaryRequest {
    
    @NotBlank(message = "Summary text is required")
    private String summary;
    
    public SaveSummaryRequest() {
    }
    
    public SaveSummaryRequest(String summary) {
        this.summary = summary;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
}