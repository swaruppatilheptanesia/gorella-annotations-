package com.heptanesia.gorealla.model.procurement;

import com.heptanesia.gorealla.model.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "RFQVendors", indexes = {
    @Index(name = "uk_rfq_vendor", columnList = "RFQId,VendorId", unique = true),
    @Index(name = "idx_rfq_vendors", columnList = "RFQId,VendorStatus"),
    @Index(name = "idx_vendor_rfqs", columnList = "VendorId,QuotationSubmitted"),
    @Index(name = "idx_evaluation_status", columnList = "EvaluationStatus,EvaluationScore"),
    @Index(name = "idx_selection_status", columnList = "IsSelected,IsRejected"),
    @Index(name = "idx_communication", columnList = "LastCommunicationDate,FollowUpRequired"),
    @Index(name = "idx_vendor_access", columnList = "AccessToken,AccessTokenExpiry")
})
public class RFQVendors extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RFQId", nullable = false)
    private RFQs rfq;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VendorId", nullable = false)
    private Vendors vendor;
    
    // Invitation Details
    @Column(name = "InvitationDate")
    private LocalDateTime invitationDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "InvitedBy", nullable = false)
    private User invitedBy;
    
    @Column(name = "InvitationMethod", length = 20)
    private String invitationMethod = "Email";
    
    // Vendor Response
    @Column(name = "VendorStatus", length = 20)
    private String vendorStatus = "Invited";
    
    @Column(name = "ResponseDate")
    private LocalDateTime responseDate;
    
    @Column(name = "DeclineReason", columnDefinition = "TEXT")
    private String declineReason;
    
    // Quotation Status
    @Column(name = "QuotationSubmitted")
    private Boolean quotationSubmitted = false;
    
    @Column(name = "QuotationSubmittedDate")
    private LocalDateTime quotationSubmittedDate;
    
    @Column(name = "QuotationValidUntil")
    private LocalDate quotationValidUntil;
    
    // Evaluation
    @Column(name = "EvaluationStatus", length = 20)
    private String evaluationStatus = "Pending";
    
    @Column(name = "EvaluationScore", precision = 5, scale = 2)
    private BigDecimal evaluationScore;
    
    @Column(name = "EvaluationNotes", columnDefinition = "TEXT")
    private String evaluationNotes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EvaluatedBy")
    private User evaluatedBy;
    
    @Column(name = "EvaluatedDate")
    private LocalDateTime evaluatedDate;
    
    // Selection Status
    @Column(name = "IsSelected")
    private Boolean isSelected = false;
    
    @Column(name = "SelectionReason", columnDefinition = "TEXT")
    private String selectionReason;
    
    @Column(name = "IsRejected")
    private Boolean isRejected = false;
    
    @Column(name = "RejectionReason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Communication
    @Column(name = "LastCommunicationDate")
    private LocalDateTime lastCommunicationDate;
    
    @Column(name = "CommunicationNotes", columnDefinition = "TEXT")
    private String communicationNotes;
    
    @Column(name = "FollowUpRequired")
    private Boolean followUpRequired = false;
    
    @Column(name = "NextFollowUpDate")
    private LocalDate nextFollowUpDate;
    
    // Vendor Access
    @Column(name = "AccessToken", length = 100)
    private String accessToken;
    
    @Column(name = "AccessTokenExpiry")
    private LocalDateTime accessTokenExpiry;
    
    @Column(name = "VendorPortalAccessed")
    private Boolean vendorPortalAccessed = false;
    
    @Column(name = "LastAccessDate")
    private LocalDateTime lastAccessDate;
    
    // Metadata
    @Column(name = "VendorNotes", columnDefinition = "TEXT")
    private String vendorNotes;
    
    // Constructors
    public RFQVendors() {
        super();
    }
    
    // Getters and Setters
    public RFQs getRfq() {
        return rfq;
    }
    
    public void setRfq(RFQs rfq) {
        this.rfq = rfq;
    }
    
    public Vendors getVendor() {
        return vendor;
    }
    
    public void setVendor(Vendors vendor) {
        this.vendor = vendor;
    }
    
    public LocalDateTime getInvitationDate() {
        return invitationDate;
    }
    
    public void setInvitationDate(LocalDateTime invitationDate) {
        this.invitationDate = invitationDate;
    }
    
    public User getInvitedBy() {
        return invitedBy;
    }
    
    public void setInvitedBy(User invitedBy) {
        this.invitedBy = invitedBy;
    }
    
    public String getInvitationMethod() {
        return invitationMethod;
    }
    
    public void setInvitationMethod(String invitationMethod) {
        this.invitationMethod = invitationMethod;
    }
    
    public String getVendorStatus() {
        return vendorStatus;
    }
    
    public void setVendorStatus(String vendorStatus) {
        this.vendorStatus = vendorStatus;
    }
    
    public LocalDateTime getResponseDate() {
        return responseDate;
    }
    
    public void setResponseDate(LocalDateTime responseDate) {
        this.responseDate = responseDate;
    }
    
    public String getDeclineReason() {
        return declineReason;
    }
    
    public void setDeclineReason(String declineReason) {
        this.declineReason = declineReason;
    }
    
    public Boolean getQuotationSubmitted() {
        return quotationSubmitted;
    }
    
    public void setQuotationSubmitted(Boolean quotationSubmitted) {
        this.quotationSubmitted = quotationSubmitted;
    }
    
    public LocalDateTime getQuotationSubmittedDate() {
        return quotationSubmittedDate;
    }
    
    public void setQuotationSubmittedDate(LocalDateTime quotationSubmittedDate) {
        this.quotationSubmittedDate = quotationSubmittedDate;
    }
    
    public LocalDate getQuotationValidUntil() {
        return quotationValidUntil;
    }
    
    public void setQuotationValidUntil(LocalDate quotationValidUntil) {
        this.quotationValidUntil = quotationValidUntil;
    }
    
    public String getEvaluationStatus() {
        return evaluationStatus;
    }
    
    public void setEvaluationStatus(String evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
    }
    
    public BigDecimal getEvaluationScore() {
        return evaluationScore;
    }
    
    public void setEvaluationScore(BigDecimal evaluationScore) {
        this.evaluationScore = evaluationScore;
    }
    
    public String getEvaluationNotes() {
        return evaluationNotes;
    }
    
    public void setEvaluationNotes(String evaluationNotes) {
        this.evaluationNotes = evaluationNotes;
    }
    
    public User getEvaluatedBy() {
        return evaluatedBy;
    }
    
    public void setEvaluatedBy(User evaluatedBy) {
        this.evaluatedBy = evaluatedBy;
    }
    
    public LocalDateTime getEvaluatedDate() {
        return evaluatedDate;
    }
    
    public void setEvaluatedDate(LocalDateTime evaluatedDate) {
        this.evaluatedDate = evaluatedDate;
    }
    
    public Boolean getIsSelected() {
        return isSelected;
    }
    
    public void setIsSelected(Boolean isSelected) {
        this.isSelected = isSelected;
    }
    
    public String getSelectionReason() {
        return selectionReason;
    }
    
    public void setSelectionReason(String selectionReason) {
        this.selectionReason = selectionReason;
    }
    
    public Boolean getIsRejected() {
        return isRejected;
    }
    
    public void setIsRejected(Boolean isRejected) {
        this.isRejected = isRejected;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public LocalDateTime getLastCommunicationDate() {
        return lastCommunicationDate;
    }
    
    public void setLastCommunicationDate(LocalDateTime lastCommunicationDate) {
        this.lastCommunicationDate = lastCommunicationDate;
    }
    
    public String getCommunicationNotes() {
        return communicationNotes;
    }
    
    public void setCommunicationNotes(String communicationNotes) {
        this.communicationNotes = communicationNotes;
    }
    
    public Boolean getFollowUpRequired() {
        return followUpRequired;
    }
    
    public void setFollowUpRequired(Boolean followUpRequired) {
        this.followUpRequired = followUpRequired;
    }
    
    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }
    
    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }
    
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    public LocalDateTime getAccessTokenExpiry() {
        return accessTokenExpiry;
    }
    
    public void setAccessTokenExpiry(LocalDateTime accessTokenExpiry) {
        this.accessTokenExpiry = accessTokenExpiry;
    }
    
    public Boolean getVendorPortalAccessed() {
        return vendorPortalAccessed;
    }
    
    public void setVendorPortalAccessed(Boolean vendorPortalAccessed) {
        this.vendorPortalAccessed = vendorPortalAccessed;
    }
    
    public LocalDateTime getLastAccessDate() {
        return lastAccessDate;
    }
    
    public void setLastAccessDate(LocalDateTime lastAccessDate) {
        this.lastAccessDate = lastAccessDate;
    }
    
    public String getVendorNotes() {
        return vendorNotes;
    }
    
    public void setVendorNotes(String vendorNotes) {
        this.vendorNotes = vendorNotes;
    }
}