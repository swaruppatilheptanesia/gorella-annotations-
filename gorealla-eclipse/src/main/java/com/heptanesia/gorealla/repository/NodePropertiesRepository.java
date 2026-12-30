package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeProperties;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodePropertiesRepository extends JpaRepository<NodeProperties, String> {
	
	// Count properties by definition
    long countByPropertyDefinitionRecCodeAndActiveFlag(String propertyDefinitionId, Boolean activeFlag);
    
    // Find by node and property definition
    Optional<NodeProperties> findByNodeRecCodeAndPropertyDefinitionRecCodeAndActiveFlag(String nodeId, String propertyDefinitionId, Boolean activeFlag);
    
    // Find all properties for a node
    List<NodeProperties> findByNodeRecCodeAndActiveFlag(String nodeId, Boolean activeFlag);
    
    // Find by validation status
    List<NodeProperties> findByNodeRecCodeAndValidationStatusAndActiveFlag(String nodeId, String validationStatus, Boolean activeFlag);
    
    // Delete properties for a node
    @Modifying
    @Query("UPDATE NodeProperties np SET np.activeFlag = false WHERE np.node.recCode = :nodeId")
    void softDeleteByNodeId(@Param("nodeId") String nodeId);
    
    // Find properties with errors
    @Query("SELECT np FROM NodeProperties np WHERE np.validationStatus = 'Invalid' " +
           "AND np.activeFlag = :activeFlag")
    List<NodeProperties> findPropertiesWithErrors(@Param("activeFlag") Boolean activeFlag);
    
    // Find properties by type and value
    @Query("SELECT np FROM NodeProperties np " +
           "JOIN np.propertyDefinition pd " +
           "WHERE pd.propertyType = :propertyType " +
           "AND np.textValue = :value " +
           "AND np.activeFlag = :activeFlag")
    List<NodeProperties> findByPropertyTypeAndTextValue(@Param("propertyType") String propertyType,
                                                       @Param("value") String value,
                                                       @Param("activeFlag") Boolean activeFlag);
    
    // Get properties with definitions
    @Query("SELECT np FROM NodeProperties np " +
           "JOIN FETCH np.propertyDefinition pd " +
           "WHERE np.node.recCode = :nodeId AND np.activeFlag = :activeFlag " +
           "ORDER BY pd.propertyGroup, pd.displayOrder")
    List<NodeProperties> findByNodeIdWithDefinitions(@Param("nodeId") String nodeId,
                                                    @Param("activeFlag") Boolean activeFlag);
    
    // Check if node has all required properties
    @Query("SELECT CASE WHEN COUNT(pd) = COUNT(np) THEN true ELSE false END FROM PropertyDefinitions pd " +
           "LEFT JOIN NodeProperties np ON np.propertyDefinition.recCode = pd.recCode " +
           "AND np.node.recCode = :nodeId AND np.activeFlag = true " +
           "WHERE pd.isRequired = true AND pd.activeFlag = true " +
           "AND (pd.nodeType.recCode = :nodeTypeId OR pd.nodeType IS NULL)")
    boolean hasAllRequiredProperties(@Param("nodeId") String nodeId,
                                    @Param("nodeTypeId") String nodeTypeId);
}