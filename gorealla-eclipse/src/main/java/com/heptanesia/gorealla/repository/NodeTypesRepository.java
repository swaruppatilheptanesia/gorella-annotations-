package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodeTypesRepository extends JpaRepository<NodeTypes, String> {
    
    // Find by type name
    Optional<NodeTypes> findByTypeNameAndActiveFlag(String typeName, Boolean activeFlag);
    
    // Check existence
    boolean existsByTypeNameAndActiveFlag(String typeName, Boolean activeFlag);
    
    // Find all active types ordered
    @Query("SELECT nt FROM NodeTypes nt WHERE nt.activeFlag = :activeFlag ORDER BY nt.displayOrder, nt.typeName")
    List<NodeTypes> findAllActive(@Param("activeFlag") Boolean activeFlag);
    
    // Find system types
    List<NodeTypes> findByIsSystemTypeAndActiveFlag(Boolean isSystemType, Boolean activeFlag);
    
    // Find by filters
    @Query("SELECT nt FROM NodeTypes nt WHERE nt.activeFlag = :activeFlag " +
           "AND (:isSystem IS NULL OR nt.isSystemType = :isSystem) " +
           "ORDER BY nt.displayOrder, nt.typeName")
    List<NodeTypes> findByFilters(@Param("isSystem") Boolean isSystem, 
                                  @Param("activeFlag") Boolean activeFlag);
    
    // Get types for dropdown
    @Query("SELECT nt FROM NodeTypes nt WHERE nt.activeFlag = true ORDER BY nt.displayOrder, nt.typeName")
    List<NodeTypes> findAllForDropdown();
    
    // Find by type name pattern (for searching)
    List<NodeTypes> findByTypeNameContainingIgnoreCaseAndActiveFlag(String typeName, Boolean activeFlag);
}