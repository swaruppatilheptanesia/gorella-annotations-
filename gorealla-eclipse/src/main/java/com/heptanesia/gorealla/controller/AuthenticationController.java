package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.LoginResponse;
import com.heptanesia.gorealla.dto.MobileLoginRequest;
import com.heptanesia.gorealla.dto.OTPLoginRequest;
import com.heptanesia.gorealla.dto.UserDTO;
import com.heptanesia.gorealla.dto.UserRegistrationRequest;
import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;
import com.heptanesia.gorealla.dto.SendOTPResponse;
import com.heptanesia.gorealla.dto.OTPGenerateRequest;
import com.heptanesia.gorealla.dto.RefreshTokenRequest;
import com.heptanesia.gorealla.dto.ChangePasswordRequest;
import com.heptanesia.gorealla.dto.ExternalPersonLoginRequest;
import com.heptanesia.gorealla.dto.ExternalPersonRegistrationRequest;
import com.heptanesia.gorealla.dto.PasswordResetRequest;
import com.heptanesia.gorealla.dto.TokenValidationResponse;
import com.heptanesia.gorealla.dto.AccountStatusResponse;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.dto.StakeholderLoginRequest;
import com.heptanesia.gorealla.dto.UnifiedAuthUser;

import com.heptanesia.gorealla.util.ApiResponseBuilder;

import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.AuthenticationService;
import com.heptanesia.gorealla.service.impl.AuthenticationServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);
    
    private final AuthenticationService authenticationService;
    private final AuthenticationServiceImpl authServiceImpl; // For stakeholder methods
    private final ApiResponseBuilder responseBuilder;
    
    public AuthenticationController(AuthenticationService authenticationService,
                                  AuthenticationServiceImpl authServiceImpl,
                                  ApiResponseBuilder responseBuilder) {
        this.authenticationService = authenticationService;
        this.authServiceImpl = authServiceImpl;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== EXISTING USER AUTHENTICATION ENDPOINTS =====
    
    /**
     * Login with mobile number and password (Internal Users)
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody MobileLoginRequest loginRequest,
            HttpServletRequest request) {
        
        logger.info("User login request received for mobile: {}", loginRequest.getMobile());
        
        try {
            LoginResponse response = authenticationService.login(loginRequest);
            return ResponseEntity.ok(
                responseBuilder.success("Login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (AuthenticationException e) {
            logger.error("Authentication failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Login error: ", e);
            throw new ServerErrorException("An error occurred during login");
        }
    }
    
    /**
     * Login with OTP (Internal Users)
     */
    @PostMapping("/login/otp")
    public ResponseEntity<ApiResponse<LoginResponse>> otpLogin(
            @Valid @RequestBody OTPLoginRequest otpLoginRequest,
            HttpServletRequest request) {
        
        logger.info("User OTP login request received for mobile: {}", otpLoginRequest.getMobile());
        
        try {
            LoginResponse response = authenticationService.loginWithOTP(otpLoginRequest);
            return ResponseEntity.ok(
                responseBuilder.success("OTP login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("OTP validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("OTP login error: ", e);
            throw new ServerErrorException("An error occurred during OTP login");
        }
    }
    
    /**
     * Send OTP (Internal Users)
     */
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<SendOTPResponse>> sendOTP(
            @Valid @RequestBody OTPGenerateRequest otpRequest,
            HttpServletRequest request) {
        
        logger.info("Send OTP request received for mobile: {}", otpRequest.getMobile());
        
        try {
            SendOTPResponse response = authenticationService.sendOTP(otpRequest);
            return ResponseEntity.ok(
                responseBuilder.success("OTP sent successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Send OTP error: ", e);
            throw new ServerErrorException("Failed to send OTP");
        }
    }
    
    // ===== NEW STAKEHOLDER AUTHENTICATION ENDPOINTS =====
    
    /**
     * Stakeholder login with email/phone and password
     */
    @PostMapping("/stakeholder/login")
    public ResponseEntity<ApiResponse<LoginResponse>> stakeholderLogin(
            @Valid @RequestBody StakeholderLoginRequest loginRequest,
            HttpServletRequest request) {
        
        logger.info("Stakeholder login request received for: {}", loginRequest.getEmailOrPhone());
        
        try {
            LoginResponse response = authServiceImpl.stakeholderLogin(loginRequest);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (AuthenticationException e) {
            logger.error("Stakeholder authentication failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Stakeholder login error: ", e);
            throw new ServerErrorException("An error occurred during stakeholder login");
        }
    }
    
    /**
     * Send OTP to stakeholder
     */
    @PostMapping("/stakeholder/send-otp")
    public ResponseEntity<ApiResponse<SendOTPResponse>> sendStakeholderOTP(
            @RequestParam @NotBlank String emailOrPhone,
            HttpServletRequest request) {
        
        logger.info("Send stakeholder OTP request received for: {}", emailOrPhone);
        
        try {
            SendOTPResponse response = authServiceImpl.sendStakeholderOTP(emailOrPhone);
            return ResponseEntity.ok(
                responseBuilder.success("OTP sent to stakeholder successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("OTP request validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Send stakeholder OTP error: ", e);
            throw new ServerErrorException("Failed to send OTP to stakeholder");
        }
    }
    
    /**
     * Stakeholder OTP login
     */
    @PostMapping("/stakeholder/login/otp")
    public ResponseEntity<ApiResponse<LoginResponse>> stakeholderOtpLogin(
            @RequestParam @NotBlank String emailOrPhone,
            @RequestParam @NotBlank String otp,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String deviceInfo,
            HttpServletRequest request) {
        
        logger.info("Stakeholder OTP login request received for: {}", emailOrPhone);
        
        try {
            LoginResponse response = authServiceImpl.stakeholderOtpLogin(emailOrPhone, otp, deviceId, deviceInfo);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder OTP login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Stakeholder OTP validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Stakeholder OTP login error: ", e);
            throw new ServerErrorException("An error occurred during stakeholder OTP login");
        }
    }
    
    /**
     * Reset stakeholder password with OTP
     */
    @PostMapping("/stakeholder/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetStakeholderPassword(
            @RequestParam @NotBlank String emailOrPhone,
            @RequestParam @NotBlank String newPassword,
            @RequestParam @NotBlank String otp,
            HttpServletRequest request) {
        
        logger.info("Stakeholder password reset request received for: {}", emailOrPhone);
        
        try {
            authServiceImpl.stakeholderResetPassword(emailOrPhone, newPassword, otp);
            return ResponseEntity.ok(
                responseBuilder.success("Stakeholder password reset successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Password reset validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Stakeholder password reset error: ", e);
            throw new ServerErrorException("Failed to reset stakeholder password");
        }
    }
    
    // ===== UNIFIED AUTH ENDPOINTS =====
    
    /**
     * Get unified auth user information (User or Stakeholder)
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UnifiedAuthUser>> getUnifiedAuthUser(
            @PathVariable String userId,
            HttpServletRequest request) {
        
        logger.info("Get unified auth user request for ID: {}", userId);
        
        try {
            UnifiedAuthUser authUser = authServiceImpl.getUnifiedAuthUser(userId);
            return ResponseEntity.ok(
                responseBuilder.success("User information retrieved successfully", authUser)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("User/Stakeholder not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Get unified user error: ", e);
            throw new ServerErrorException("Failed to retrieve user information");
        }
    }
    
    /**
     * Validate authentication token (works for both Users and Stakeholders)
     */
    @PostMapping("/validate-token")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TokenValidationResponse>> validateToken(
            @RequestHeader("Authorization") String authHeader,
            HttpServletRequest request) {
        
        logger.info("Token validation request received");
        
        try {
            String token = authHeader.replace("Bearer ", "");
            TokenValidationResponse response = authenticationService.validateToken(token);
            return ResponseEntity.ok(
                responseBuilder.success("Token is valid", response)
                    .withPath(request.getRequestURI())
            );
        } catch (AuthenticationException e) {
            logger.error("Token validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Token validation error: ", e);
            throw new ServerErrorException("Failed to validate token");
        }
    }
    
    // ===== EXISTING ENDPOINTS =====
    
    /**
     * Register new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO>> register(
            @Valid @RequestBody UserRegistrationRequest registrationRequest,
            HttpServletRequest request) {
        
        logger.info("User registration request received for email: {}", registrationRequest.getEmail());
        
        try {
            // This would call UserService.createUser() with proper validation
        	UserDTO user = authenticationService.register(registrationRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("User registered successfully", user)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Registration failed - duplicate resource: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Registration error: ", e);
            throw new ServerErrorException("Failed to register user");
        }
    }
    
    /**
     * Change password (Internal Users)
     */
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest,
            Authentication authentication,
            HttpServletRequest request) {
        
        logger.info("Change password request received for user: {}", authentication.getName());
        
        try {
            authenticationService.changePassword(changePasswordRequest);
            return ResponseEntity.ok(
                responseBuilder.success("Password changed successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Password change validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Change password error: ", e);
            throw new ServerErrorException("Failed to change password");
        }
    }
    
    /**
     * Reset password (Internal Users)
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody PasswordResetRequest resetRequest,
            HttpServletRequest request) {
        
        logger.info("Password reset request received");
        
        try {
            authenticationService.resetPassword(resetRequest);
            return ResponseEntity.ok(
                responseBuilder.success("Password reset successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Password reset validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Reset password error: ", e);
            throw new ServerErrorException("Failed to reset password");
        }
    }
    
    /**
     * Refresh token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshRequest,
            HttpServletRequest request) {
        
        logger.info("Token refresh request received");
        
        try {
            LoginResponse response = authenticationService.refreshToken(refreshRequest);
            return ResponseEntity.ok(
                responseBuilder.success("Token refreshed successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (AuthenticationException e) {
            logger.error("Token refresh failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Refresh token error: ", e);
            throw new ServerErrorException("Failed to refresh token");
        }
    }
    
    /**
     * Get account status
     */
    @GetMapping("/account-status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AccountStatusResponse>> getAccountStatus(
            Authentication authentication,
            HttpServletRequest request) {
        
        logger.info("Account status request for user: {}", authentication.getName());
        
        try {
            AccountStatusResponse response = authenticationService.getAccountStatus(authentication.getName());
            return ResponseEntity.ok(
                responseBuilder.success("Account status retrieved successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Get account status error: ", e);
            throw new ServerErrorException("Failed to get account status");
        }
    }
    
    /**
     * Logout
     */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(
            Authentication authentication,
            HttpServletRequest request) {
        
        logger.info("Logout request received for user: {}", authentication.getName());
        
        try {
            // Logout logic (e.g., invalidate token, clear sessions)
            return ResponseEntity.ok(
                responseBuilder.success("Logged out successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Logout error: ", e);
            throw new ServerErrorException("Failed to logout");
        }
    }
    
 // ===== EXTERNAL PERSON AUTHENTICATION ENDPOINTS =====

    /**
     * External person login with email/mobile and password
     */
    @PostMapping("/external/login")
    public ResponseEntity<ApiResponse<LoginResponse>> externalPersonLogin(
            @Valid @RequestBody ExternalPersonLoginRequest loginRequest,
            HttpServletRequest request) {
        
        logger.info("External person login request received for: {}", loginRequest.getEmailOrMobile());
        
        try {
            LoginResponse response = authenticationService.externalPersonLogin(loginRequest);
            return ResponseEntity.ok(
                responseBuilder.success("External person login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (AuthenticationException e) {
            logger.error("External person authentication failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("External person login error: ", e);
            throw new ServerErrorException("An error occurred during external person login");
        }
    }

    /**
     * Send OTP to external person
     */
    @PostMapping("/external/send-otp")
    public ResponseEntity<ApiResponse<SendOTPResponse>> sendExternalPersonOTP(
            @RequestParam @NotBlank String emailOrMobile,
            HttpServletRequest request) {
        
        logger.info("Send external person OTP request received for: {}", emailOrMobile);
        
        try {
            SendOTPResponse response = authenticationService.sendExternalPersonOTP(emailOrMobile);
            return ResponseEntity.ok(
                responseBuilder.success("OTP sent to external person successfully", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("External person not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("OTP request validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Send external person OTP error: ", e);
            throw new ServerErrorException("Failed to send OTP to external person");
        }
    }

    /**
     * External person OTP login
     */
    @PostMapping("/external/login/otp")
    public ResponseEntity<ApiResponse<LoginResponse>> externalPersonOtpLogin(
            @RequestParam @NotBlank String emailOrMobile,
            @RequestParam @NotBlank String otp,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String deviceInfo,
            HttpServletRequest request) {
        
        logger.info("External person OTP login request received for: {}", emailOrMobile);
        
        try {
            LoginResponse response = authenticationService.externalPersonOtpLogin(
                emailOrMobile, otp, deviceId, deviceInfo);
            return ResponseEntity.ok(
                responseBuilder.success("External person OTP login successful", response)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("External person OTP validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("External person OTP login error: ", e);
            throw new ServerErrorException("An error occurred during external person OTP login");
        }
    }

    /**
     * Reset external person password with OTP
     */
    @PostMapping("/external/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetExternalPersonPassword(
            @RequestParam @NotBlank String emailOrMobile,
            @RequestParam @NotBlank String newPassword,
            @RequestParam @NotBlank String otp,
            HttpServletRequest request) {
        
        logger.info("External person password reset request received for: {}", emailOrMobile);
        
        try {
            authenticationService.externalPersonResetPassword(emailOrMobile, newPassword, otp);
            return ResponseEntity.ok(
                responseBuilder.success("External person password reset successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Password reset validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("External person password reset error: ", e);
            throw new ServerErrorException("Failed to reset external person password");
        }
    }

    /**
     * Register new external person
     */
    @PostMapping("/external/register")
    public ResponseEntity<ApiResponse<ExternalPeopleDTO>> registerExternalPerson(
            @Valid @RequestBody ExternalPersonRegistrationRequest registrationRequest,
            HttpServletRequest request) {
        
        logger.info("External person registration request received for email: {}", 
                registrationRequest.getEmail());
        
        try {
            ExternalPeopleDTO externalPerson = authenticationService.registerExternalPerson(registrationRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("External person registered successfully", externalPerson)
                    .withPath(request.getRequestURI())
            );
        } catch (DuplicateResourceException e) {
            logger.error("Registration failed - duplicate resource: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("External person registration error: ", e);
            throw new ServerErrorException("Failed to register external person");
        }
    }
}