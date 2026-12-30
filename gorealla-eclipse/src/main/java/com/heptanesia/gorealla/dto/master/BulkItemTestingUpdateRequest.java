package com.heptanesia.gorealla.dto.master;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemTestingUpdateRequest {
    
    @NotEmpty(message = "Item IDs list cannot be empty")
    @Size(max = 1000, message = "Cannot update more than 1000 items at once")
    private List<String> itemIds;
    
    private Boolean isTestingRequired;
    private Boolean isSampleRequired;
    private Boolean isQRTrackingRequired;
    private Boolean isSerialNumberRequired;
    
    private String remarks;
    
    public List<String> getItemIds() {
        return itemIds;
    }
    
    public void setItemIds(List<String> itemIds) {
        this.itemIds = itemIds;
    }
    
    public Boolean getIsTestingRequired() {
        return isTestingRequired;
    }
    
    public void setIsTestingRequired(Boolean isTestingRequired) {
        this.isTestingRequired = isTestingRequired;
    }
    
    public Boolean getIsSampleRequired() {
        return isSampleRequired;
    }
    
    public void setIsSampleRequired(Boolean isSampleRequired) {
        this.isSampleRequired = isSampleRequired;
    }
    
    public Boolean getIsQRTrackingRequired() {
        return isQRTrackingRequired;
    }
    
    public void setIsQRTrackingRequired(Boolean isQRTrackingRequired) {
        this.isQRTrackingRequired = isQRTrackingRequired;
    }
    
    public Boolean getIsSerialNumberRequired() {
        return isSerialNumberRequired;
    }
    
    public void setIsSerialNumberRequired(Boolean isSerialNumberRequired) {
        this.isSerialNumberRequired = isSerialNumberRequired;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}