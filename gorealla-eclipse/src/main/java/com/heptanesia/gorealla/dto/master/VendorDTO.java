package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class VendorDTO extends BaseDTO {
    
    @NotBlank(message = "Vendor code is required")
    @Size(max = 50, message = "Vendor code must not exceed 50 characters")
    private String vendorCode;
    
    @NotBlank(message = "Company name is required")
    @Size(max = 200, message = "Company name must not exceed 200 characters")
    private String companyName;
    
    @NotBlank(message = "Vendor type is required")
    @Size(max = 50, message = "Vendor type must not exceed 50 characters")
    private String vendorType; // Supplier, Contractor, Manufacturer, Trader
    
    @Size(max = 100, message = "Vendor category must not exceed 100 characters")
    private String vendorCategory; // Electrical, Plumbing, Civil, Steel, etc.
    
    // Contact Information
    @Size(max = 100, message = "Contact person name must not exceed 100 characters")
    private String contactPersonName;
    
    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;
    
    @Size(max = 20, message = "Alternate phone must not exceed 20 characters")
    private String alternatePhone;
    
    @Size(max = 200, message = "Website must not exceed 200 characters")
    private String website;
    
    // Address Information
    private String registeredAddress;
    private String billingAddress;
    private String deliveryAddress;
    
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;
    
    @Size(max = 100, message = "State must not exceed 100 characters")
    private String state;
    
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    
    @Size(max = 10, message = "Pin code must not exceed 10 characters")
    private String pinCode;
    
    // Business Information
    @Size(max = 15, message = "GST number must not exceed 15 characters")
    private String gstNumber;
    
    @Size(max = 10, message = "PAN number must not exceed 10 characters")
    private String panNumber;
    
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;
    
    @Size(max = 100, message = "Registration number must not exceed 100 characters")
    private String registrationNumber;
    
    @Size(max = 50, message = "Trade license number must not exceed 50 characters")
    private String tradeLicenseNumber;
    
    // Banking Information
    @Size(max = 100, message = "Bank name must not exceed 100 characters")
    private String bankName;
    
    @Size(max = 50, message = "Bank account number must not exceed 50 characters")
    private String bankAccountNumber;
    
    @Size(max = 15, message = "IFSC code must not exceed 15 characters")
    private String ifscCode;
    
    @Size(max = 100, message = "Bank branch must not exceed 100 characters")
    private String bankBranch;
    
    // Business Terms
    @Size(max = 100, message = "Payment terms must not exceed 100 characters")
    private String paymentTerms; // Net 30, Net 45, Advance, etc.
    
    @DecimalMin(value = "0.0", message = "Credit limit cannot be negative")
    private BigDecimal creditLimit;
    
    @Size(max = 200, message = "Delivery terms must not exceed 200 characters")
    private String deliveryTerms; // FOB, CIF, Door Delivery, etc.
    
    @Size(max = 50, message = "Warranty period must not exceed 50 characters")
    private String warrantyPeriod;
    
    // Performance Tracking
    @DecimalMin(value = "0.0", message = "Overall rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Overall rating cannot exceed 5.0")
    private BigDecimal overallRating; // 0.00 to 5.00
    
    @DecimalMin(value = "0.0", message = "Quality rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Quality rating cannot exceed 5.0")
    private BigDecimal qualityRating;
    
    @DecimalMin(value = "0.0", message = "Delivery rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Delivery rating cannot exceed 5.0")
    private BigDecimal deliveryRating;
    
    @DecimalMin(value = "0.0", message = "Service rating cannot be negative")
    @DecimalMax(value = "5.0", message = "Service rating cannot exceed 5.0")
    private BigDecimal serviceRating;
    
    @Min(value = 0, message = "Total orders cannot be negative")
    private Integer totalOrders;
    
    @Min(value = 0, message = "Completed orders cannot be negative")
    private Integer completedOrders;
    
    @Min(value = 0, message = "On time deliveries cannot be negative")
    private Integer onTimeDeliveries;
    
    @Min(value = 0, message = "Quality issues cannot be negative")
    private Integer qualityIssues;
    
    // Status and Approval
    @Size(max = 20, message = "Vendor status must not exceed 20 characters")
    private String vendorStatus; // Provisional, Approved, Suspended, Blocked
    
    @Size(max = 20, message = "Approval status must not exceed 20 characters")
    private String approvalStatus; // Pending, Approved, Rejected
    
    private String approvedBy;
    private LocalDateTime approvedDate;
    private String rejectionReason;
    
    // Verification Status
    private Boolean isGSTVerified;
    private Boolean isPANVerified;
    private Boolean isAddressVerified;
    private Boolean isBankDetailsVerified;
    
    // Preferences
    private Boolean isPreferredVendor;
    private String specialization; // Key products/services
    private String certifications; // ISO, BIS, etc.
    private String vendorNotes;
    
    // Metadata
    @Size(max = 50, message = "Onboarding source must not exceed 50 characters")
    private String onboardingSource; // Direct, RFQ Link, Reference, etc.
    
    private LocalDate provisionApprovalExpiryDate; // For provisional vendors
    private LocalDate lastTransactionDate;
    
    // Getters and Setters
    public String getVendorCode() {
        return vendorCode;
    }
    
    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getVendorType() {
        return vendorType;
    }
    
    public void setVendorType(String vendorType) {
        this.vendorType = vendorType;
    }
    
    public String getVendorCategory() {
        return vendorCategory;
    }
    
    public void setVendorCategory(String vendorCategory) {
        this.vendorCategory = vendorCategory;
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
    
    public String getAlternatePhone() {
        return alternatePhone;
    }
    
    public void setAlternatePhone(String alternatePhone) {
        this.alternatePhone = alternatePhone;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
    }
    
    public String getRegisteredAddress() {
        return registeredAddress;
    }
    
    public void setRegisteredAddress(String registeredAddress) {
        this.registeredAddress = registeredAddress;
    }
    
    public String getBillingAddress() {
        return billingAddress;
    }
    
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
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
    
    public String getPinCode() {
        return pinCode;
    }
    
    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }
    
    public String getGstNumber() {
        return gstNumber;
    }
    
    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }
    
    public String getPanNumber() {
        return panNumber;
    }
    
    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }
    
    public String getLicenseNumber() {
        return licenseNumber;
    }
    
    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }
    
    public String getRegistrationNumber() {
        return registrationNumber;
    }
    
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }
    
    public String getTradeLicenseNumber() {
        return tradeLicenseNumber;
    }
    
    public void setTradeLicenseNumber(String tradeLicenseNumber) {
        this.tradeLicenseNumber = tradeLicenseNumber;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getBankAccountNumber() {
        return bankAccountNumber;
    }
    
    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }
    
    public String getIfscCode() {
        return ifscCode;
    }
    
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }
    
    public String getBankBranch() {
        return bankBranch;
    }
    
    public void setBankBranch(String bankBranch) {
        this.bankBranch = bankBranch;
    }
    
    public String getPaymentTerms() {
        return paymentTerms;
    }
    
    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }
    
    public BigDecimal getCreditLimit() {
        return creditLimit;
    }
    
    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }
    
    public String getDeliveryTerms() {
        return deliveryTerms;
    }
    
    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }
    
    public String getWarrantyPeriod() {
        return warrantyPeriod;
    }
    
    public void setWarrantyPeriod(String warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }
    
    public BigDecimal getOverallRating() {
        return overallRating;
    }
    
    public void setOverallRating(BigDecimal overallRating) {
        this.overallRating = overallRating;
    }
    
    public BigDecimal getQualityRating() {
        return qualityRating;
    }
    
    public void setQualityRating(BigDecimal qualityRating) {
        this.qualityRating = qualityRating;
    }
    
    public BigDecimal getDeliveryRating() {
        return deliveryRating;
    }
    
    public void setDeliveryRating(BigDecimal deliveryRating) {
        this.deliveryRating = deliveryRating;
    }
    
    public BigDecimal getServiceRating() {
        return serviceRating;
    }
    
    public void setServiceRating(BigDecimal serviceRating) {
        this.serviceRating = serviceRating;
    }
    
    public Integer getTotalOrders() {
        return totalOrders;
    }
    
    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }
    
    public Integer getCompletedOrders() {
        return completedOrders;
    }
    
    public void setCompletedOrders(Integer completedOrders) {
        this.completedOrders = completedOrders;
    }
    
    public Integer getOnTimeDeliveries() {
        return onTimeDeliveries;
    }
    
    public void setOnTimeDeliveries(Integer onTimeDeliveries) {
        this.onTimeDeliveries = onTimeDeliveries;
    }
    
    public Integer getQualityIssues() {
        return qualityIssues;
    }
    
    public void setQualityIssues(Integer qualityIssues) {
        this.qualityIssues = qualityIssues;
    }
    
    public String getVendorStatus() {
        return vendorStatus;
    }
    
    public void setVendorStatus(String vendorStatus) {
        this.vendorStatus = vendorStatus;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public String getApprovedBy() {
        return approvedBy;
    }
    
    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
    
    public LocalDateTime getApprovedDate() {
        return approvedDate;
    }
    
    public void setApprovedDate(LocalDateTime approvedDate) {
        this.approvedDate = approvedDate;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public Boolean getIsGSTVerified() {
        return isGSTVerified;
    }
    
    public void setIsGSTVerified(Boolean isGSTVerified) {
        this.isGSTVerified = isGSTVerified;
    }
    
    public Boolean getIsPANVerified() {
        return isPANVerified;
    }
    
    public void setIsPANVerified(Boolean isPANVerified) {
        this.isPANVerified = isPANVerified;
    }
    
    public Boolean getIsAddressVerified() {
        return isAddressVerified;
    }
    
    public void setIsAddressVerified(Boolean isAddressVerified) {
        this.isAddressVerified = isAddressVerified;
    }
    
    public Boolean getIsBankDetailsVerified() {
        return isBankDetailsVerified;
    }
    
    public void setIsBankDetailsVerified(Boolean isBankDetailsVerified) {
        this.isBankDetailsVerified = isBankDetailsVerified;
    }
    
    public Boolean getIsPreferredVendor() {
        return isPreferredVendor;
    }
    
    public void setIsPreferredVendor(Boolean isPreferredVendor) {
        this.isPreferredVendor = isPreferredVendor;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public String getCertifications() {
        return certifications;
    }
    
    public void setCertifications(String certifications) {
        this.certifications = certifications;
    }
    
    public String getVendorNotes() {
        return vendorNotes;
    }
    
    public void setVendorNotes(String vendorNotes) {
        this.vendorNotes = vendorNotes;
    }
    
    public String getOnboardingSource() {
        return onboardingSource;
    }
    
    public void setOnboardingSource(String onboardingSource) {
        this.onboardingSource = onboardingSource;
    }
    
    public LocalDate getProvisionApprovalExpiryDate() {
        return provisionApprovalExpiryDate;
    }
    
    public void setProvisionApprovalExpiryDate(LocalDate provisionApprovalExpiryDate) {
        this.provisionApprovalExpiryDate = provisionApprovalExpiryDate;
    }
    
    public LocalDate getLastTransactionDate() {
        return lastTransactionDate;
    }
    
    public void setLastTransactionDate(LocalDate lastTransactionDate) {
        this.lastTransactionDate = lastTransactionDate;
    }
}