package com.heptanesia.gorealla.dto;

import jakarta.validation.constraints.NotBlank;

//Refresh Token Request
public class RefreshTokenRequest {
 
 @NotBlank(message = "Refresh token is required")
 private String refreshToken;
 
 // Getters and Setters
 public String getRefreshToken() {
     return refreshToken;
 }
 
 public void setRefreshToken(String refreshToken) {
     this.refreshToken = refreshToken;
 }
}

