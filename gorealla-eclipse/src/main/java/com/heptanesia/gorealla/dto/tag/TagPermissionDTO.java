package com.heptanesia.gorealla.dto.tag;

import com.heptanesia.gorealla.dto.common.BaseDTO;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TagPermissionDTO extends BaseDTO {
    private String tagCategoryId;
    private String categoryName;
    private String tagDefinitionId;
    private String tagName;
    
    @NotBlank(message = "User role is required")
    private String userRole;
    
    @NotBlank(message = "Permission type is required")
    @Pattern(regexp = "View|Create|Edit|Delete", message = "Invalid permission type")
    private String permissionType;
    
    private Boolean isAllowed;
    
    // Getters and Setters
    public String getTagCategoryId() {
        return tagCategoryId;
    }
    
    public void setTagCategoryId(String tagCategoryId) {
        this.tagCategoryId = tagCategoryId;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getTagDefinitionId() {
        return tagDefinitionId;
    }
    
    public void setTagDefinitionId(String tagDefinitionId) {
        this.tagDefinitionId = tagDefinitionId;
    }
    
    public String getTagName() {
        return tagName;
    }
    
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
    
    public String getUserRole() {
        return userRole;
    }
    
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    
    public String getPermissionType() {
        return permissionType;
    }
    
    public void setPermissionType(String permissionType) {
        this.permissionType = permissionType;
    }
    
    public Boolean getIsAllowed() {
        return isAllowed;
    }
    
    public void setIsAllowed(Boolean isAllowed) {
        this.isAllowed = isAllowed;
    }
}