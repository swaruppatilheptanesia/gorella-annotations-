package com.heptanesia.gorealla.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrendAnalysisDTO {
    private String trendId;
    private String trendType; // PROGRESS, COST, QUALITY, PRODUCTIVITY
    private String metricName;
    private String timeframe; // DAILY, WEEKLY, MONTHLY, QUARTERLY
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Trend Data
    private List<DataPointDTO> dataPoints;
    private BigDecimal startValue;
    private BigDecimal endValue;
    private BigDecimal changeValue;
    private BigDecimal changePercentage;
    private String trendDirection; // INCREASING, DECREASING, STABLE
    
    // Statistical Analysis
    private BigDecimal average;
    private BigDecimal median;
    private BigDecimal standardDeviation;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private LocalDate minValueDate;
    private LocalDate maxValueDate;
    
    // Forecast
    private List<DataPointDTO> forecastPoints;
    private BigDecimal forecastConfidence;
    
    // Insights
    private List<String> keyInsights;
    private List<String> anomalies;
    private Map<String, Object> correlations;
    
    // Getters and Setters
    public String getTrendId() {
        return trendId;
    }
    
    public void setTrendId(String trendId) {
        this.trendId = trendId;
    }
    
    public String getTrendType() {
        return trendType;
    }
    
    public void setTrendType(String trendType) {
        this.trendType = trendType;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    public String getTimeframe() {
        return timeframe;
    }
    
    public void setTimeframe(String timeframe) {
        this.timeframe = timeframe;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public List<DataPointDTO> getDataPoints() {
        return dataPoints;
    }
    
    public void setDataPoints(List<DataPointDTO> dataPoints) {
        this.dataPoints = dataPoints;
    }
    
    public BigDecimal getStartValue() {
        return startValue;
    }
    
    public void setStartValue(BigDecimal startValue) {
        this.startValue = startValue;
    }
    
    public BigDecimal getEndValue() {
        return endValue;
    }
    
    public void setEndValue(BigDecimal endValue) {
        this.endValue = endValue;
    }
    
    public BigDecimal getChangeValue() {
        return changeValue;
    }
    
    public void setChangeValue(BigDecimal changeValue) {
        this.changeValue = changeValue;
    }
    
    public BigDecimal getChangePercentage() {
        return changePercentage;
    }
    
    public void setChangePercentage(BigDecimal changePercentage) {
        this.changePercentage = changePercentage;
    }
    
    public String getTrendDirection() {
        return trendDirection;
    }
    
    public void setTrendDirection(String trendDirection) {
        this.trendDirection = trendDirection;
    }
    
    public BigDecimal getAverage() {
        return average;
    }
    
    public void setAverage(BigDecimal average) {
        this.average = average;
    }
    
    public BigDecimal getMedian() {
        return median;
    }
    
    public void setMedian(BigDecimal median) {
        this.median = median;
    }
    
    public BigDecimal getStandardDeviation() {
        return standardDeviation;
    }
    
    public void setStandardDeviation(BigDecimal standardDeviation) {
        this.standardDeviation = standardDeviation;
    }
    
    public BigDecimal getMinValue() {
        return minValue;
    }
    
    public void setMinValue(BigDecimal minValue) {
        this.minValue = minValue;
    }
    
    public BigDecimal getMaxValue() {
        return maxValue;
    }
    
    public void setMaxValue(BigDecimal maxValue) {
        this.maxValue = maxValue;
    }
    
    public LocalDate getMinValueDate() {
        return minValueDate;
    }
    
    public void setMinValueDate(LocalDate minValueDate) {
        this.minValueDate = minValueDate;
    }
    
    public LocalDate getMaxValueDate() {
        return maxValueDate;
    }
    
    public void setMaxValueDate(LocalDate maxValueDate) {
        this.maxValueDate = maxValueDate;
    }
    
    public List<DataPointDTO> getForecastPoints() {
        return forecastPoints;
    }
    
    public void setForecastPoints(List<DataPointDTO> forecastPoints) {
        this.forecastPoints = forecastPoints;
    }
    
    public BigDecimal getForecastConfidence() {
        return forecastConfidence;
    }
    
    public void setForecastConfidence(BigDecimal forecastConfidence) {
        this.forecastConfidence = forecastConfidence;
    }
    
    public List<String> getKeyInsights() {
        return keyInsights;
    }
    
    public void setKeyInsights(List<String> keyInsights) {
        this.keyInsights = keyInsights;
    }
    
    public List<String> getAnomalies() {
        return anomalies;
    }
    
    public void setAnomalies(List<String> anomalies) {
        this.anomalies = anomalies;
    }
    
    public Map<String, Object> getCorrelations() {
        return correlations;
    }
    
    public void setCorrelations(Map<String, Object> correlations) {
        this.correlations = correlations;
    }
}