package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.TagPermissions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagPermissionsRepository extends JpaRepository<TagPermissions, String> {
    
    // Find by role
    List<TagPermissions> findByUserRoleAndActiveFlag(String userRole, Boolean activeFlag);
    
    // Find by permission type
    List<TagPermissions> findByPermissionTypeAndActiveFlag(String permissionType, Boolean activeFlag);
    
    // Find specific permission
    Optional<TagPermissions> findByTagCategoryRecCodeAndUserRoleAndPermissionTypeAndActiveFlag(
            String tagCategoryId, String userRole, String permissionType, Boolean activeFlag);
    
    // Find permissions for tag definition
    Optional<TagPermissions> findByTagDefinitionRecCodeAndUserRoleAndPermissionTypeAndActiveFlag(
            String tagDefinitionId, String userRole, String permissionType, Boolean activeFlag);
    
    // Check permission
    @Query("SELECT tp.isAllowed FROM TagPermissions tp WHERE " +
           "(tp.tagCategory.recCode = :categoryId OR tp.tagDefinition.recCode = :definitionId) " +
           "AND tp.userRole = :userRole " +
           "AND tp.permissionType = :permissionType " +
           "AND tp.activeFlag = true")
    Boolean checkPermission(@Param("categoryId") String categoryId,
                          @Param("definitionId") String definitionId,
                          @Param("userRole") String userRole,
                          @Param("permissionType") String permissionType);
    
    // Get all permissions for role
    @Query("SELECT tp FROM TagPermissions tp " +
           "WHERE tp.userRole = :userRole " +
           "AND tp.isAllowed = true " +
           "AND tp.activeFlag = :activeFlag")
    List<TagPermissions> findAllowedPermissionsForRole(@Param("userRole") String userRole,
                                                      @Param("activeFlag") Boolean activeFlag);
}