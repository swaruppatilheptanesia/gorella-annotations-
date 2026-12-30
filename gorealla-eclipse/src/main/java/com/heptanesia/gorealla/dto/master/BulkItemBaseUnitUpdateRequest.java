package com.heptanesia.gorealla.dto.master;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemBaseUnitUpdateRequest {
    
    @NotEmpty(message = "Item IDs list cannot be empty")
    private List<String> itemIds;
    
    @NotBlank(message = "Base unit ID is required")
    private String baseUnitId;
    
    // Default constructor
    public BulkItemBaseUnitUpdateRequest() {}
    
    // Constructor with parameters
    public BulkItemBaseUnitUpdateRequest(List<String> itemIds, String baseUnitId) {
        this.itemIds = itemIds;
        this.baseUnitId = baseUnitId;
    }
    
    // Getters and Setters
    public List<String> getItemIds() {
        return itemIds;
    }
    
    public void setItemIds(List<String> itemIds) {
        this.itemIds = itemIds;
    }
    
    public String getBaseUnitId() {
        return baseUnitId;
    }
    
    public void setBaseUnitId(String baseUnitId) {
        this.baseUnitId = baseUnitId;
    }
}