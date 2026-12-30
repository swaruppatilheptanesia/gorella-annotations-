package com.heptanesia.gorealla.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

//Send OTP Response
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendOTPResponse {
 
 private boolean success;
 private String message;
 private Integer retryAfterSeconds;
 private LocalDateTime otpSentAt;
 
 // Constructors
 public SendOTPResponse() {
     this.otpSentAt = LocalDateTime.now();
 }
 
 public SendOTPResponse(boolean success, String message) {
     this();
     this.success = success;
     this.message = message;
 }
 
 public SendOTPResponse(boolean success, String message, Integer retryAfterSeconds) {
     this();
     this.success = success;
     this.message = message;
     this.retryAfterSeconds = retryAfterSeconds;
 }
 
 // Getters and Setters
 public boolean isSuccess() {
     return success;
 }
 
 public void setSuccess(boolean success) {
     this.success = success;
 }
 
 public String getMessage() {
     return message;
 }
 
 public void setMessage(String message) {
     this.message = message;
 }
 
 public Integer getRetryAfterSeconds() {
     return retryAfterSeconds;
 }
 
 public void setRetryAfterSeconds(Integer retryAfterSeconds) {
     this.retryAfterSeconds = retryAfterSeconds;
 }
 
 public LocalDateTime getOtpSentAt() {
     return otpSentAt;
 }
 
 public void setOtpSentAt(LocalDateTime otpSentAt) {
     this.otpSentAt = otpSentAt;
 }
}