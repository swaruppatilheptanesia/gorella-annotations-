package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Stakeholders", indexes = {
    @Index(name = "idx_stakeholder_type", columnList = "StakeholderType,ActiveFlag"),
    @Index(name = "idx_specialization", columnList = "Specialization"),
    @Index(name = "idx_rating", columnList = "Rating DESC"),
    @Index(name = "idx_preferred", columnList = "IsPreferred,Rating DESC"),
    @Index(name = "idx_stakeholder_email", columnList = "Email,UserStatus,ActiveFlag"),
    @Index(name = "idx_stakeholder_phone", columnList = "Phone,UserStatus,ActiveFlag"),
    @Index(name = "idx_stakeholder_otp", columnList = "OtpExpiry"),
    @Index(name = "idx_stakeholder_login", columnList = "LastLoginDate DESC"),
    @Index(name = "idx_stakeholder_role", columnList = "StakeholderRole,UserStatus")
})
public class Stakeholders extends BaseEntity {
    
    @Column(name = "StakeholderType", length = 50, nullable = false)
    private String stakeholderType;
    
    @Column(name = "CompanyName", length = 200)
    private String companyName;
    
    @Column(name = "ContactPersonName", length = 100)
    private String contactPersonName;
    
    @Column(name = "Email", length = 100, nullable = false, unique = true)
    private String email;
    
    @Column(name = "Phone", length = 20, nullable = false, unique = true)
    private String phone;
    
    @Column(name = "Address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "Specialization", length = 200)
    private String specialization;
    
    @Column(name = "LicenseNumber", length = 50)
    private String licenseNumber;
    
    @Column(name = "Rating", precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;
    
    @Column(name = "IsPreferred")
    private Boolean isPreferred = false;
    
    @Column(name = "PaymentTerms", length = 100)
    private String paymentTerms;
    
    @Column(name = "Metadata", columnDefinition = "JSON")
    private String metadata;
    
    // === NEW AUTHENTICATION FIELDS ===
    
    @Column(name = "Password", length = 255)
    private String password;
    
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
    private String userStatus = "Active"; // Active, Suspended, Inactive
    
    @Column(name = "StakeholderRole", length = 50)
    private String stakeholderRole = "Contractor"; // Contractor, Supplier, Consultant, Architect
    
    // Constructors
    public Stakeholders() {
        super();
    }
    
    // helper methods
    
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
        return "Active".equals(userStatus) && getActiveFlag() && !isAccountCurrentlyLocked();
    }
    
    public boolean isAccountCurrentlyLocked() {
        return isAccountLocked && (accountLockedUntil == null || LocalDateTime.now().isBefore(accountLockedUntil));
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
        return !isAccountLocked || (accountLockedUntil != null && LocalDateTime.now().isAfter(accountLockedUntil));
    }
    
    // === GETTERS AND SETTERS ===
    
    public String getStakeholderType() {
        return stakeholderType;
    }
    
    public void setStakeholderType(String stakeholderType) {
        this.stakeholderType = stakeholderType;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getContactPersonName() {
        return contactPersonName;
    }
    
    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }
    
    // HITS: 2025.08.19
    public String getCompanyAndContactPersonName() {
        return companyName.concat(" [").concat(contactPersonName).concat("]");
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public String getLicenseNumber() {
        return licenseNumber;
    }
    
    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }
    
    public BigDecimal getRating() {
        return rating;
    }
    
    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }
    
    public Boolean getIsPreferred() {
        return isPreferred;
    }
    
    public void setIsPreferred(Boolean isPreferred) {
        this.isPreferred = isPreferred;
    }
    
    public String getPaymentTerms() {
        return paymentTerms;
    }
    
    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    // Authentication field getters/setters
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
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
    
    public String getStakeholderRole() {
        return stakeholderRole;
    }
    
    public void setStakeholderRole(String stakeholderRole) {
        this.stakeholderRole = stakeholderRole;
    }
}