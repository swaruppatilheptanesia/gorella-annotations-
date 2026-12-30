package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeDependencies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NodeDependenciesRepository extends JpaRepository<NodeDependencies, String> {
    
    // Find by dependent node
    List<NodeDependencies> findByDependentNodeRecCodeAndActiveFlag(String dependentNodeId, Boolean activeFlag);
    
    // Find by prerequisite node
    List<NodeDependencies> findByPrerequisiteNodeRecCodeAndActiveFlag(String prerequisiteNodeId, Boolean activeFlag);
    
    // Find active dependencies
    List<NodeDependencies> findByDependentNodeRecCodeAndIsActiveAndActiveFlag(String dependentNodeId, Boolean isActive, Boolean activeFlag);
    
    // Find specific dependency
    Optional<NodeDependencies> findByDependentNodeRecCodeAndPrerequisiteNodeRecCodeAndDependencyTypeAndActiveFlag(
            String dependentNodeId, String prerequisiteNodeId, String dependencyType, Boolean activeFlag);
    
    // Find by dependency type
    List<NodeDependencies> findByDependencyTypeAndActiveFlag(String dependencyType, Boolean activeFlag);
    
    // Find overridable dependencies
    List<NodeDependencies> findByCanOverrideAndIsActiveAndActiveFlag(Boolean canOverride, Boolean isActive, Boolean activeFlag);
    
    // Find overridden dependencies
    @Query("SELECT nd FROM NodeDependencies nd WHERE nd.overriddenBy IS NOT NULL " +
           "AND nd.activeFlag = :activeFlag ORDER BY nd.overriddenDate DESC")
    List<NodeDependencies> findOverriddenDependencies(@Param("activeFlag") Boolean activeFlag);
    
    // Check for circular dependency
    @Query("SELECT CASE WHEN COUNT(nd) > 0 THEN true ELSE false END FROM NodeDependencies nd WHERE " +
           "nd.dependentNode.recCode = :prerequisiteNodeId " +
           "AND nd.prerequisiteNode.recCode = :dependentNodeId " +
           "AND nd.isActive = true AND nd.activeFlag = true")
    boolean hasCircularDependency(@Param("dependentNodeId") String dependentNodeId,
                                  @Param("prerequisiteNodeId") String prerequisiteNodeId);
    
    // Find all dependencies in a chain
    @Query(value = "WITH RECURSIVE dependency_chain AS ( " +
           "SELECT nd.* FROM NodeDependencies nd " +
           "JOIN TreeNodes pn ON nd.DependentNodeId = pn.RecCode " +
           "WHERE pn.RecCode = :nodeId " +
           "AND nd.IsActive = 1 AND nd.ActiveFlag = 1 " +
           "UNION ALL " +
           "SELECT nd.* FROM NodeDependencies nd " +
           "INNER JOIN dependency_chain dc ON nd.DependentNodeId = dc.PrerequisiteNodeId " +
           "WHERE nd.IsActive = 1 AND nd.ActiveFlag = 1) " +
           "SELECT * FROM dependency_chain", nativeQuery = true)
    List<NodeDependencies> findDependencyChain(@Param("nodeId") String nodeId);
    
    // Find blocking dependencies
    @Query("SELECT nd FROM NodeDependencies nd " +
           "JOIN TreeNodes pn ON pn.recCode = nd.prerequisiteNode.recCode " +
           "WHERE nd.dependentNode.recCode = :nodeId " +
           "AND nd.dependencyType = 'Must Finish Before' " +
           "AND pn.completionPercentage < 100 " +
           "AND nd.isActive = true AND nd.activeFlag = true")
    List<NodeDependencies> findBlockingDependencies(@Param("nodeId") String nodeId);
    
    // Override dependency
    @Modifying
    @Query("UPDATE NodeDependencies nd SET " +
           "nd.overriddenBy = :userId, " +
           "nd.overriddenDate = :overrideDate, " +
           "nd.overrideReason = :reason " +
           "WHERE nd.recCode = :dependencyId")
    void overrideDependency(@Param("dependencyId") String dependencyId,
                           @Param("userId") String userId,
                           @Param("overrideDate") LocalDateTime overrideDate,
                           @Param("reason") String reason);
    
    // Count dependencies for node
    @Query("SELECT COUNT(nd) FROM NodeDependencies nd WHERE " +
           "(nd.dependentNode.recCode = :nodeId OR nd.prerequisiteNode.recCode = :nodeId) " +
           "AND nd.isActive = true AND nd.activeFlag = true")
    long countDependenciesForNode(@Param("nodeId") String nodeId);
}