package com.heptanesia.gorealla.dto.procurement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public class CreateRFQRequest {
    
    @NotBlank(message = "Source indent ID is required")
    private String sourceIndentId;
    
    @NotEmpty(message = "At least one indent item must be selected")
    private List<String> indentItemIds;
    
    @NotEmpty(message = "At least one vendor must be selected")
    private List<VendorInvitation> vendors;
    
    // RFQ Basic Details
    @Size(max = 200, message = "RFQ title must not exceed 200 characters")
    private String rfqTitle;
    
    private String rfqDescription;
    
    @Size(max = 30, message = "RFQ type must not exceed 30 characters")
    private String rfqType; // Material, Service, Both
    
    @Size(max = 50, message = "RFQ category must not exceed 50 characters")
    private String rfqCategory;
    
    private LocalDate rfqDate;
    
    @NotNull(message = "Quotation due date is required")
    private LocalDate quotationDueDate;
    
    private Integer quotationValidityDays;
    
    // Delivery Requirements
    private LocalDate requiredDeliveryDate;
    private String deliveryTerms;
    
    // Commercial Terms
    private String paymentTerms;
    private String warrantyRequirements;
    
    // Special Instructions
    private String biddingInstructions;
    private String specialTermsAndConditions;
    
    @NotNull(message = "Requires approval flag is required")
    private Boolean requiresApproval;

    // Nested class for vendor invitation details
    public static class VendorInvitation {
        @NotBlank(message = "Vendor ID is required")
        private String vendorId;
        
        private LocalDate expectedResponseDate;
        
        private String vendorSpecificNotes;
        
        private String invitationMethod; // Add this field

        // Getters and Setters
        public String getVendorId() {
            return vendorId;
        }

        public void setVendorId(String vendorId) {
            this.vendorId = vendorId;
        }

        public LocalDate getExpectedResponseDate() {
            return expectedResponseDate;
        }

        public void setExpectedResponseDate(LocalDate expectedResponseDate) {
            this.expectedResponseDate = expectedResponseDate;
        }

        public String getVendorSpecificNotes() {
            return vendorSpecificNotes;
        }

        public void setVendorSpecificNotes(String vendorSpecificNotes) {
            this.vendorSpecificNotes = vendorSpecificNotes;
        }
        
        public String getInvitationMethod() {
            return invitationMethod;
        }

        public void setInvitationMethod(String invitationMethod) {
            this.invitationMethod = invitationMethod;
        }
    }

    // Getters and Setters
    public String getSourceIndentId() {
        return sourceIndentId;
    }

    public void setSourceIndentId(String sourceIndentId) {
        this.sourceIndentId = sourceIndentId;
    }

    public List<String> getIndentItemIds() {
        return indentItemIds;
    }

    public void setIndentItemIds(List<String> indentItemIds) {
        this.indentItemIds = indentItemIds;
    }

    public List<VendorInvitation> getVendors() {
        return vendors;
    }

    public void setVendors(List<VendorInvitation> vendors) {
        this.vendors = vendors;
    }

    public String getRfqTitle() {
        return rfqTitle;
    }

    public void setRfqTitle(String rfqTitle) {
        this.rfqTitle = rfqTitle;
    }

    public String getRfqDescription() {
        return rfqDescription;
    }

    public void setRfqDescription(String rfqDescription) {
        this.rfqDescription = rfqDescription;
    }

    public String getRfqType() {
        return rfqType;
    }

    public void setRfqType(String rfqType) {
        this.rfqType = rfqType;
    }

    public String getRfqCategory() {
        return rfqCategory;
    }

    public void setRfqCategory(String rfqCategory) {
        this.rfqCategory = rfqCategory;
    }

    public LocalDate getRfqDate() {
        return rfqDate;
    }

    public void setRfqDate(LocalDate rfqDate) {
        this.rfqDate = rfqDate;
    }

    public LocalDate getQuotationDueDate() {
        return quotationDueDate;
    }

    public void setQuotationDueDate(LocalDate quotationDueDate) {
        this.quotationDueDate = quotationDueDate;
    }

    public Integer getQuotationValidityDays() {
        return quotationValidityDays;
    }

    public void setQuotationValidityDays(Integer quotationValidityDays) {
        this.quotationValidityDays = quotationValidityDays;
    }

    public LocalDate getRequiredDeliveryDate() {
        return requiredDeliveryDate;
    }

    public void setRequiredDeliveryDate(LocalDate requiredDeliveryDate) {
        this.requiredDeliveryDate = requiredDeliveryDate;
    }

    public String getDeliveryTerms() {
        return deliveryTerms;
    }

    public void setDeliveryTerms(String deliveryTerms) {
        this.deliveryTerms = deliveryTerms;
    }

    public String getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }

    public String getWarrantyRequirements() {
        return warrantyRequirements;
    }

    public void setWarrantyRequirements(String warrantyRequirements) {
        this.warrantyRequirements = warrantyRequirements;
    }

    public String getBiddingInstructions() {
        return biddingInstructions;
    }

    public void setBiddingInstructions(String biddingInstructions) {
        this.biddingInstructions = biddingInstructions;
    }

    public String getSpecialTermsAndConditions() {
        return specialTermsAndConditions;
    }

    public void setSpecialTermsAndConditions(String specialTermsAndConditions) {
        this.specialTermsAndConditions = specialTermsAndConditions;
    }

    public Boolean getRequiresApproval() {
        return requiresApproval;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
}