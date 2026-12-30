package com.heptanesia.gorealla.dto;

public class PasswordResetRequest {
    @jakarta.validation.constraints.NotBlank(message = "Mobile number is required")
    private String mobile;
    
    @jakarta.validation.constraints.NotBlank(message = "OTP is required")
    @jakarta.validation.constraints.Size(min = 6, max = 6, message = "OTP must be 6 digits")
    private String otp;
    
    // @NotBlank(message = "Old password is required")
    private String oldPassword;
    
    @jakarta.validation.constraints.NotBlank(message = "New password is required")
    @jakarta.validation.constraints.Size(min = 8, message = "Password must be at least 8 characters")
    @jakarta.validation.constraints.Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
        message = "Password must contain at least one uppercase, lowercase, digit and special character"
    )
    private String newPassword;
    
    // Getters and setters
    public String getMobile() {
        return mobile;
    }
    
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    
    public String getOtp() {
        return otp;
    }
    
    public void setOtp(String otp) {
        this.otp = otp;
    }
    
    public String getOldPassword() {
        return oldPassword;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}