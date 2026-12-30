package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

//User Registration Request
public class UserRegistrationRequest {
 
 @NotBlank(message = "Mobile number is required")
 @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
 private String mobile;
 
 @NotBlank(message = "Email is required")
 @jakarta.validation.constraints.Email(message = "Invalid email format")
 private String email;
 
 @NotBlank(message = "Password is required")
 @Size(min = 6, message = "Password must be at least 6 characters")
 private String password;
 
 @NotBlank(message = "Short name is required")
 @Size(max = 50, message = "Short name must not exceed 50 characters")
 private String shortName;
 
 @Size(max = 150, message = "Full name must not exceed 150 characters")
 private String fullName;
 
 private String deviceId;
 
 // Getters and Setters
 public String getMobile() {
     return mobile;
 }
 
 public void setMobile(String mobile) {
     this.mobile = mobile;
 }
 
 public String getEmail() {
     return email;
 }
 
 public void setEmail(String email) {
     this.email = email;
 }
 
 public String getPassword() {
     return password;
 }
 
 public void setPassword(String password) {
     this.password = password;
 }
 
 public String getShortName() {
     return shortName;
 }
 
 public void setShortName(String shortName) {
     this.shortName = shortName;
 }
 
 public String getFullName() {
     return fullName;
 }
 
 public void setFullName(String fullName) {
     this.fullName = fullName;
 }
 
 public String getDeviceId() {
     return deviceId;
 }
 
 public void setDeviceId(String deviceId) {
     this.deviceId = deviceId;
 }
}

