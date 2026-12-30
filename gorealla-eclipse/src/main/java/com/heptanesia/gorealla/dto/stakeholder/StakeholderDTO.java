package com.heptanesia.gorealla.dto.stakeholder;

import com.heptanesia.gorealla.dto.common.AuthenticatedUser;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StakeholderDTO extends BaseDTO implements AuthenticatedUser {
    @NotBlank(message = "Stakeholder type is required")
    @Size(max = 50, message = "Stakeholder type must not exceed 50 characters")
    private String stakeholderType;
    
    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;
    
    @Size(max = 100, message = "Contact person name must not exceed 100 characters")
    private String contactPersonName;
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number format")
    private String phone;
    
    private String address;
    
    @Size(max = 200, message = "Specialization must not exceed 200 characters")
    private String specialization;
    
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;
    
    @DecimalMin(value = "0.0", message = "Rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Rating cannot exceed 5.0")
    private BigDecimal rating;
    
    private Boolean isPreferred;
    
    @Size(max = 100, message = "Payment terms must not exceed 100 characters")
    private String paymentTerms;
    
    private String stakeholderRole = "Contractor"; // Default role
    private String userStatus = "Active"; // Active, Suspended, Inactive
    private Boolean isEmailVerified = false;
    private Boolean isMobileVerified = false;
    private LocalDateTime lastLoginDate;
    
    private Map<String, Object> metadata;
    
    // Statistics
    private Integer activeProjectCount;
    private Integer completedProjectCount;
    private BigDecimal totalContractValue;
    
    // Getters and Setters
    @Override
    public String getId() {
        return this.getRecCode();
    }
    
    @Override
    public String getMobile() {
        return this.getPhone();
    }
    
    @Override
    public String getName() {
        return this.getContactPersonName();
    }
    
    @Override
    public String getFullName() {
        return this.getCompanyName();
    }
    
    @Override
    public String getRole() {
        return this.getStakeholderRole();
    }
    
    public String getUserStatus() {
        return userStatus;
    }
    
    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
    }
    
    @Override
    public String getUserType() {
        return "STAKEHOLDER";
    }
    
    @Override
    public String getStatus() {
        return this.getUserStatus();
    }
    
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
    
    public String getStakeholderRole() {
        return stakeholderRole;
    }
    
    public void setStakeholderRole(String stakeholderRole) {
        this.stakeholderRole = stakeholderRole;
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
    
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }

    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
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
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    public Integer getActiveProjectCount() {
        return activeProjectCount;
    }
    
    public void setActiveProjectCount(Integer activeProjectCount) {
        this.activeProjectCount = activeProjectCount;
    }
    
    public Integer getCompletedProjectCount() {
        return completedProjectCount;
    }
    
    public void setCompletedProjectCount(Integer completedProjectCount) {
        this.completedProjectCount = completedProjectCount;
    }
    
    public BigDecimal getTotalContractValue() {
        return totalContractValue;
    }
    
    public void setTotalContractValue(BigDecimal totalContractValue) {
        this.totalContractValue = totalContractValue;
    }
}