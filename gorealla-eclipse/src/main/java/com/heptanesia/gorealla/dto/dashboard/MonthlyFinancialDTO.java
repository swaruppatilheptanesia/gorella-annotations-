package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MonthlyFinancialDTO {
    private String month;
    private Integer year;
    private BigDecimal plannedCost;
    private BigDecimal actualCost;
    private BigDecimal variance;
    private BigDecimal cumulativeCost;
    private BigDecimal invoicedAmount;
    private BigDecimal paidAmount;
    
    // Getters and Setters
    public String getMonth() {
        return month;
    }
    
    public void setMonth(String month) {
        this.month = month;
    }
    
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public BigDecimal getPlannedCost() {
        return plannedCost;
    }
    
    public void setPlannedCost(BigDecimal plannedCost) {
        this.plannedCost = plannedCost;
    }
    
    public BigDecimal getActualCost() {
        return actualCost;
    }
    
    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }
    
    public BigDecimal getVariance() {
        return variance;
    }
    
    public void setVariance(BigDecimal variance) {
        this.variance = variance;
    }
    
    public BigDecimal getCumulativeCost() {
        return cumulativeCost;
    }
    
    public void setCumulativeCost(BigDecimal cumulativeCost) {
        this.cumulativeCost = cumulativeCost;
    }
    
    public BigDecimal getInvoicedAmount() {
        return invoicedAmount;
    }
    
    public void setInvoicedAmount(BigDecimal invoicedAmount) {
        this.invoicedAmount = invoicedAmount;
    }
    
    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
    
    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }
}