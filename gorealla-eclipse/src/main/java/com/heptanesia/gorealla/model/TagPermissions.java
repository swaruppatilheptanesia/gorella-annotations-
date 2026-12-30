package com.heptanesia.gorealla.model;

import jakarta.persistence.*;

@Entity
@Table(name = "TagPermissions", indexes = {
    @Index(name = "idx_user_role_permission", columnList = "UserRole,PermissionType,IsAllowed"),
    @Index(name = "idx_tag_permissions", columnList = "TagCategoryId,TagDefinitionId,PermissionType")
})
public class TagPermissions extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagCategoryId")
    private TagCategories tagCategory;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TagDefinitionId")
    private TagDefinitions tagDefinition;
    
    @Column(name = "UserRole", length = 50, nullable = false)
    private String userRole;
    
    @Column(name = "PermissionType", length = 20, nullable = false)
    private String permissionType;
    
    @Column(name = "IsAllowed")
    private Boolean isAllowed = true;
    
    // Constructors
    public TagPermissions() {
        super();
    }
    
    // Getters and Setters
    public TagCategories getTagCategory() {
        return tagCategory;
    }
    
    public void setTagCategory(TagCategories tagCategory) {
        this.tagCategory = tagCategory;
    }
    
    public TagDefinitions getTagDefinition() {
        return tagDefinition;
    }
    
    public void setTagDefinition(TagDefinitions tagDefinition) {
        this.tagDefinition = tagDefinition;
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