package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeAssignments;
import com.heptanesia.gorealla.model.NodeAssignments.AssigneeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface NodeAssignmentsRepository extends JpaRepository<NodeAssignments, String> {
	
	// Find all assignments for a node including inherited from parent hierarchy (top-down cascade)
	// Find all assignments for a node including inherited from parent hierarchy (top-down cascade)
	@Query(value = 
	    "SELECT na.RecCode, na.NodeId, na.StakeholderId, na.AssignmentType, " +
	    "na.StartDate, na.EndDate, na.ContractAmount, na.Notes, na.IsActive, " +
	    "na.InsertUser, na.InsertDate, na.DeviceId, na.IpAddress, na.ActiveFlag, " +
	    "na.UpdateUser, na.UpdateDate, na.AssigneeType, na.UserId, " +
	    "pn.NodeName, pn.CompletionPercentage, " +
	    "s.CompanyName, s.ContactPersonName, s.Email AS StakeholderEmail, s.StakeholderType, s.Specialization, " +
	    "u.FullName AS UserFullName, u.ShortName AS UserShortName, u.Email AS UserEmail, " +
	    "CASE WHEN na.NodeId = :nodeId THEN 1 ELSE 0 END as isDirect " +
	    "FROM NodeAssignments na " +
	    "INNER JOIN TreeNodes pn ON na.NodeId = pn.RecCode " +
	    "LEFT JOIN Stakeholders s ON na.StakeholderId = s.RecCode AND na.AssigneeType = 'STAKEHOLDER' " +
	    "LEFT JOIN Users u ON na.UserId = u.RecCode AND na.AssigneeType = 'USER' " +
	    "WHERE na.NodeId = :nodeId " +
	    "OR na.NodeId IN ( " +
	    "    SELECT ancestor.recCode " +
	    "    FROM TreeNodes current, " +
	    "    JSON_TABLE(current.TreePath, '$[*]' COLUMNS( " +
	    "        recCode VARCHAR(36) PATH '$.recCode' " +
	    "    )) AS ancestor " +
	    "    WHERE current.RecCode = :nodeId " +
	    ") " +
	    "AND na.IsActive = :isActive " +
	    "AND na.ActiveFlag = :activeFlag " +
	    "ORDER BY isDirect DESC, na.AssigneeType, na.StartDate DESC",
	    nativeQuery = true)
	List<Object[]> findAssignmentsWithInheritance(@Param("nodeId") String nodeId,
	                                               @Param("isActive") Boolean isActive,
	                                               @Param("activeFlag") Boolean activeFlag);
    
	// Missing method: findUnifiedAssignmentsByNodeId (for StakeholderServiceImpl.getUnifiedAssignmentsForNode)
	@Query("SELECT na FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
	       "AND na.activeFlag = :activeFlag ORDER BY na.assigneeType, na.startDate DESC")
	List<NodeAssignments> findUnifiedAssignmentsByNodeId(@Param("nodeId") String nodeId, 
	                                                    @Param("activeFlag") Boolean activeFlag);

	// Missing method: findByStakeholderRecCodeAndIsActiveAndActiveFlag (for stakeholder assignments)
	List<NodeAssignments> findByStakeholderRecCodeAndIsActiveAndActiveFlag(String stakeholderId, 
	                                                                       Boolean isActive, 
	                                                                       Boolean activeFlag);
	// Find all assignments for a user with active status
	@Query("SELECT na FROM NodeAssignments na WHERE na.user.recCode = :userId " +
	       "AND na.isActive = :isActive AND na.activeFlag = :activeFlag " +
	       "ORDER BY na.startDate DESC")
	List<NodeAssignments> findByUserRecCodeAndIsActiveAndActiveFlag(@Param("userId") String userId,
	                                                               @Param("isActive") Boolean isActive,
	                                                               @Param("activeFlag") Boolean activeFlag);

	// Find assignments by assignee type for a node
	@Query("SELECT na FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
	       "AND na.assigneeType = :assigneeType AND na.activeFlag = :activeFlag " +
	       "ORDER BY na.startDate DESC")
	List<NodeAssignments> findByNodeRecCodeAndAssigneeTypeAndActiveFlag(@Param("nodeId") String nodeId,
	                                                                   @Param("assigneeType") String assigneeType,
	                                                                   @Param("activeFlag") Boolean activeFlag);

	// Check if user is assigned to node with active status
	@Query("SELECT COUNT(na) > 0 FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
	       "AND na.user.recCode = :userId AND na.isActive = :isActive AND na.activeFlag = :activeFlag")
	boolean existsByNodeRecCodeAndUserRecCodeAndIsActiveAndActiveFlag(@Param("nodeId") String nodeId,
	                                                                 @Param("userId") String userId,
	                                                                 @Param("isActive") Boolean isActive,
	                                                                 @Param("activeFlag") Boolean activeFlag);

	// Check if stakeholder is assigned to node with active status  
	@Query("SELECT COUNT(na) > 0 FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
	       "AND na.stakeholder.recCode = :stakeholderId AND na.isActive = :isActive AND na.activeFlag = :activeFlag")
	boolean existsByNodeRecCodeAndStakeholderRecCodeAndIsActiveAndActiveFlag(@Param("nodeId") String nodeId,
	                                                                        @Param("stakeholderId") String stakeholderId,
	                                                                        @Param("isActive") Boolean isActive,
	                                                                        @Param("activeFlag") Boolean activeFlag);

	// Get assignments by assignment type
	List<NodeAssignments> findByAssignmentTypeAndIsActiveAndActiveFlag(String assignmentType, 
	                                                                  Boolean isActive, 
	                                                                  Boolean activeFlag);

	// Get assignment summary for project
	@Query("SELECT na.assignmentType, COUNT(na), SUM(na.contractAmount) FROM NodeAssignments na " +
	       "JOIN na.node pn WHERE pn.rootNode.recCode = :projectId " +
	       "AND na.isActive = true AND na.activeFlag = true " +
	       "GROUP BY na.assignmentType")
	List<Object[]> getAssignmentSummaryByProject(@Param("projectId") String projectId);

	// Get total contract value for stakeholder
	@Query("SELECT COALESCE(SUM(na.contractAmount), 0) FROM NodeAssignments na " +
	       "WHERE na.stakeholder.recCode = :stakeholderId " +
	       "AND na.isActive = true AND na.activeFlag = true")
	BigDecimal getTotalContractValueForStakeholder(@Param("stakeholderId") String stakeholderId);

	// Find assignments with conflicts (overlapping dates for same stakeholder)
	@Query("SELECT na FROM NodeAssignments na WHERE na.stakeholder.recCode = :stakeholderId " +
	       "AND na.isActive = true AND na.activeFlag = true " +
	       "AND na.startDate <= :endDate " +
	       "AND (na.endDate IS NULL OR na.endDate >= :startDate) " +
	       "AND na.recCode != :excludeAssignmentId")
	List<NodeAssignments> findConflictingAssignments(@Param("stakeholderId") String stakeholderId,
	                                                @Param("startDate") LocalDate startDate,
	                                                @Param("endDate") LocalDate endDate,
	                                                @Param("excludeAssignmentId") String excludeAssignmentId);

	// Get performance statistics for stakeholder
	@Query("SELECT COUNT(na), " +
	       "COUNT(CASE WHEN pn.status = 'Completed' THEN 1 END), " +
	       "AVG(pn.completionPercentage), " +
	       "SUM(na.contractAmount) " +
	       "FROM NodeAssignments na JOIN na.node pn " +
	       "WHERE na.stakeholder.recCode = :stakeholderId " +
	       "AND na.activeFlag = true")
	Object[] getStakeholderPerformanceStats(@Param("stakeholderId") String stakeholderId);

    // Check if node has any assignment by a specific user (via User table)
    @Query("SELECT COUNT(na) > 0 FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
           "AND na.user.recCode = :userId AND na.activeFlag = :activeFlag")
    boolean existsByNodeRecCodeAndUserRecCode(@Param("nodeId") String nodeId, 
                                             @Param("userId") String userId, 
                                             @Param("activeFlag") Boolean activeFlag);
    
    // Check if node has any assignment by a specific stakeholder (via Stakeholder table)  
    @Query("SELECT COUNT(na) > 0 FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
           "AND na.stakeholder.recCode = :stakeholderId AND na.activeFlag = :activeFlag")
    boolean existsByNodeRecCodeAndStakeholderRecCode(@Param("nodeId") String nodeId, 
                                                    @Param("stakeholderId") String stakeholderId, 
                                                    @Param("activeFlag") Boolean activeFlag);
    
    // Find assignments for a specific user across all nodes
    @Query("SELECT na FROM NodeAssignments na WHERE na.user.recCode = :userId " +
           "AND na.assigneeType = 'USER' AND na.activeFlag = :activeFlag " +
           "ORDER BY na.startDate DESC")
    List<NodeAssignments> findByUserRecCodeAndActiveFlag(@Param("userId") String userId, 
                                                        @Param("activeFlag") Boolean activeFlag);
    
    // Find assignments for a specific stakeholder across all nodes  
    @Query("SELECT na FROM NodeAssignments na WHERE na.stakeholder.recCode = :stakeholderId " +
           "AND na.assigneeType = 'STAKEHOLDER' AND na.activeFlag = :activeFlag " +
           "ORDER BY na.startDate DESC")
    List<NodeAssignments> findByStakeholderRecCodeAndActiveFlag(@Param("stakeholderId") String stakeholderId, 
                                                              @Param("activeFlag") Boolean activeFlag);
    
    // Find all assignments for a node (both Users and Stakeholders)
    @Query("SELECT na FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
           "AND na.activeFlag = :activeFlag ORDER BY na.assigneeType, na.startDate DESC")
    List<NodeAssignments> findByNodeRecCodeAndActiveFlag(@Param("nodeId") String nodeId, 
                                                        @Param("activeFlag") Boolean activeFlag);
    
    // Find assignments by assignee type for a node
    @Query("SELECT na FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
           "AND na.assigneeType = :assigneeType AND na.activeFlag = :activeFlag " +
           "ORDER BY na.startDate DESC")
    List<NodeAssignments> findByNodeRecCodeAndAssigneeTypeAndActiveFlag(@Param("nodeId") String nodeId,
                                                                       @Param("assigneeType") AssigneeType assigneeType,
                                                                       @Param("activeFlag") Boolean activeFlag);
    
    // ===== Existing Stakeholder Methods (Backward Compatibility) =====
    
    // Check if assignment exists for node and stakeholder
    boolean existsByNodeRecCodeAndStakeholderRecCodeAndActiveFlag(String nodeId, String stakeholderId, Boolean activeFlag);

    // Find assignments by node, type, and active status
    List<NodeAssignments> findByNodeRecCodeAndAssignmentTypeAndIsActiveAndActiveFlag(
        String nodeId, String assignmentType, Boolean isActive, Boolean activeFlag);
    
    // Find by node (legacy method)
    List<NodeAssignments> findByNodeRecCodeAndActiveFlagOrderByStartDate(String nodeId, Boolean activeFlag);
    
    // Find by stakeholder (legacy method)
    List<NodeAssignments> findByStakeholderRecCodeAndActiveFlagOrderByStartDate(String stakeholderId, Boolean activeFlag);
    
    // Find active assignments for node
    List<NodeAssignments> findByNodeRecCodeAndIsActiveAndActiveFlag(String nodeId, Boolean isActive, Boolean activeFlag);
        
    // Find assignments in date range
    @Query("SELECT na FROM NodeAssignments na WHERE " +
           "na.startDate <= :endDate AND (na.endDate IS NULL OR na.endDate >= :startDate) " +
           "AND na.activeFlag = :activeFlag")
    List<NodeAssignments> findAssignmentsInDateRange(@Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate,
                                                     @Param("activeFlag") Boolean activeFlag);
    
    // Find current assignments for node
    @Query("SELECT na FROM NodeAssignments na WHERE na.node.recCode = :nodeId " +
           "AND na.startDate <= :currentDate " +
           "AND (na.endDate IS NULL OR na.endDate >= :currentDate) " +
           "AND na.isActive = true AND na.activeFlag = true")
    List<NodeAssignments> findCurrentAssignmentsForNode(@Param("nodeId") String nodeId,
                                                       @Param("currentDate") LocalDate currentDate);
    
    // Find current assignments for stakeholder
    @Query("SELECT na FROM NodeAssignments na WHERE na.stakeholder.recCode = :stakeholderId " +
           "AND na.startDate <= :currentDate " +
           "AND (na.endDate IS NULL OR na.endDate >= :currentDate) " +
           "AND na.isActive = true AND na.activeFlag = true")
    List<NodeAssignments> findCurrentAssignmentsForStakeholder(@Param("stakeholderId") String stakeholderId,
                                                              @Param("currentDate") LocalDate currentDate);
    
    // Custom query to check assignment availability
    @Query("SELECT COUNT(na) FROM NodeAssignments na WHERE na.stakeholder.recCode = :stakeholderId " +
           "AND na.isActive = true AND na.activeFlag = true")
    long countActiveAssignmentsForStakeholder(@Param("stakeholderId") String stakeholderId);
    
    // Check if stakeholder assigned to node 
    @Query("SELECT COUNT(na) > 0 FROM NodeAssignments na WHERE " +
           "na.node.recCode = :nodeId AND na.stakeholder.recCode = :stakeholderId " +
           "AND na.isActive = true AND na.activeFlag = true")
    boolean isStakeholderAssignedToNode(@Param("nodeId") String nodeId, @Param("stakeholderId") String stakeholderId);
}