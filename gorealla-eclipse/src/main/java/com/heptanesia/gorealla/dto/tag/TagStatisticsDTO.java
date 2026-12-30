package com.heptanesia.gorealla.dto.tag;

//Additional DTOs

public class TagStatisticsDTO {
 private String tagId;
 private String tagName;
 private String categoryName;
 private Long usageCount;
 private Double usagePercentage;
 
 // Getters and setters
 public String getTagId() {
     return tagId;
 }
 
 public void setTagId(String tagId) {
     this.tagId = tagId;
 }
 
 public String getTagName() {
     return tagName;
 }
 
 public void setTagName(String tagName) {
     this.tagName = tagName;
 }
 
 public String getCategoryName() {
     return categoryName;
 }
 
 public void setCategoryName(String categoryName) {
     this.categoryName = categoryName;
 }
 
 public Long getUsageCount() {
     return usageCount;
 }
 
 public void setUsageCount(Long usageCount) {
     this.usageCount = usageCount;
 }
 
 public Double getUsagePercentage() {
     return usagePercentage;
 }
 
 public void setUsagePercentage(Double usagePercentage) {
     this.usagePercentage = usagePercentage;
 }
}