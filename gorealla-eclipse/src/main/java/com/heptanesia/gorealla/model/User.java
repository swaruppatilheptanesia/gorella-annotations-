package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Users", indexes = {
    @Index(name = "idx_email", columnList = "Email"),
    @Index(name = "idx_mobile", columnList = "Mobile"),
    @Index(name = "idx_user_role", columnList = "UserRole,UserStatus"),
    @Index(name = "idx_user_status", columnList = "UserStatus,ActiveFlag"),
    @Index(name = "idx_otp_expiry", columnList = "OtpExpiry"),
    @Index(name = "idx_last_login", columnList = "LastLoginDate DESC")
})
public class User extends BaseEntity {
    
    @Column(name = "Email", length = 100, nullable = false, unique = true)
    private String email;
    
    @Column(name = "Mobile", length = 20, unique = true)
    private String mobile;
    
    @Column(name = "Password", nullable = false)
    private String password;
    
    @Column(name = "ShortName", length = 50, nullable = false)
    private String shortName;
    
    @Column(name = "FullName", length = 150)
    private String fullName;
    
    @Column(name = "UserRole", length = 50)
    private String userRole = "User";
    
    @Column(name = "ProfilePicture", length = 500)
    private String profilePicture;
    
    @Column(name = "IsEmailVerified")
    private Boolean isEmailVerified = false;
    
    @Column(name = "IsMobileVerified")
    private Boolean isMobileVerified = false;
    
    @Column(name = "Otp", length = 10)
    private String otp;
    
    @Column(name = "OtpExpiry")
    private LocalDateTime otpExpiry;
    
    @Column(name = "LastLoginDate")
    private LocalDateTime lastLoginDate;
    
    @Column(name = "LoginAttempts")
    private Integer loginAttempts = 0;
    
    @Column(name = "IsAccountLocked")
    private Boolean isAccountLocked = false;
    
    @Column(name = "AccountLockedUntil")
    private LocalDateTime accountLockedUntil;
    
    @Column(name = "UserStatus", length = 20)
    private String userStatus = "Active";
    
    @Column(name = "Timezone", length = 50)
    private String timezone = "Asia/Kolkata";
    
    @Column(name = "Language", length = 10)
    private String language = "en";
    
    @Column(name = "UserPreferences", columnDefinition = "JSON")
    private String userPreferences;
    
    // Constructors
    public User() {
        super();
    }
    
    // Helper methods
    public void clearOTP() {
        this.otp = null;
        this.otpExpiry = null;
    }

    public boolean isOTPCooldownActive(int cooldownSeconds) {
        // Use otpExpiry to calculate cooldown - if OTP was set recently
        if (otpExpiry == null) {
            return false;
        }
        
        long otpExpiryMinutes = 1;
		// Calculate when OTP was generated (otpExpiry minus configured expiry minutes)
        LocalDateTime otpGeneratedTime = otpExpiry.minusMinutes(otpExpiryMinutes );
        return LocalDateTime.now().isBefore(otpGeneratedTime.plusSeconds(cooldownSeconds));
    }

    public boolean isOTPExpired() {
        return otpExpiry != null && LocalDateTime.now().isAfter(otpExpiry);
    }
    
    public boolean isAccountActive() {
        return "Active".equals(userStatus) && !isAccountLocked && getActiveFlag();
    }
    
    public boolean isOtpValid() {
        return otp != null && otpExpiry != null && LocalDateTime.now().isBefore(otpExpiry);
    }
    
    public void incrementLoginAttempts() {
        this.loginAttempts = (this.loginAttempts == null ? 0 : this.loginAttempts) + 1;
    }
    
    public void resetLoginAttempts() {
        this.loginAttempts = 0;
        this.isAccountLocked = false;
        this.accountLockedUntil = null;
    }
    
    public void lockAccount(int lockDurationMinutes) {
        this.isAccountLocked = true;
        this.accountLockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
    }
    
    public boolean isAccountLockExpired() {
        return accountLockedUntil != null && LocalDateTime.now().isAfter(accountLockedUntil);
    }
    
    // Getters and Setters
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getMobile() {
        return mobile;
    }
    
    public void setMobile(String mobile) {
        this.mobile = mobile;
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
    
    public String getUserRole() {
        return userRole;
    }
    
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    public String getProfilePicture() {
        return profilePicture;
    }
    
    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
    
    public Boolean getIsEmailVerified() {
        return isEmailVerified;
    }
    
    public void setIsEmailVerified(Boolean isEmailVerified) {
        this.isEmailVerified = isEmailVerified;
    }
    
    public Boolean getIsMobileVerified() {
        return isMobileVerified;
    }
    
    public void setIsMobileVerified(Boolean isMobileVerified) {
        this.isMobileVerified = isMobileVerified;
    }
    
    public String getOtp() {
        return otp;
    }
    
    public void setOtp(String otp) {
        this.otp = otp;
    }
    
    public LocalDateTime getOtpExpiry() {
        return otpExpiry;
    }
    
    public void setOtpExpiry(LocalDateTime otpExpiry) {
        this.otpExpiry = otpExpiry;
    }
    
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }
    
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }
    
    public Integer getLoginAttempts() {
        return loginAttempts;
    }
    
    public void setLoginAttempts(Integer loginAttempts) {
        this.loginAttempts = loginAttempts;
    }
    
    public Boolean getIsAccountLocked() {
        return isAccountLocked;
    }
    
    public void setIsAccountLocked(Boolean isAccountLocked) {
        this.isAccountLocked = isAccountLocked;
    }
    
    public LocalDateTime getAccountLockedUntil() {
        return accountLockedUntil;
    }
    
    public void setAccountLockedUntil(LocalDateTime accountLockedUntil) {
        this.accountLockedUntil = accountLockedUntil;
    }
    
    public String getUserStatus() {
        return userStatus;
    }
    
    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public String getUserPreferences() {
        return userPreferences;
    }
    
    public void setUserPreferences(String userPreferences) {
        this.userPreferences = userPreferences;
    }
}