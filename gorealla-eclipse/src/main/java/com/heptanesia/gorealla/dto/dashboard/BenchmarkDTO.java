package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BenchmarkDTO {
    private String benchmarkId;
    private String benchmarkName;
    private String category; // COST, TIME, QUALITY, PRODUCTIVITY
    private String projectType;
    private BigDecimal industryAverage;
    private BigDecimal industryBest;
    private BigDecimal yourValue;
    private BigDecimal percentile;
    private String unit; // DAYS, DOLLARS, PERCENTAGE, etc.
    private String period; // MONTHLY, QUARTERLY, YEARLY
    private String source;
    private String recommendation;
    
    // Getters and Setters
    public String getBenchmarkId() {
        return benchmarkId;
    }
    
    public void setBenchmarkId(String benchmarkId) {
        this.benchmarkId = benchmarkId;
    }
    
    public String getBenchmarkName() {
        return benchmarkName;
    }
    
    public void setBenchmarkName(String benchmarkName) {
        this.benchmarkName = benchmarkName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getProjectType() {
        return projectType;
    }
    
    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }
    
    public BigDecimal getIndustryAverage() {
        return industryAverage;
    }
    
    public void setIndustryAverage(BigDecimal industryAverage) {
        this.industryAverage = industryAverage;
    }
    
    public BigDecimal getIndustryBest() {
        return industryBest;
    }
    
    public void setIndustryBest(BigDecimal industryBest) {
        this.industryBest = industryBest;
    }
    
    public BigDecimal getYourValue() {
        return yourValue;
    }
    
    public void setYourValue(BigDecimal yourValue) {
        this.yourValue = yourValue;
    }
    
    public BigDecimal getPercentile() {
        return percentile;
    }
    
    public void setPercentile(BigDecimal percentile) {
        this.percentile = percentile;
    }
    
    public String getUnit() {
        return unit;
    }
    
    public void setUnit(String unit) {
        this.unit = unit;
    }
    
    public String getPeriod() {
        return period;
    }
    
    public void setPeriod(String period) {
        this.period = period;
    }
    
    public String getSource() {
        return source;
    }
    
    public void setSource(String source) {
        this.source = source;
    }
    
    public String getRecommendation() {
        return recommendation;
    }
    
    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}