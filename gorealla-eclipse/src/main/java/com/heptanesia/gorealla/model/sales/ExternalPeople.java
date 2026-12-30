package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ExternalPeople", indexes = {
    @Index(name = "idx_email", columnList = "Email"),
    @Index(name = "idx_mobile", columnList = "Mobile"),
    @Index(name = "idx_person_status", columnList = "PersonStatus,ActiveFlag"),
    @Index(name = "idx_otp_expiry", columnList = "OtpExpiry"),
    @Index(name = "idx_last_login", columnList = "LastLoginDate DESC"),
    @Index(name = "idx_company_name", columnList = "CompanyName")
})
public class ExternalPeople extends BaseEntity {
    
    @Column(name = "Email", length = 100, nullable = false, unique = true)
    private String email;
    
    @Column(name = "Mobile", length = 20, nullable = false, unique = true)
    private String mobile;
    
    @Column(name = "Password", length = 255, nullable = false)
    private String password;
    
    // Personal Details
    @Column(name = "FullName", length = 150, nullable = false)
    private String fullName;
    
    @Column(name = "ShortName", length = 50)
    private String shortName;
    
    @Column(name = "CompanyName", length = 200)
    private String companyName;
    
    @Column(name = "Designation", length = 100)
    private String designation;
    
    @Column(name = "ProfilePicture", length = 500)
    private String profilePicture;
    
    // Contact Details
    @Column(name = "AlternateEmail", length = 100)
    private String alternateEmail;
    
    @Column(name = "AlternateMobile", length = 20)
    private String alternateMobile;
    
    @Column(name = "Address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "City", length = 100)
    private String city;
    
    @Column(name = "State", length = 100)
    private String state;
    
    @Column(name = "Country", length = 100)
    private String country = "India";
    
    // Authentication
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
    
    // Status
    @Column(name = "PersonStatus", length = 20)
    private String personStatus = "Active";
    
    @Column(name = "Timezone", length = 50)
    private String timezone = "Asia/Kolkata";
    
    @Column(name = "Language", length = 10)
    private String language = "en";
    
    // Preferences
    @Column(name = "UserPreferences", columnDefinition = "JSON")
    private String userPreferences;
    
    // Constructors
    public ExternalPeople() {
        super();
    }
    
    // Business Logic Methods (matching User/Stakeholder pattern)
    public void clearOTP() {
        this.otp = null;
        this.otpExpiry = null;
    }
    
    public boolean isOTPExpired() {
        return otpExpiry != null && otpExpiry.isBefore(LocalDateTime.now());
    }
    
    public boolean isOTPCooldownActive(int cooldownSeconds) {
        return otpExpiry != null && 
               otpExpiry.minusMinutes(5).plusSeconds(cooldownSeconds).isAfter(LocalDateTime.now());
    }
    
    public void incrementLoginAttempts() {
        this.loginAttempts = (this.loginAttempts == null ? 0 : this.loginAttempts) + 1;
    }
    
    public void resetLoginAttempts() {
        this.loginAttempts = 0;
    }
    
    public boolean isAccountLockExpired() {
        return accountLockedUntil != null && accountLockedUntil.isBefore(LocalDateTime.now());
    }
    
    public boolean isAccountActive() {
        return "Active".equals(personStatus) && !isAccountLocked;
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
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getShortName() {
        return shortName;
    }
    
    public void setShortName(String shortName) {
        this.shortName = shortName;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getDesignation() {
        return designation;
    }
    
    public void setDesignation(String designation) {
        this.designation = designation;
    }
    
    public String getProfilePicture() {
        return profilePicture;
    }
    
    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
    
    public String getAlternateEmail() {
        return alternateEmail;
    }
    
    public void setAlternateEmail(String alternateEmail) {
        this.alternateEmail = alternateEmail;
    }
    
    public String getAlternateMobile() {
        return alternateMobile;
    }
    
    public void setAlternateMobile(String alternateMobile) {
        this.alternateMobile = alternateMobile;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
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
    
    public String getPersonStatus() {
        return personStatus;
    }
    
    public void setPersonStatus(String personStatus) {
        this.personStatus = personStatus;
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