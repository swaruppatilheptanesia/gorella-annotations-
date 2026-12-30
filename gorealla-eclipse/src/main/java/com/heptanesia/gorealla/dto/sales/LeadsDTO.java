package com.heptanesia.gorealla.dto.sales;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LeadsDTO {
    
    private String recCode;
    
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;
    
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    @Size(max = 20, message = "Mobile must not exceed 20 characters")
    private String mobile;
    
    @Size(max = 20, message = "Alternate mobile must not exceed 20 characters")
    private String alternateMobile;
    
    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;
    
    @Size(max = 100, message = "Designation must not exceed 100 characters")
    private String designation;
    
    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;
    
    @Size(max = 100, message = "Industry must not exceed 100 characters")
    private String industry;
    
    @Size(max = 500, message = "LinkedIn profile must not exceed 500 characters")
    private String linkedInProfile;
    
    @Size(max = 500, message = "Website must not exceed 500 characters")
    private String website;
    
    private String address;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;
    
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    
    @Size(max = 50, message = "Original source must not exceed 50 characters")
    private String originalSource;
    
    private String firstCapturedEventId;
    private String firstCapturedEventName;
    
    private String leadTags;
    
    private String leadNotes;
    
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String emailHash;
    
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String mobileHash;
    
    // Audit fields
    private String insertUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime insertDate;
    
    private String deviceId;
    private String ipAddress;
    private Boolean activeFlag;
    private String updateUser;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateDate;
    
    // Constructors
    public LeadsDTO() {
    }
    
    // Getters and Setters
    public String getRecCode() {
        return recCode;
    }
    
    public void setRecCode(String recCode) {
        this.recCode = recCode;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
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
    
    public String getAlternateMobile() {
        return alternateMobile;
    }
    
    public void setAlternateMobile(String alternateMobile) {
        this.alternateMobile = alternateMobile;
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
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    
    public String getLinkedInProfile() {
        return linkedInProfile;
    }
    
    public void setLinkedInProfile(String linkedInProfile) {
        this.linkedInProfile = linkedInProfile;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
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
    
    public String getOriginalSource() {
        return originalSource;
    }
    
    public void setOriginalSource(String originalSource) {
        this.originalSource = originalSource;
    }
    
    public String getFirstCapturedEventId() {
        return firstCapturedEventId;
    }
    
    public void setFirstCapturedEventId(String firstCapturedEventId) {
        this.firstCapturedEventId = firstCapturedEventId;
    }
    
    public String getFirstCapturedEventName() {
        return firstCapturedEventName;
    }
    
    public void setFirstCapturedEventName(String firstCapturedEventName) {
        this.firstCapturedEventName = firstCapturedEventName;
    }
    
    public String getLeadTags() {
        return leadTags;
    }
    
    public void setLeadTags(String leadTags) {
        this.leadTags = leadTags;
    }
    
    public String getLeadNotes() {
        return leadNotes;
    }
    
    public void setLeadNotes(String leadNotes) {
        this.leadNotes = leadNotes;
    }
    
    public String getEmailHash() {
        return emailHash;
    }
    
    public void setEmailHash(String emailHash) {
        this.emailHash = emailHash;
    }
    
    public String getMobileHash() {
        return mobileHash;
    }
    
    public void setMobileHash(String mobileHash) {
        this.mobileHash = mobileHash;
    }
    
    public String getInsertUser() {
        return insertUser;
    }
    
    public void setInsertUser(String insertUser) {
        this.insertUser = insertUser;
    }
    
    public LocalDateTime getInsertDate() {
        return insertDate;
    }
    
    public void setInsertDate(LocalDateTime insertDate) {
        this.insertDate = insertDate;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public Boolean getActiveFlag() {
        return activeFlag;
    }
    
    public void setActiveFlag(Boolean activeFlag) {
        this.activeFlag = activeFlag;
    }
    
    public String getUpdateUser() {
        return updateUser;
    }
    
    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }
    
    public LocalDateTime getUpdateDate() {
        return updateDate;
    }
    
    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}
