package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Vendors", indexes = {
    @Index(name = "idx_vendor_status", columnList = "VendorStatus,ApprovalStatus,ActiveFlag"),
    @Index(name = "idx_vendor_category", columnList = "VendorCategory,VendorType"),
    @Index(name = "idx_vendor_rating", columnList = "OverallRating,IsPreferredVendor"),
    @Index(name = "idx_vendor_location", columnList = "City,State"),
    @Index(name = "idx_approval_status", columnList = "ApprovalStatus,ApprovedDate"),
    @Index(name = "idx_verification_status", columnList = "IsGSTVerified,IsPANVerified,IsAddressVerified"),
    @Index(name = "idx_vendors_performance", columnList = "OverallRating,OnTimeDeliveries,QualityIssues")
})
public class Vendors extends BaseEntity {
    
    @Column(name = "VendorCode", length = 50, nullable = false, unique = true)
    private String vendorCode;
    
    @Column(name = "CompanyName", length = 200, nullable = false)
    private String companyName;
    
    @Column(name = "VendorType", length = 50, nullable = false)
    private String vendorType; // Supplier, Contractor, Manufacturer, Trader
    
    @Column(name = "VendorCategory", length = 100)
    private String vendorCategory; // Electrical, Plumbing, Civil, Steel, etc.
    
    // Contact Information
    @Column(name = "ContactPersonName", length = 100)
    private String contactPersonName;
    
    @Column(name = "Email", length = 100)
    private String email;
    
    @Column(name = "Phone", length = 20)
    private String phone;
    
    @Column(name = "AlternatePhone", length = 20)
    private String alternatePhone;
    
    @Column(name = "Website", length = 200)
    private String website;
    
    // Address Information
    @Column(name = "RegisteredAddress", columnDefinition = "TEXT")
    private String registeredAddress;
    
    @Column(name = "BillingAddress", columnDefinition = "TEXT")
    private String billingAddress;
    
    @Column(name = "DeliveryAddress", columnDefinition = "TEXT")
    private String deliveryAddress;
    
    @Column(name = "City", length = 100)
    private String city;
    
    @Column(name = "State", length = 100)
    private String state;
    
    @Column(name = "Country", length = 100)
    private String country = "India";
    
    @Column(name = "PinCode", length = 10)
    private String pinCode;
    
    // Business Information
    @Column(name = "GSTNumber", length = 15, unique = true)
    private String gstNumber;
    
    @Column(name = "PANNumber", length = 10, unique = true)
    private String panNumber;
    
    @Column(name = "LicenseNumber", length = 50)
    private String licenseNumber;
    
    @Column(name = "RegistrationNumber", length = 100)
    private String registrationNumber;
    
    @Column(name = "TradeLicenseNumber", length = 50)
    private String tradeLicenseNumber;
    
    // Banking Information
    @Column(name = "BankName", length = 100)
    private String bankName;
    
    @Column(name = "BankAccountNumber", length = 50)
    private String bankAccountNumber;
    
    @Column(name = "IFSCCode", length = 15)
    private String ifscCode;
    
    @Column(name = "BankBranch", length = 100)
    private String bankBranch;
    
    // Business Terms
    @Column(name = "PaymentTerms", length = 100)
    private String paymentTerms; // Net 30, Net 45, Advance, etc.
    
    @Column(name = "CreditLimit", precision = 15, scale = 2)
    private BigDecimal creditLimit = BigDecimal.ZERO;
    
    @Column(name = "DeliveryTerms", length = 200)
    private String deliveryTerms; // FOB, CIF, Door Delivery, etc.
    
    @Column(name = "WarrantyPeriod", length = 50)
    private String warrantyPeriod;
    
    // Performance Tracking
    @Column(name = "OverallRating", precision = 3, scale = 2)
    private BigDecimal overallRating = BigDecimal.ZERO; // 0.00 to 5.00
    
    @Column(name = "QualityRating", precision = 3, scale = 2)
    private BigDecimal qualityRating = BigDecimal.ZERO;
    
    @Column(name = "DeliveryRating", precision = 3, scale = 2)
    private BigDecimal deliveryRating = BigDecimal.ZERO;
    
    @Column(name = "ServiceRating", precision = 3, scale = 2)
    private BigDecimal serviceRating = BigDecimal.ZERO;
    
    @Column(name = "TotalOrders")
    private Integer totalOrders = 0;
    
    @Column(name = "CompletedOrders")
    private Integer completedOrders = 0;
    
    @Column(name = "OnTimeDeliveries")
    private Integer onTimeDeliveries = 0;
    
    @Column(name = "QualityIssues")
    private Integer qualityIssues = 0;
    
    // Status and Approval
    @Column(name = "VendorStatus", length = 20)
    private String vendorStatus = "Provisional"; // Provisional, Approved, Suspended, Blocked
    
    @Column(name = "ApprovalStatus", length = 20)
    private String approvalStatus = "Pending"; // Pending, Approved, Rejected
    
    @Column(name = "ApprovedBy", length = 36)
    private String approvedBy;
    
    @Column(name = "ApprovedDate")
    private LocalDateTime approvedDate;
    
    @Column(name = "RejectionReason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Verification Status
    @Column(name = "IsGSTVerified")
    private Boolean isGSTVerified = false;
    
    @Column(name = "IsPANVerified")
    private Boolean isPANVerified = false;
    
    @Column(name = "IsAddressVerified")
    private Boolean isAddressVerified = false;
    
    @Column(name = "IsBankDetailsVerified")
    private Boolean isBankDetailsVerified = false;
    
    // Preferences
    @Column(name = "IsPreferredVendor")
    private Boolean isPreferredVendor = false;
    
    @Column(name = "Specialization", columnDefinition = "TEXT")
    private String specialization; // Key products/services
    
    @Column(name = "Certifications", columnDefinition = "TEXT")
    private String certifications; // ISO, BIS, etc.
    
    @Column(name = "VendorNotes", columnDefinition = "TEXT")
    private String vendorNotes;
    
    // Metadata
    @Column(name = "OnboardingSource", length = 50)
    private String onboardingSource; // Direct, RFQ Link, Reference, etc.
    
    @Column(name = "ProvisionApprovalExpiryDate")
    private LocalDate provisionApprovalExpiryDate; // For provisional vendors
    
    @Column(name = "LastTransactionDate")
    private LocalDate lastTransactionDate;
    
    // Constructors
    public Vendors() {
        super();
    }
    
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