package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

//OTP Login Request
public class OTPLoginRequest {
 
 @NotBlank(message = "Mobile number is required")
 @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
 private String mobile;
 
 @NotBlank(message = "OTP is required")
 @Pattern(regexp = "^\\d{6}$", message = "OTP must be 6 digits")
 private String otp;
 
 private String deviceId;
 
 // Getters and Setters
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
 
 public String getDeviceId() {
     return deviceId;
 }
 
 public void setDeviceId(String deviceId) {
     this.deviceId = deviceId;
 }
}