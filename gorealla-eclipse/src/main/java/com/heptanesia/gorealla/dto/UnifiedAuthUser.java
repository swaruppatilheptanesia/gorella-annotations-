package com.heptanesia.gorealla.dto;

import java.time.LocalDateTime;
import com.heptanesia.gorealla.model.sales.ExternalPeople;

public class UnifiedAuthUser {
    
    private String id;
    private String email;
    private String mobile;
    private String name;
    private String fullName;
    private String role;
    private String userType; // "USER" or "STAKEHOLDER"
    private String status;
    private Boolean isEmailVerified;
    private Boolean isMobileVerified;
    private LocalDateTime lastLoginDate;
    private Boolean activeFlag;
    
    // For stakeholders only
    private String companyName;
    private String stakeholderType;
    private String specialization;
    
    // Constructors
    public UnifiedAuthUser() {}
    
    // Factory methods for creating from User or Stakeholder
    public static UnifiedAuthUser fromUser(com.heptanesia.gorealla.model.User user) {
        UnifiedAuthUser authUser = new UnifiedAuthUser();
        authUser.setId(user.getRecCode());
        authUser.setEmail(user.getEmail());
        authUser.setMobile(user.getMobile());
        authUser.setName(user.getShortName());
        authUser.setFullName(user.getFullName());
        authUser.setRole(user.getUserRole());
        authUser.setUserType("USER");
        authUser.setStatus(user.getUserStatus());
        authUser.setIsEmailVerified(user.getIsEmailVerified());
        authUser.setIsMobileVerified(user.getIsMobileVerified());
        authUser.setLastLoginDate(user.getLastLoginDate());
        authUser.setActiveFlag(user.getActiveFlag());
        return authUser;
    }
    
    public static UnifiedAuthUser fromStakeholder(com.heptanesia.gorealla.model.Stakeholders stakeholder) {
        UnifiedAuthUser authUser = new UnifiedAuthUser();
        authUser.setId(stakeholder.getRecCode());
        authUser.setEmail(stakeholder.getEmail());
        authUser.setMobile(stakeholder.getPhone());
        authUser.setName(stakeholder.getContactPersonName());
        authUser.setFullName(stakeholder.getCompanyName());
        authUser.setRole(stakeholder.getStakeholderRole());
        authUser.setUserType("STAKEHOLDER");
        authUser.setStatus(stakeholder.getUserStatus());
        authUser.setIsEmailVerified(stakeholder.getIsEmailVerified());
        authUser.setIsMobileVerified(stakeholder.getIsMobileVerified());
        authUser.setLastLoginDate(stakeholder.getLastLoginDate());
        authUser.setActiveFlag(stakeholder.getActiveFlag());
        
        // Stakeholder specific fields
        authUser.setCompanyName(stakeholder.getCompanyName());
        authUser.setStakeholderType(stakeholder.getStakeholderType());
        authUser.setSpecialization(stakeholder.getSpecialization());
        
        return authUser;
    }
    
    public static UnifiedAuthUser fromExternalPerson(ExternalPeople externalPerson) {
        UnifiedAuthUser authUser = new UnifiedAuthUser();
        authUser.setId(externalPerson.getRecCode());
        authUser.setEmail(externalPerson.getEmail());
        authUser.setMobile(externalPerson.getMobile());
        authUser.setName(externalPerson.getShortName() != null ? 
            externalPerson.getShortName() : externalPerson.getFullName());
        authUser.setFullName(externalPerson.getFullName());
        authUser.setRole("ExternalPerson");
        authUser.setUserType("ExternalPerson");
        authUser.setStatus(externalPerson.getPersonStatus());
        authUser.setIsEmailVerified(externalPerson.getIsEmailVerified());
        authUser.setIsMobileVerified(externalPerson.getIsMobileVerified());
        authUser.setLastLoginDate(externalPerson.getLastLoginDate());
        authUser.setActiveFlag(externalPerson.getActiveFlag());
        
        // ExternalPerson specific fields
        authUser.setCompanyName(externalPerson.getCompanyName());
        
        return authUser;
    }
    
    // Helper methods
    public boolean isUser() {
        return "USER".equals(userType);
    }
    
    public boolean isStakeholder() {
        return "STAKEHOLDER".equals(userType);
    }
    
    public boolean isExternalPerson() {
        return "ExternalPerson".equals(userType);
    }
    
    public String getDisplayName() {
        if (isStakeholder() && companyName != null) {
            return companyName;
        }
        return name != null ? name : fullName;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getStakeholderType() {
        return stakeholderType;
    }
    
    public void setStakeholderType(String stakeholderType) {
        this.stakeholderType = stakeholderType;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}