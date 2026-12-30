package com.heptanesia.gorealla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "NodeProperties", indexes = {
    @Index(name = "idx_node_properties", columnList = "NodeId,ActiveFlag"),
    @Index(name = "idx_property_definition", columnList = "PropertyDefinitionId,ValidationStatus"),
    @Index(name = "idx_searchable_text", columnList = "TextValue"),
    @Index(name = "idx_searchable_numeric", columnList = "NumericValue"),
    @Index(name = "idx_searchable_date", columnList = "DateValue"),
    @Index(name = "idx_validation_status", columnList = "ValidationStatus,LastValidatedDate")
})
public class NodeProperties extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NodeId", nullable = false)
    private TreeNodes node;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PropertyDefinitionId", nullable = false)
    private PropertyDefinitions propertyDefinition;
    
    @Column(name = "TextValue", columnDefinition = "TEXT")
    private String textValue;
    
    @Column(name = "NumericValue", precision = 15, scale = 4)
    private BigDecimal numericValue;
    
    @Column(name = "DateValue")
    private LocalDate dateValue;
    
    @Column(name = "DateTimeValue")
    private LocalDateTime dateTimeValue;
    
    @Column(name = "BooleanValue")
    private Boolean booleanValue;
    
    @Column(name = "LastValidatedDate")
    private LocalDateTime lastValidatedDate;
    
    @Column(name = "ValidationStatus", length = 20)
    private String validationStatus = "Valid";
    
    @Column(name = "ValidationErrors", columnDefinition = "JSON")
    private String validationErrors;
    
    // Constructors
    public NodeProperties() {
        super();
    }
    
    // Helper method to get the appropriate value based on property type
    public Object getValue() {
        String propertyType = propertyDefinition.getPropertyType();
        switch (propertyType) {
            case "Number":
            case "Currency":
                return numericValue;
            case "Date":
                return dateValue;
            case "DateTime":
                return dateTimeValue;
            case "Boolean":
                return booleanValue;
            default:
                return textValue;
        }
    }
    
    // Helper method to set value based on property type
    public void setValue(Object value) {
        String propertyType = propertyDefinition.getPropertyType();
        switch (propertyType) {
            case "Number":
            case "Currency":
                this.numericValue = value instanceof BigDecimal ? 
                    (BigDecimal) value : new BigDecimal(value.toString());
                break;
            case "Date":
                this.dateValue = (LocalDate) value;
                break;
            case "DateTime":
                this.dateTimeValue = (LocalDateTime) value;
                break;
            case "Boolean":
                this.booleanValue = (Boolean) value;
                break;
            default:
                this.textValue = value.toString();
        }
    }
    
    // Getters and Setters
    public TreeNodes getNode() {
        return node;
    }
    
    public void setNode(TreeNodes node) {
        this.node = node;
    }
    
    public PropertyDefinitions getPropertyDefinition() {
        return propertyDefinition;
    }
    
    public void setPropertyDefinition(PropertyDefinitions propertyDefinition) {
        this.propertyDefinition = propertyDefinition;
    }
    
    public String getTextValue() {
        return textValue;
    }
    
    public void setTextValue(String textValue) {
        this.textValue = textValue;
    }
    
    public BigDecimal getNumericValue() {
        return numericValue;
    }
    
    public void setNumericValue(BigDecimal numericValue) {
        this.numericValue = numericValue;
    }
    
    public LocalDate getDateValue() {
        return dateValue;
    }
    
    public void setDateValue(LocalDate dateValue) {
        this.dateValue = dateValue;
    }
    
    public LocalDateTime getDateTimeValue() {
        return dateTimeValue;
    }
    
    public void setDateTimeValue(LocalDateTime dateTimeValue) {
        this.dateTimeValue = dateTimeValue;
    }
    
    public Boolean getBooleanValue() {
        return booleanValue;
    }
    
    public void setBooleanValue(Boolean booleanValue) {
        this.booleanValue = booleanValue;
    }
    
    public LocalDateTime getLastValidatedDate() {
        return lastValidatedDate;
    }
    
    public void setLastValidatedDate(LocalDateTime lastValidatedDate) {
        this.lastValidatedDate = lastValidatedDate;
    }
    
    public String getValidationStatus() {
        return validationStatus;
    }
    
    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }
    
    public String getValidationErrors() {
        return validationErrors;
    }
    
    public void setValidationErrors(String validationErrors) {
        this.validationErrors = validationErrors;
    }
}