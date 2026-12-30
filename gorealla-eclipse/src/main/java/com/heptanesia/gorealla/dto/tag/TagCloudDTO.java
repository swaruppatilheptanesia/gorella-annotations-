package com.heptanesia.gorealla.dto.tag;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TagCloudDTO {
    private String tagValue;
    private String displayName;
    private Integer count;
    private String colorCode;
    private Double weight; // For tag cloud sizing
    
    // Getters and Setters
    public String getTagValue() {
        return tagValue;
    }
    
    public void setTagValue(String tagValue) {
        this.tagValue = tagValue;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
    
    public String getColorCode() {
        return colorCode;
    }
    
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    
    public Double getWeight() {
        return weight;
    }
    
    public void setWeight(Double weight) {
        this.weight = weight;
    }
}