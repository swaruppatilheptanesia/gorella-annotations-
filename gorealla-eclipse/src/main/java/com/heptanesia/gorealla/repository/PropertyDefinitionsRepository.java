package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.PropertyDefinitions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyDefinitionsRepository extends JpaRepository<PropertyDefinitions, String> {
    
    // Find by property name and node type
    Optional<PropertyDefinitions> findByPropertyNameAndNodeTypeRecCodeAndActiveFlag(String propertyName, String nodeTypeId, Boolean activeFlag);
    
    // Find global properties (nodeType is null)
    List<PropertyDefinitions> findByNodeTypeIsNullAndActiveFlag(Boolean activeFlag);
    
    // Find by node type
    List<PropertyDefinitions> findByNodeTypeRecCodeAndActiveFlagOrderByDisplayOrder(String nodeTypeId, Boolean activeFlag);
    
    // Find by property type
    List<PropertyDefinitions> findByPropertyTypeAndActiveFlag(String propertyType, Boolean activeFlag);
    
    // Find required properties
    List<PropertyDefinitions> findByIsRequiredAndActiveFlag(Boolean isRequired, Boolean activeFlag);
    
    // Find searchable properties
    List<PropertyDefinitions> findByIsSearchableAndActiveFlag(Boolean isSearchable, Boolean activeFlag);
    
    // Find by property group
    @Query("SELECT pd FROM PropertyDefinitions pd WHERE pd.propertyGroup = :group " +
           "AND pd.activeFlag = :activeFlag ORDER BY pd.displayOrder")
    List<PropertyDefinitions> findByPropertyGroup(@Param("group") String group, 
                                                 @Param("activeFlag") Boolean activeFlag);
    
    // Find properties for a node type including global
    @Query("SELECT pd FROM PropertyDefinitions pd WHERE " +
           "(pd.nodeType.recCode = :nodeTypeId OR pd.nodeType IS NULL) " +
           "AND pd.activeFlag = :activeFlag " +
           "ORDER BY pd.propertyGroup, pd.displayOrder")
    List<PropertyDefinitions> findPropertiesForNodeType(@Param("nodeTypeId") String nodeTypeId,
                                                       @Param("activeFlag") Boolean activeFlag);
    
    // Check if property name exists
    @Query("SELECT CASE WHEN COUNT(pd) > 0 THEN true ELSE false END FROM PropertyDefinitions pd WHERE " +
           "pd.propertyName = :propertyName AND " +
           "(pd.nodeType.recCode = :nodeTypeId OR " +
           "(pd.nodeType IS NULL AND :nodeTypeId IS NULL)) AND " +
           "pd.activeFlag = true")
    boolean existsByPropertyNameAndNodeType(@Param("propertyName") String propertyName,
                                           @Param("nodeTypeId") String nodeTypeId);
}