package com.heptanesia.gorealla.dto.master;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

//Bulk Update Preferred Vendor Request
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemVendorUpdateRequest {
 
 @NotEmpty(message = "Item IDs list cannot be empty")
 @Size(max = 1000, message = "Cannot update more than 1000 items at once")
 private List<String> itemIds;
 
 private String preferredVendorId; // Can be null to remove preferred vendor
 
 private String remarks;
 
 public List<String> getItemIds() {
     return itemIds;
 }
 
 public void setItemIds(List<String> itemIds) {
     this.itemIds = itemIds;
 }
 
 public String getPreferredVendorId() {
     return preferredVendorId;
 }
 
 public void setPreferredVendorId(String preferredVendorId) {
     this.preferredVendorId = preferredVendorId;
 }
 
 public String getRemarks() {
     return remarks;
 }
 
 public void setRemarks(String remarks) {
     this.remarks = remarks;
 }
}