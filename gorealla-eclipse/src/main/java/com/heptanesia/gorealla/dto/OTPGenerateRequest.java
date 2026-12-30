package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

//OTP Generate Request
public class OTPGenerateRequest {
 
 @NotBlank(message = "Mobile number is required")
 @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
 private String mobile;
 
 private String purpose; // login, registration, forgotPassword
 
 // Getters and Setters
 public String getMobile() {
     return mobile;
 }
 
 public void setMobile(String mobile) {
     this.mobile = mobile;
 }
 
 public String getPurpose() {
     return purpose;
 }
 
 public void setPurpose(String purpose) {
     this.purpose = purpose;
 }
}