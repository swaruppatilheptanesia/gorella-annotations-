package com.heptanesia.gorealla.dto;

import java.time.LocalDateTime;
import com.heptanesia.gorealla.dto.common.AuthenticatedUser;
import com.fasterxml.jackson.annotation.JsonInclude;

//Login Response
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {
 
 private String accessToken;
 private String refreshToken;
 private String tokenType = "Bearer";
 private Long expiresIn; // seconds
 private AuthenticatedUser user;
 private LocalDateTime loginTime;
 
 // Constructors
 public LoginResponse() {
     this.loginTime = LocalDateTime.now();
 }
 
 public LoginResponse(String accessToken, String refreshToken, Long expiresIn, AuthenticatedUser user) {
     this();
     this.accessToken = accessToken;
     this.refreshToken = refreshToken;
     this.expiresIn = expiresIn;
     this.user = user;
 }
 
 // Getters and Setters
 public String getAccessToken() {
     return accessToken;
 }
 
 public void setAccessToken(String accessToken) {
     this.accessToken = accessToken;
 }
 
 public String getRefreshToken() {
     return refreshToken;
 }
 
 public void setRefreshToken(String refreshToken) {
     this.refreshToken = refreshToken;
 }
 
 public String getTokenType() {
     return tokenType;
 }
 
 public void setTokenType(String tokenType) {
     this.tokenType = tokenType;
 }
 
 public Long getExpiresIn() {
     return expiresIn;
 }
 
 public void setExpiresIn(Long expiresIn) {
     this.expiresIn = expiresIn;
 }
 
 public AuthenticatedUser getUser() {
     return user;
 }
 
 public void setUser(AuthenticatedUser user) {
     this.user = user;
 }
 
 public LocalDateTime getLoginTime() {
     return loginTime;
 }
 
 public void setLoginTime(LocalDateTime loginTime) {
     this.loginTime = loginTime;
 }
}