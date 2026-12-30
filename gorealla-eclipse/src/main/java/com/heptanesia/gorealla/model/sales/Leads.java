package com.heptanesia.gorealla.model.sales;

import com.heptanesia.gorealla.model.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "Leads",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_lead_email", columnNames = {"Email"}),
        @UniqueConstraint(name = "uk_lead_mobile", columnNames = {"Mobile"})
    },
    indexes = {
        @Index(name = "idx_lead_company", columnList = "CompanyName"),
        @Index(name = "idx_lead_name", columnList = "FullName"),
        @Index(name = "idx_email_hash", columnList = "EmailHash"),
        @Index(name = "idx_mobile_hash", columnList = "MobileHash"),
        @Index(name = "idx_first_captured", columnList = "FirstCapturedEventId")
    })
public class Leads extends BaseEntity {
    
    @Column(name = "FullName", length = 150)
    private String fullName;
    
    @Column(name = "Email", length = 100, unique = true)
    private String email;
    
    @Column(name = "Mobile", length = 20, unique = true)
    private String mobile;
    
    @Column(name = "AlternateMobile", length = 20)
    private String alternateMobile;
    
    @Column(name = "CompanyName", length = 200)
    private String companyName;
    
    @Column(name = "Designation", length = 100)
    private String designation;
    
    @Column(name = "Department", length = 100)
    private String department;
    
    @Column(name = "Industry", length = 100)
    private String industry;
    
    @Column(name = "LinkedInProfile", length = 500)
    private String linkedInProfile;
    
    @Column(name = "Website", length = 500)
    private String website;
    
    @Column(name = "Address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "City", length = 100)
    private String city;
    
    @Column(name = "State", length = 100)
    private String state;
    
    @Column(name = "Country", length = 100)
    private String country = "India";
    
    @Column(name = "OriginalSource", length = 50)
    private String originalSource = "Manual";
    
    @Column(name = "FirstCapturedEventId", length = 36)
    private String firstCapturedEventId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FirstCapturedEventId", insertable = false, updatable = false)
    private Events firstCapturedEvent;
    
    @Column(name = "LeadTags", columnDefinition = "JSON")
    private String leadTags;
    
    @Column(name = "LeadNotes", columnDefinition = "TEXT")
    private String leadNotes;
    
    @Column(name = "EmailHash", length = 64)
    private String emailHash;
    
    @Column(name = "MobileHash", length = 64)
    private String mobileHash;
    
    public Leads() {
        super();
    }
    
    // Getters and Setters (abbreviated)
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    
    public String getAlternateMobile() { return alternateMobile; }
    public void setAlternateMobile(String alternateMobile) { this.alternateMobile = alternateMobile; }
    
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    
    public String getLinkedInProfile() { return linkedInProfile; }
    public void setLinkedInProfile(String linkedInProfile) { this.linkedInProfile = linkedInProfile; }
    
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public String getOriginalSource() { return originalSource; }
    public void setOriginalSource(String originalSource) { this.originalSource = originalSource; }
    
    public String getFirstCapturedEventId() { return firstCapturedEventId; }
    public void setFirstCapturedEventId(String firstCapturedEventId) { this.firstCapturedEventId = firstCapturedEventId; }
    
    public Events getFirstCapturedEvent() { return firstCapturedEvent; }
    public void setFirstCapturedEvent(Events firstCapturedEvent) { this.firstCapturedEvent = firstCapturedEvent; }
    
    public String getLeadTags() { return leadTags; }
    public void setLeadTags(String leadTags) { this.leadTags = leadTags; }
    
    public String getLeadNotes() { return leadNotes; }
    public void setLeadNotes(String leadNotes) { this.leadNotes = leadNotes; }
    
    public String getEmailHash() { return emailHash; }
    public void setEmailHash(String emailHash) { this.emailHash = emailHash; }
    
    public String getMobileHash() { return mobileHash; }
    public void setMobileHash(String mobileHash) { this.mobileHash = mobileHash; }
}

