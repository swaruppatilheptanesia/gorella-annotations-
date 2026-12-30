package com.heptanesia.gorealla.dto.master;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

//Bulk Delete Request
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkItemDeleteRequest {
 
 @NotEmpty(message = "Item IDs list cannot be empty")
 @Size(max = 1000, message = "Cannot delete more than 1000 items at once")
 private List<String> itemIds;
 
 private Boolean force = false;
 private String reason;
 
 public List<String> getItemIds() {
     return itemIds;
 }
 
 public void setItemIds(List<String> itemIds) {
     this.itemIds = itemIds;
 }
 
 public Boolean getForce() {
     return force;
 }
 
 public void setForce(Boolean force) {
     this.force = force;
 }
 
 public String getReason() {
     return reason;
 }
 
 public void setReason(String reason) {
     this.reason = reason;
 }
}