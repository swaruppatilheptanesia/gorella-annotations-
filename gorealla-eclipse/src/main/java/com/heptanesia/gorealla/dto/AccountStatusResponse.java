package com.heptanesia.gorealla.dto;

public class AccountStatusResponse {
    private boolean active;
    private String message;
    
    public AccountStatusResponse(boolean active, String message) {
        this.active = active;
        this.message = message;
    }
    
    // Getters and setters
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}