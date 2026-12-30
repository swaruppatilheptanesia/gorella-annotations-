package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.*;
import com.heptanesia.gorealla.dto.sales.ExternalPeopleDTO;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.User;
import com.heptanesia.gorealla.model.sales.ExternalPeople;
import com.heptanesia.gorealla.model.Stakeholders;
import com.heptanesia.gorealla.repository.UserRepository;
import com.heptanesia.gorealla.repository.ExternalPeopleRepository;
import com.heptanesia.gorealla.repository.StakeholdersRepository;
import com.heptanesia.gorealla.security.AuthResponseBuilder;
import com.heptanesia.gorealla.security.JwtUtil;
import com.heptanesia.gorealla.service.AuthenticationService;
import com.heptanesia.gorealla.service.SMSService;
import com.heptanesia.gorealla.service.UserService;
import com.heptanesia.gorealla.util.AppConstants;
import com.heptanesia.gorealla.util.MobileNumberValidator;
import com.heptanesia.gorealla.util.OTPGenerator;
import com.heptanesia.gorealla.exception.DuplicateResourceException;
import com.heptanesia.gorealla.exception.InvalidOTPException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationServiceImpl.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StakeholdersRepository stakeholdersRepository;
    
    @Autowired
    private ExternalPeopleRepository externalPeopleRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private AuthResponseBuilder authResponseBuilder;
    
    @Autowired
    @SuppressWarnings("all")
    private SMSService smsService;
    
    @Value("${security.otp.expiry-minutes}")
    private int otpExpiryMinutes;
    
    @Value("${security.otp.cooldown-minutes}")
    private int otpCooldownSeconds;
    
    @Value("${security.max-login-attempts}")
    private int maxLoginAttempts;
    
    @Value("${security.account-lock-duration}")
    private int accountLockDurationMinutes;
    
    // ===== EXISTING USER METHODS =====
    
    @Override
    public void logout(String userId) {
        logger.info("Logout request for user: {}", userId);
        // Logout logic can be implemented here (invalidate tokens, clear sessions, etc.)
        // For JWT-based auth, logout is typically handled client-side by discarding the token
    }
    
    @Override
    public UserDTO register(UserRegistrationRequest registrationRequest) {
        logger.info("New user registration for mobile: {}", registrationRequest.getMobile());
        
        // Validate mobile format
        String formattedMobile = MobileNumberValidator.formatIndianMobile(registrationRequest.getMobile());
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        // Check if user already exists
        if (!userService.isEmailAvailable(registrationRequest.getEmail())) {
            throw new DuplicateResourceException("User", "email", registrationRequest.getEmail());
        }
        
        if (!userService.isMobileAvailable(formattedMobile)) {
            throw new DuplicateResourceException("User", "mobile", formattedMobile);
        }
        
        // Create user DTO
        UserDTO userDTO = UserDTO.builder()
                .email(registrationRequest.getEmail())
                .mobile(formattedMobile)
                .password(registrationRequest.getPassword())
                .shortName(registrationRequest.getShortName())
                .fullName(registrationRequest.getFullName())
                .userRole(AppConstants.ROLE_USER)
                .build();
        
        return userService.createUser(userDTO);
    }
    
    @Override
    public boolean verifyOTP(OTPVerifyRequest otpVerifyRequest) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(otpVerifyRequest.getMobile());
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        return userService.verifyOTP(formattedMobile, otpVerifyRequest.getOtp());
    }
    
    @Override
    public LoginResponse login(MobileLoginRequest loginRequest) {
        logger.info("Login attempt for mobile: {}", loginRequest.getMobile());
        
        // Validate and format mobile
        String formattedMobile = MobileNumberValidator.formatIndianMobile(loginRequest.getMobile());
        
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true)
                .orElseThrow(() -> new AuthenticationException("Invalid mobile number or password"));
        
        return performUserLogin(user, loginRequest.getPassword(), 
                loginRequest.getDeviceId(), loginRequest.getDeviceId());
    }

    @Override
    public LoginResponse loginWithOTP(OTPLoginRequest loginRequest) {
        logger.info("OTP login attempt for mobile: {}", loginRequest.getMobile());
        
        String formattedMobile = MobileNumberValidator.formatIndianMobile(loginRequest.getMobile());
        
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true)
                .orElseThrow(() -> new AuthenticationException("User not found"));
        
        // Verify OTP
        validateOTP(user, loginRequest.getOtp());
        
        // Clear OTP after successful verification
        user.clearOTP();
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
        
        return authResponseBuilder.buildLoginResponse(user, null, loginRequest.getDeviceId());
    }

    @Override
    public SendOTPResponse sendOTP(OTPGenerateRequest request) {
        logger.info("Sending OTP to mobile: {}", request.getMobile());
        
        String formattedMobile = MobileNumberValidator.formatIndianMobile(request.getMobile());
        
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", formattedMobile));
        
        // Check cooldown
        if (user.isOTPCooldownActive(otpCooldownSeconds)) {
            throw new ValidationException("Please wait before requesting another OTP");
        }
        
        // Generate and save OTP
        String otp = OTPGenerator.generateDefaultOTP();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        userRepository.save(user);
        
        // Send SMS
        smsService.sendOTP(formattedMobile, otp, "");
        
        return new SendOTPResponse(true, "OTP sent successfully", otpExpiryMinutes);
    }

    @Override
    public void changePassword(ChangePasswordRequest changePasswordRequest) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(changePasswordRequest.getMobile());
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true)
                .orElseThrow(() -> new ResourceNotFoundException("User", formattedMobile));
        
        // Verify either old password or OTP
        if (changePasswordRequest.getOldPassword() != null) {
            if (!passwordEncoder.matches(changePasswordRequest.getOldPassword(), user.getPassword())) {
                throw new AuthenticationException("Invalid old password");
            }
        } else if (changePasswordRequest.getOtp() != null) {
            if (!userService.verifyOTP(formattedMobile, changePasswordRequest.getOtp())) {
                throw new InvalidOTPException();
            }
        } else {
            throw new ValidationException("Either old password or OTP is required");
        }
        
        userService.resetPassword(formattedMobile, changePasswordRequest.getNewPassword());
    }

    @Override
    public void forgotPassword(String mobile) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(mobile);
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        userService.generateOTP(formattedMobile, "forgotPassword");
    }
    
    @Override
    public void resetPassword(PasswordResetRequest resetRequest) {
        logger.info("Password reset request for mobile: {}", resetRequest.getMobile());
        
        String formattedMobile = MobileNumberValidator.formatIndianMobile(resetRequest.getMobile());
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        if (userService.verifyOTP(formattedMobile, resetRequest.getOtp())) {
            userService.resetPassword(formattedMobile, resetRequest.getNewPassword());
        } else {
            throw new InvalidOTPException();
        }
    }
    
    @Override
    public void resetPasswordWithOTP(String mobile, String otp, String newPassword) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(mobile);
        if (formattedMobile == null) {
            throw new ValidationException("Invalid mobile number format");
        }
        
        if (userService.verifyOTP(formattedMobile, otp)) {
            userService.resetPassword(formattedMobile, newPassword);
        } else {
            throw new InvalidOTPException();
        }
    }

    @Override
    public TokenValidationResponse validateToken(String token) {
        boolean isValid = jwtUtil.validateToken(token);
        String userId = null;
        String role = null;
        
        if (isValid) {
            userId = jwtUtil.extractUserId(token);
            role = jwtUtil.extractRole(token);
        }
        
        return new TokenValidationResponse(isValid, userId, role);
    }

    @Override
    public String getUserIdFromToken(String token) {
        return jwtUtil.extractUserId(token);
    }
    
    @Override
    public String getRoleFromToken(String token) {
        return jwtUtil.extractRole(token);
    }
    
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        // Implementation remains the same as existing
        return null; // Placeholder
    }

    @Override
    public AccountStatusResponse getAccountStatus(String identifier) {
        // Try to find by mobile first
        User user = userRepository.findByMobileAndActiveFlag(identifier, true).orElse(null);
        if (user != null) {
            boolean isActive = user.isAccountActive();
            String message = isActive ? "Account is active" : "Account is " + user.getUserStatus().toLowerCase();
            return new AccountStatusResponse(isActive, message);
        }
        
        // Try stakeholder
        Stakeholders stakeholder = stakeholdersRepository.findByPhoneAndActiveFlag(identifier, true)
                .or(() -> stakeholdersRepository.findByEmailAndActiveFlag(identifier, true))
                .orElse(null);
        
        if (stakeholder != null) {
            boolean isActive = stakeholder.isAccountActive();
            String message = isActive ? "Account is active" : "Account is " + stakeholder.getUserStatus().toLowerCase();
            return new AccountStatusResponse(isActive, message);
        }
        
        return new AccountStatusResponse(false, "Account not found");
    }

    
    // ===== NEW STAKEHOLDER AUTHENTICATION METHODS =====
    
    public LoginResponse stakeholderLogin(StakeholderLoginRequest loginRequest) {
        logger.info("Stakeholder login attempt for: {}", loginRequest.getEmailOrPhone());
        
        // Find stakeholder by email or phone
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(loginRequest.getEmailOrPhone());
        
        return performStakeholderLogin(stakeholder, loginRequest.getPassword(),
                loginRequest.getDeviceId(), loginRequest.getDeviceInfo());
    }
    
    public SendOTPResponse sendStakeholderOTP(String emailOrPhone) {
        logger.info("Sending OTP to stakeholder: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        // Check cooldown
        if (stakeholder.isOTPCooldownActive(otpCooldownSeconds)) {
            throw new ValidationException("Please wait before requesting another OTP");
        }
        
        // Generate and save OTP
        String otp = OTPGenerator.generateDefaultOTP();
        stakeholder.setOtp(otp);
        stakeholder.setOtpExpiry(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        stakeholdersRepository.save(stakeholder);
        
        // Send SMS to phone
        if (stakeholder.getPhone() != null) {
            smsService.sendOTP(stakeholder.getPhone(), otp, "");
        }
        
        return new SendOTPResponse(true, "OTP sent successfully", otpExpiryMinutes);
    }
    
    public LoginResponse stakeholderOtpLogin(String emailOrPhone, String otp, String deviceId, String deviceInfo) {
        logger.info("Stakeholder OTP login attempt for: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        // Verify OTP
        validateStakeholderOTP(stakeholder, otp);
        
        // Clear OTP after successful verification
        stakeholder.clearOTP();
        stakeholder.setLastLoginDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        return authResponseBuilder.buildStakeholderLoginResponse(stakeholder, null, deviceId);
    }
    
    public void stakeholderResetPassword(String emailOrPhone, String newPassword, String otp) {
        logger.info("Stakeholder password reset for: {}", emailOrPhone);
        
        Stakeholders stakeholder = findStakeholderByEmailOrPhone(emailOrPhone);
        
        // Verify OTP
        validateStakeholderOTP(stakeholder, otp);
        
        // Update password
        stakeholder.setPassword(passwordEncoder.encode(newPassword));
        stakeholder.clearOTP();
        stakeholder.setUpdateDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        logger.info("Password reset successfully for stakeholder: {}", stakeholder.getRecCode());
    }
    
    // ===== UNIFIED AUTH USER METHOD =====
    
    @Override
    @Transactional(readOnly = true)
    public UnifiedAuthUser getUnifiedAuthUser(String userId) {
        logger.debug("Getting unified auth user for ID: {}", userId);
        
        // Try User first
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getActiveFlag()) {
            return UnifiedAuthUser.fromUser(user);
        }
        
        // Try Stakeholder
        Stakeholders stakeholder = stakeholdersRepository.findById(userId).orElse(null);
        if (stakeholder != null && stakeholder.getActiveFlag()) {
            return UnifiedAuthUser.fromStakeholder(stakeholder);
        }
        
        // Try ExternalPerson
        ExternalPeople externalPerson = externalPeopleRepository.findById(userId).orElse(null);
        if (externalPerson != null && externalPerson.getActiveFlag()) {
            return UnifiedAuthUser.fromExternalPerson(externalPerson);
        }
        
        throw new ResourceNotFoundException("User not found with id: " + userId, "");
    }
    
    // ===== PRIVATE HELPER METHODS =====
    
    private LoginResponse performUserLogin(User user, String password, String deviceId, String deviceInfo) {
        validateUserAccount(user);
        validatePassword(user, password);
        
        // Reset login attempts on successful login
        user.resetLoginAttempts();
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
        
        return authResponseBuilder.buildLoginResponse(user, null, deviceId);
    }
    
    private LoginResponse performStakeholderLogin(Stakeholders stakeholder, String password, 
            String deviceId, String deviceInfo) {
        validateStakeholderAccount(stakeholder);
        validateStakeholderPassword(stakeholder, password);
        
        // Reset login attempts on successful login
        stakeholder.resetLoginAttempts();
        stakeholder.setLastLoginDate(LocalDateTime.now());
        stakeholdersRepository.save(stakeholder);
        
        return authResponseBuilder.buildStakeholderLoginResponse(stakeholder, null, deviceId);
    }
    
    private Stakeholders findStakeholderByEmailOrPhone(String emailOrPhone) {
        // Try phone first (more common for stakeholders)
        Stakeholders stakeholder = stakeholdersRepository.findByPhoneAndActiveFlag(emailOrPhone, true)
                .orElse(null);
        
        if (stakeholder == null) {
            // Try email
            stakeholder = stakeholdersRepository.findByEmailAndActiveFlag(emailOrPhone, true)
                    .orElse(null);
        }
        
        if (stakeholder == null) {
            throw new AuthenticationException("Invalid email/phone or password");
        }
        
        return stakeholder;
    }
    
    private void validateUserAccount(User user) {
        if (!user.getActiveFlag()) {
            throw new AuthenticationException("Account is deactivated");
        }
        
        if (user.getIsAccountLocked() && !user.isAccountLockExpired()) {
            throw new AuthenticationException("Account is locked. Please try again later.");
        }
        
        // Auto-unlock if lock period expired
        if (user.getIsAccountLocked() && user.isAccountLockExpired()) {
            user.setIsAccountLocked(false);
            user.setAccountLockedUntil(null);
            user.resetLoginAttempts();
            userRepository.save(user);
        }
    }
    
    private void validateStakeholderAccount(Stakeholders stakeholder) {
        if (!stakeholder.getActiveFlag()) {
            throw new AuthenticationException("Account is deactivated");
        }
        
        if (stakeholder.getIsAccountLocked() && !stakeholder.isAccountLockExpired()) {
            throw new AuthenticationException("Account is locked. Please try again later.");
        }
        
        // Auto-unlock if lock period expired
        if (stakeholder.getIsAccountLocked() && stakeholder.isAccountLockExpired()) {
            stakeholder.setIsAccountLocked(false);
            stakeholder.setAccountLockedUntil(null);
            stakeholder.resetLoginAttempts();
            stakeholdersRepository.save(stakeholder);
        }
    }
    
    private void validatePassword(User user, String password) {
        if (!passwordEncoder.matches(password, user.getPassword())) {
            handleFailedUserLogin(user);
            throw new AuthenticationException("Invalid mobile number or password");
        }
    }
    
    private void validateStakeholderPassword(Stakeholders stakeholder, String password) {
        if (!passwordEncoder.matches(password, stakeholder.getPassword())) {
            handleFailedStakeholderLogin(stakeholder);
            throw new AuthenticationException("Invalid email/phone or password");
        }
    }
    
    @Override
    public void handleFailedLogin(String mobile) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(mobile);
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true).orElse(null);
        if (user != null) {
            handleFailedUserLogin(user);
        }
    }
    
    @Override
    public void unlockAccountIfEligible(String mobile) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(mobile);
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true).orElse(null);
        if (user != null && user.getIsAccountLocked() && user.isAccountLockExpired()) {
            user.setIsAccountLocked(false);
            user.setAccountLockedUntil(null);
            user.resetLoginAttempts();
            userRepository.save(user);
        }
    }
    
    @Override
    public boolean isAccountLocked(String mobile) {
        String formattedMobile = MobileNumberValidator.formatIndianMobile(mobile);
        User user = userRepository.findByMobileAndActiveFlag(formattedMobile, true).orElse(null);
        return user != null && user.getIsAccountLocked() && !user.isAccountLockExpired();
    }
    
    private void handleFailedUserLogin(User user) {
        user.incrementLoginAttempts();
        
        if (user.getLoginAttempts() >= maxLoginAttempts) {
            user.setIsAccountLocked(true);
            user.setAccountLockedUntil(LocalDateTime.now().plusMinutes(accountLockDurationMinutes));
            logger.warn("User account locked due to too many failed attempts: {}", user.getRecCode());
        }
        
        userRepository.save(user);
    }
    
    private void handleFailedStakeholderLogin(Stakeholders stakeholder) {
        stakeholder.incrementLoginAttempts();
        
        if (stakeholder.getLoginAttempts() >= maxLoginAttempts) {
            stakeholder.setIsAccountLocked(true);
            stakeholder.setAccountLockedUntil(LocalDateTime.now().plusMinutes(accountLockDurationMinutes));
            logger.warn("Stakeholder account locked due to too many failed attempts: {}", stakeholder.getRecCode());
        }
        
        stakeholdersRepository.save(stakeholder);
    }
    
    private void validateOTP(User user, String providedOtp) {
        if (user.getOtp() == null || user.getOtpExpiry() == null) {
            throw new ValidationException("No OTP found. Please request a new OTP.");
        }
        
        if (user.isOTPExpired()) {
            throw new ValidationException("OTP has expired. Please request a new OTP.");
        }
        
        if (!user.getOtp().equals(providedOtp)) {
            throw new ValidationException("Invalid OTP");
        }
    }
    
    private void validateStakeholderOTP(Stakeholders stakeholder, String providedOtp) {
        if (stakeholder.getOtp() == null || stakeholder.getOtpExpiry() == null) {
            throw new ValidationException("No OTP found. Please request a new OTP.");
        }
        
        if (stakeholder.isOTPExpired()) {
            throw new ValidationException("OTP has expired. Please request a new OTP.");
        }
        
        if (!stakeholder.getOtp().equals(providedOtp)) {
            throw new ValidationException("Invalid OTP");
        }
    }
    
    @Override
    @Transactional
    public void externalPersonResetPassword(String emailOrMobile, String newPassword, String otp) {
        logger.info("External person password reset attempt for: {}", emailOrMobile);
        
        // Find external person
        ExternalPeople externalPerson = externalPeopleRepository
                .findByMobileOrEmailAndActiveFlag(emailOrMobile, true)
                .orElseThrow(() -> new ValidationException("Invalid OTP or external person not found"));
        
        // Validate OTP
        if (externalPerson.getOtp() == null || !externalPerson.getOtp().equals(otp)) {
            throw new ValidationException("Invalid OTP");
        }
        
        if (externalPerson.isOTPExpired()) {
            externalPerson.clearOTP();
            externalPeopleRepository.save(externalPerson);
            throw new ValidationException("OTP has expired");
        }
        
        // Update password
        externalPerson.setPassword(passwordEncoder.encode(newPassword));
        externalPerson.clearOTP();
        externalPerson.resetLoginAttempts();
        externalPeopleRepository.save(externalPerson);
        
        logger.info("External person password reset successful for: {}", emailOrMobile);
    }
    
    @Override
    @Transactional
    public ExternalPeopleDTO registerExternalPerson(ExternalPersonRegistrationRequest request) {
        logger.info("External person registration request for email: {}", request.getEmail());
        
        // Check if email already exists
        if (externalPeopleRepository.existsEmailInAnyUserTable(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists", "Email", request.getEmail());
        }
        
        // Check if mobile already exists
        if (externalPeopleRepository.existsMobileInAnyUserTable(request.getMobile())) {
            throw new DuplicateResourceException("Mobile number already exists", "Mobile", request.getMobile());
        }
        
        // Create new external person
        ExternalPeople externalPerson = new ExternalPeople();
        externalPerson.setRecCode(UUID.randomUUID().toString());
        externalPerson.setEmail(request.getEmail());
        externalPerson.setMobile(request.getMobile());
        externalPerson.setPassword(passwordEncoder.encode(request.getPassword()));
        externalPerson.setFullName(request.getFullName());
        externalPerson.setShortName(request.getShortName());
        externalPerson.setCompanyName(request.getCompanyName());
        externalPerson.setDesignation(request.getDesignation());
        externalPerson.setPersonStatus("Active");
        externalPerson.setIsEmailVerified(false);
        externalPerson.setIsMobileVerified(false);
        externalPerson.setIsAccountLocked(false);
        externalPerson.setLoginAttempts(0);
        externalPerson.setTimezone("Asia/Kolkata");
        externalPerson.setLanguage("en");
        externalPerson.setActiveFlag(true);
        externalPerson.setInsertUser("SYSTEM");
        externalPerson.setInsertDate(LocalDateTime.now());
        externalPerson.setDeviceId(request.getDeviceId());
        
        externalPerson = externalPeopleRepository.save(externalPerson);
        
        logger.info("External person registered successfully: {}", externalPerson.getEmail());
        
        // Convert to DTO
        return convertToDTO(externalPerson);
    }

    private ExternalPeopleDTO convertToDTO(ExternalPeople externalPerson) {
        ExternalPeopleDTO dto = new ExternalPeopleDTO();
        dto.setRecCode(externalPerson.getRecCode());
        dto.setEmail(externalPerson.getEmail());
        dto.setMobile(externalPerson.getMobile());
        dto.setFullName(externalPerson.getFullName());
        dto.setShortName(externalPerson.getShortName());
        dto.setCompanyName(externalPerson.getCompanyName());
        dto.setDesignation(externalPerson.getDesignation());
        dto.setPersonStatus(externalPerson.getPersonStatus());
        dto.setIsEmailVerified(externalPerson.getIsEmailVerified());
        dto.setIsMobileVerified(externalPerson.getIsMobileVerified());
        dto.setLastLoginDate(externalPerson.getLastLoginDate());
        dto.setActiveFlag(externalPerson.getActiveFlag());
        return dto;
    }

	@Override
	public LoginResponse externalPersonLogin(ExternalPersonLoginRequest loginRequest) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public SendOTPResponse sendExternalPersonOTP(String emailOrMobile) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public LoginResponse externalPersonOtpLogin(String emailOrMobile, String otp, String deviceId, String deviceInfo) {
		// TODO Auto-generated method stub
		return null;
	}
}