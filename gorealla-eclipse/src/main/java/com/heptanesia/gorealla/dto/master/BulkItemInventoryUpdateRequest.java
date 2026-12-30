package com.heptanesia.gorealla.dto.master;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

//Bulk Update Inventory Properties Request
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemInventoryUpdateRequest {
 
 @NotEmpty(message = "Item IDs list cannot be empty")
 @Size(max = 1000, message = "Cannot update more than 1000 items at once")
 private List<String> itemIds;
 
 @DecimalMin(value = "0.0", message = "Reorder level cannot be negative")
 private BigDecimal reorderLevel;
 
 @DecimalMin(value = "0.0", message = "Max stock level cannot be negative")
 private BigDecimal maxStockLevel;
 
 @DecimalMin(value = "0.0", message = "Safety stock cannot be negative")
 private BigDecimal safetyStock;
 
 @DecimalMin(value = "0.001", message = "Minimum order quantity must be greater than 0")
 private BigDecimal minOrderQuantity;
 
 private String remarks;
 
 public List<String> getItemIds() {
     return itemIds;
 }
 
 public void setItemIds(List<String> itemIds) {
     this.itemIds = itemIds;
 }
 
 public BigDecimal getReorderLevel() {
     return reorderLevel;
 }
 
 public void setReorderLevel(BigDecimal reorderLevel) {
     this.reorderLevel = reorderLevel;
 }
 
 public BigDecimal getMaxStockLevel() {
     return maxStockLevel;
 }
 
 public void setMaxStockLevel(BigDecimal maxStockLevel) {
     this.maxStockLevel = maxStockLevel;
 }
 
 public BigDecimal getSafetyStock() {
     return safetyStock;
 }
 
 public void setSafetyStock(BigDecimal safetyStock) {
     this.safetyStock = safetyStock;
 }
 
 public BigDecimal getMinOrderQuantity() {
     return minOrderQuantity;
 }
 
 public void setMinOrderQuantity(BigDecimal minOrderQuantity) {
     this.minOrderQuantity = minOrderQuantity;
 }
 
 public String getRemarks() {
     return remarks;
 }
 
 public void setRemarks(String remarks) {
     this.remarks = remarks;
 }
}
