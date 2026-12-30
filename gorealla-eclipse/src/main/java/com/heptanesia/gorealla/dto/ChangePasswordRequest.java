package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

//Change Password Request
public class ChangePasswordRequest {
 
 @NotBlank(message = "Mobile number is required")
 @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
 private String mobile;
 
 private String oldPassword; // Either old password or OTP
 
 private String otp; // Either old password or OTP
 
 @NotBlank(message = "New password is required")
 @Size(min = 6, message = "Password must be at least 6 characters")
 private String newPassword;
 
 // Getters and Setters
 public String getMobile() {
     return mobile;
 }
 
 public void setMobile(String mobile) {
     this.mobile = mobile;
 }
 
 public String getOldPassword() {
     return oldPassword;
 }
 
 public void setOldPassword(String oldPassword) {
     this.oldPassword = oldPassword;
 }
 
 public String getOtp() {
     return otp;
 }
 
 public void setOtp(String otp) {
     this.otp = otp;
 }
 
 public String getNewPassword() {
     return newPassword;
 }
 
 public void setNewPassword(String newPassword) {
     this.newPassword = newPassword;
 }
}

