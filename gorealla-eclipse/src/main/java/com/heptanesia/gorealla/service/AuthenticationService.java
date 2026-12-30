package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.*;
import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;

public interface AuthenticationService {
    
    // Authentication methods
    LoginResponse login(MobileLoginRequest loginRequest);
    LoginResponse loginWithOTP(OTPLoginRequest otpLoginRequest);
    LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);
    void logout(String userId);
    
    // Registration
    UserDTO register(UserRegistrationRequest registrationRequest);
    
    // OTP operations
    SendOTPResponse sendOTP(OTPGenerateRequest otpRequest);
    boolean verifyOTP(OTPVerifyRequest otpVerifyRequest);
    
    // Password operations
    void changePassword(ChangePasswordRequest changePasswordRequest);
    void forgotPassword(String mobile);
    void resetPassword(PasswordResetRequest resetRequest);
    void resetPasswordWithOTP(String mobile, String otp, String newPassword);
    
    // Token validation
    TokenValidationResponse validateToken(String token);
    String getUserIdFromToken(String token);
    String getRoleFromToken(String token);
    
    // Account security
    void handleFailedLogin(String mobile);
    void unlockAccountIfEligible(String mobile);
    boolean isAccountLocked(String mobile);
	AccountStatusResponse getAccountStatus(String identifier);
	
	/**
	 * External person login with email/mobile and password
	 */
	LoginResponse externalPersonLogin(ExternalPersonLoginRequest loginRequest);

	/**
	 * Send OTP to external person
	 */
	SendOTPResponse sendExternalPersonOTP(String emailOrMobile);

	/**
	 * External person OTP login
	 */
	LoginResponse externalPersonOtpLogin(String emailOrMobile, String otp, String deviceId, String deviceInfo);

	/**
	 * Reset external person password with OTP
	 */
	void externalPersonResetPassword(String emailOrMobile, String newPassword, String otp);

	/**
	 * Register new external person
	 */
	ExternalPeopleDTO registerExternalPerson(ExternalPersonRegistrationRequest registrationRequest);

	/**
	 * Get unified auth user (works for User, Stakeholder, or ExternalPerson)
	 */
	UnifiedAuthUser getUnifiedAuthUser(String userId);
}