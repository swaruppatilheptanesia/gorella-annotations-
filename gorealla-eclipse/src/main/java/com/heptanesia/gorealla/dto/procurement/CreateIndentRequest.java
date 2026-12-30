package com.heptanesia.gorealla.dto.procurement;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateIndentRequest {
    
    @NotBlank(message = "Project node ID is required")
    private String projectNodeId;
    
    private String locationId; // Optional delivery location
    
    // Indent Details
    @NotBlank(message = "Indent title is required")
    @Size(max = 200, message = "Indent title must not exceed 200 characters")
    private String indentTitle;
    
    @Size(max = 5000, message = "Indent description must not exceed 5000 characters")
    private String indentDescription;
    
    @Pattern(regexp = "Material|Service|Both", message = "Indent type must be Material, Service, or Both")
    private String indentType = "Material";
    
    @Pattern(regexp = "Urgent|High|Normal|Low", message = "Priority must be Urgent, High, Normal, or Low")
    private String priority = "Normal";
    
    // Requestor Information
    @NotBlank(message = "Requested by user ID is required")
    private String requestedById;
    
    @Size(max = 100, message = "Requestor department must not exceed 100 characters")
    private String requestorDepartment;
    
    @NotNull(message = "Requested date is required")
    private LocalDate requestedDate;
    
    @Future(message = "Required by date must be in the future")
    private LocalDate requiredByDate;
    
    // Purpose and Justification
    @Size(max = 5000, message = "Purpose of indent must not exceed 5000 characters")
    private String purposeOfIndent;
    
    @Size(max = 5000, message = "Work description must not exceed 5000 characters")
    private String workDescription;
    
    @Size(max = 5000, message = "Justification must not exceed 5000 characters")
    private String justification;
    
    // Budget Information
    @DecimalMin(value = "0.0", message = "Estimated budget cannot be negative")
    private BigDecimal estimatedBudget;
    
    @Size(max = 50, message = "Budget code must not exceed 50 characters")
    private String budgetCode;
    
    private Boolean isBudgetApproved = false;
    
    // Approval Workflow
    private Boolean requiresApproval = true;
    
    private String approvalWorkflowId;
    
    // Special Instructions
    @Size(max = 5000, message = "Delivery instructions must not exceed 5000 characters")
    private String deliveryInstructions;
    
    @Size(max = 5000, message = "Quality requirements must not exceed 5000 characters")
    private String qualityRequirements;
    
    @Size(max = 5000, message = "Special terms must not exceed 5000 characters")
    private String specialTerms;
    
    // Timeline
    private LocalDate expectedRFQDate;
    private LocalDate expectedPODate;
    private LocalDate expectedDeliveryDate;
    
    // Status
    private Boolean isUrgent = false;
    
    @Size(max = 5000, message = "Indent notes must not exceed 5000 characters")
    private String indentNotes;
    
    // Indent Items
    @Valid
    @NotEmpty(message = "At least one indent item is required")
    @Size(max = 100, message = "Cannot add more than 100 items in a single indent")
    private List<CreateIndentItemRequest> indentItems;
    
    // Constructors
    public CreateIndentRequest() {
    }
    
    // Getters and Setters
    public String getTreeNodeId() {
        return projectNodeId;
    }
    
    public void setTreeNodeId(String projectNodeId) {
        this.projectNodeId = projectNodeId;
    }
    
    public String getLocationId() {
        return locationId;
    }
    
    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }
    
    public String getIndentTitle() {
        return indentTitle;
    }
    
    public void setIndentTitle(String indentTitle) {
        this.indentTitle = indentTitle;
    }
    
    public String getIndentDescription() {
        return indentDescription;
    }
    
    public void setIndentDescription(String indentDescription) {
        this.indentDescription = indentDescription;
    }
    
    public String getIndentType() {
        return indentType;
    }
    
    public void setIndentType(String indentType) {
        this.indentType = indentType;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getRequestedById() {
        return requestedById;
    }
    
    public void setRequestedById(String requestedById) {
        this.requestedById = requestedById;
    }
    
    public String getRequestorDepartment() {
        return requestorDepartment;
    }
    
    public void setRequestorDepartment(String requestorDepartment) {
        this.requestorDepartment = requestorDepartment;
    }
    
    public LocalDate getRequestedDate() {
        return requestedDate;
    }
    
    public void setRequestedDate(LocalDate requestedDate) {
        this.requestedDate = requestedDate;
    }
    
    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }
    
    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
    }
    
    public String getPurposeOfIndent() {
        return purposeOfIndent;
    }
    
    public void setPurposeOfIndent(String purposeOfIndent) {
        this.purposeOfIndent = purposeOfIndent;
    }
    
    public String getWorkDescription() {
        return workDescription;
    }
    
    public void setWorkDescription(String workDescription) {
        this.workDescription = workDescription;
    }
    
    public String getJustification() {
        return justification;
    }
    
    public void setJustification(String justification) {
        this.justification = justification;
    }
    
    public BigDecimal getEstimatedBudget() {
        return estimatedBudget;
    }
    
    public void setEstimatedBudget(BigDecimal estimatedBudget) {
        this.estimatedBudget = estimatedBudget;
    }
    
    public String getBudgetCode() {
        return budgetCode;
    }
    
    public void setBudgetCode(String budgetCode) {
        this.budgetCode = budgetCode;
    }
    
    public Boolean getIsBudgetApproved() {
        return isBudgetApproved;
    }
    
    public void setIsBudgetApproved(Boolean isBudgetApproved) {
        this.isBudgetApproved = isBudgetApproved;
    }
    
    public Boolean getRequiresApproval() {
        return requiresApproval;
    }
    
    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
    
    public String getApprovalWorkflowId() {
        return approvalWorkflowId;
    }
    
    public void setApprovalWorkflowId(String approvalWorkflowId) {
        this.approvalWorkflowId = approvalWorkflowId;
    }
    
    public String getDeliveryInstructions() {
        return deliveryInstructions;
    }
    
    public void setDeliveryInstructions(String deliveryInstructions) {
        this.deliveryInstructions = deliveryInstructions;
    }
    
    public String getQualityRequirements() {
        return qualityRequirements;
    }
    
    public void setQualityRequirements(String qualityRequirements) {
        this.qualityRequirements = qualityRequirements;
    }
    
    public String getSpecialTerms() {
        return specialTerms;
    }
    
    public void setSpecialTerms(String specialTerms) {
        this.specialTerms = specialTerms;
    }
    
    public LocalDate getExpectedRFQDate() {
        return expectedRFQDate;
    }
    
    public void setExpectedRFQDate(LocalDate expectedRFQDate) {
        this.expectedRFQDate = expectedRFQDate;
    }
    
    public LocalDate getExpectedPODate() {
        return expectedPODate;
    }
    
    public void setExpectedPODate(LocalDate expectedPODate) {
        this.expectedPODate = expectedPODate;
    }
    
    public LocalDate getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }
    
    public void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }
    
    public Boolean getIsUrgent() {
        return isUrgent;
    }
    
    public void setIsUrgent(Boolean isUrgent) {
        this.isUrgent = isUrgent;
    }
    
    public String getIndentNotes() {
        return indentNotes;
    }
    
    public void setIndentNotes(String indentNotes) {
        this.indentNotes = indentNotes;
    }
    
    public List<CreateIndentItemRequest> getIndentItems() {
        return indentItems;
    }
    
    public void setIndentItems(List<CreateIndentItemRequest> indentItems) {
        this.indentItems = indentItems;
    }
}