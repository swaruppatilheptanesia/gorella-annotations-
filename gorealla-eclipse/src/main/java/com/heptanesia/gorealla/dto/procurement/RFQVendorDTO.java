package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.heptanesia.gorealla.dto.common.BaseDTO;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RFQVendorDTO extends BaseDTO {
    
    @NotBlank(message = "RFQ ID is required")
    private String rfqId;
    
    private String rfqNumber;
    
    // Vendor Information
    @NotBlank(message = "Vendor ID is required")
    private String vendorId;
    
    private String vendorName;
    private String vendorCode;
    private String vendorEmail;
    private String vendorPhone;
    private String vendorContactPerson;
    
    // Invitation Details
    private LocalDateTime invitationDate;
    private String invitedById;
    private String invitedByName;
    
    @Size(max = 20, message = "Invitation method must not exceed 20 characters")
    private String invitationMethod; // Email, Phone, Portal, Direct
    
    // Vendor Response
    @Size(max = 20, message = "Vendor status must not exceed 20 characters")
    private String vendorStatus; // Invited, Sent, Viewed, Quoted, Declined, NoResponse
    
    private LocalDateTime responseDate;
    private String declineReason;
    
    // Quotation Status
    private Boolean quotationSubmitted;
    private LocalDateTime quotationSubmittedDate;
    private LocalDate quotationValidUntil;
    
    // Evaluation
    @Size(max = 20, message = "Evaluation status must not exceed 20 characters")
    private String evaluationStatus; // Pending, InProgress, Completed, Rejected
    
    @DecimalMin(value = "0.0", message = "Evaluation score cannot be negative")
    @DecimalMax(value = "100.0", message = "Evaluation score cannot exceed 100")
    private BigDecimal evaluationScore;
    
    private String evaluationNotes;
    private String evaluatedById;
    private String evaluatedByName;
    private LocalDateTime evaluatedDate;
    
    // Selection Status
    private Boolean isSelected;
    private String selectionReason;
    private Boolean isRejected;
    private String rejectionReason;
    
    // Communication
    private LocalDateTime lastCommunicationDate;
    private String communicationNotes;
    private Boolean followUpRequired;
    private LocalDate nextFollowUpDate;
    
    // Vendor Access (for vendor portal)
    private String accessToken;
    private LocalDateTime accessTokenExpiry;
    private Boolean vendorPortalAccessed;
    private LocalDateTime lastAccessDate;
    
    // Metadata
    private String vendorNotes;
    
    // Computed fields
    private Integer daysToQuotationDue;
    private Boolean isOverdue;
    private Boolean canEvaluate;
    private Boolean canSelect;
    
    // Constructors
    public RFQVendorDTO() {
        super();
    }
    
    // Getters and Setters
    public String getRfqId() {
        return rfqId;
    }
    
    public void setRfqId(String rfqId) {
        this.rfqId = rfqId;
    }
    
    public String getRfqNumber() {
        return rfqNumber;
    }
    
    public void setRfqNumber(String rfqNumber) {
        this.rfqNumber = rfqNumber;
    }
    
    public String getVendorId() {
        return vendorId;
    }
    
    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }
    
    public String getVendorName() {
        return vendorName;
    }
    
    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }
    
    public String getVendorCode() {
        return vendorCode;
    }
    
    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }
    
    public String getVendorEmail() {
        return vendorEmail;
    }
    
    public void setVendorEmail(String vendorEmail) {
        this.vendorEmail = vendorEmail;
    }
    
    public String getVendorPhone() {
        return vendorPhone;
    }
    
    public void setVendorPhone(String vendorPhone) {
        this.vendorPhone = vendorPhone;
    }
    
    public String getVendorContactPerson() {
        return vendorContactPerson;
    }
    
    public void setVendorContactPerson(String vendorContactPerson) {
        this.vendorContactPerson = vendorContactPerson;
    }
    
    public LocalDateTime getInvitationDate() {
        return invitationDate;
    }
    
    public void setInvitationDate(LocalDateTime invitationDate) {
        this.invitationDate = invitationDate;
    }
    
    public String getInvitedById() {
        return invitedById;
    }
    
    public void setInvitedById(String invitedById) {
        this.invitedById = invitedById;
    }
    
    public String getInvitedByName() {
        return invitedByName;
    }
    
    public void setInvitedByName(String invitedByName) {
        this.invitedByName = invitedByName;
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
    
    public String getEvaluatedById() {
        return evaluatedById;
    }
    
    public void setEvaluatedById(String evaluatedById) {
        this.evaluatedById = evaluatedById;
    }
    
    public String getEvaluatedByName() {
        return evaluatedByName;
    }
    
    public void setEvaluatedByName(String evaluatedByName) {
        this.evaluatedByName = evaluatedByName;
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
    
    public Integer getDaysToQuotationDue() {
        return daysToQuotationDue;
    }
    
    public void setDaysToQuotationDue(Integer daysToQuotationDue) {
        this.daysToQuotationDue = daysToQuotationDue;
    }
    
    public Boolean getIsOverdue() {
        return isOverdue;
    }
    
    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }
    
    public Boolean getCanEvaluate() {
        return canEvaluate;
    }
    
    public void setCanEvaluate(Boolean canEvaluate) {
        this.canEvaluate = canEvaluate;
    }
    
    public Boolean getCanSelect() {
        return canSelect;
    }
    
    public void setCanSelect(Boolean canSelect) {
        this.canSelect = canSelect;
    }
}