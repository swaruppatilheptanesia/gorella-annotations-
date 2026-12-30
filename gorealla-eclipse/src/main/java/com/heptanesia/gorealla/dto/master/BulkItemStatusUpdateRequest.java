// Bulk Update Status Request
package com.heptanesia.gorealla.dto.master;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemStatusUpdateRequest {
    
    @NotEmpty(message = "Item IDs list cannot be empty")
    @Size(max = 1000, message = "Cannot update more than 1000 items at once")
    private List<String> itemIds;
    
    @NotBlank(message = "New status is required")
    private String newStatus;
    
    private String remarks;
    
    public List<String> getItemIds() {
        return itemIds;
    }
    
    public void setItemIds(List<String> itemIds) {
        this.itemIds = itemIds;
    }
    
    public String getNewStatus() {
        return newStatus;
    }
    
    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}