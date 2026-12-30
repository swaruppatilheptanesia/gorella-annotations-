package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ExternalPersonLoginRequest {
    
    @NotBlank(message = "Email or mobile is required")
    private String emailOrMobile;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 255, message = "Password must be between 6 and 255 characters")
    private String password;
    
    @Pattern(regexp = "^(email|mobile)$", message = "Login type must be 'email' or 'mobile'")
    private String loginType = "mobile"; // Default to mobile
    
    private String deviceId;
    private String deviceInfo;
    
    // Constructors
    public ExternalPersonLoginRequest() {}
    
    public ExternalPersonLoginRequest(String emailOrMobile, String password) {
        this.emailOrMobile = emailOrMobile;
        this.password = password;
    }
    
    // Getters and Setters
    public String getEmailOrMobile() {
        return emailOrMobile;
    }
    
    public void setEmailOrMobile(String emailOrMobile) {
        this.emailOrMobile = emailOrMobile;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getLoginType() {
        return loginType;
    }
    
    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getDeviceInfo() {
        return deviceInfo;
    }
    
    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}