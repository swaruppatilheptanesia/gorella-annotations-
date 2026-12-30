package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.EventTeams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventTeamsRepository extends JpaRepository<EventTeams, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<EventTeams> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find all team members for an event
    List<EventTeams> findByEventIdAndActiveFlag(String eventId, Boolean activeFlag);
    
    Page<EventTeams> findByEventIdAndActiveFlag(String eventId, Boolean activeFlag, Pageable pageable);
    
    // Find active team members for an event
    List<EventTeams> findByEventIdAndIsActiveAndActiveFlag(
            String eventId,
            Boolean isActive,
            Boolean activeFlag);
    
    Page<EventTeams> findByEventIdAndIsActiveAndActiveFlag(
            String eventId,
            Boolean isActive,
            Boolean activeFlag,
            Pageable pageable);
    
    // ===== UNIFIED MEMBER QUERIES (Recommended Approach) =====
    
    // Find all events for a member (User or ExternalPerson)
    @Query("SELECT et FROM EventTeams et WHERE " +
           "((et.memberType = 'User' AND et.userId = :memberId) OR " +
           "(et.memberType = 'ExternalPerson' AND et.externalPersonId = :memberId)) " +
           "AND et.activeFlag = :activeFlag " +
           "ORDER BY et.assignmentDate DESC")
    List<EventTeams> findByMemberId(
            @Param("memberId") String memberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find active assignments for a member
    @Query("SELECT et FROM EventTeams et WHERE " +
           "((et.memberType = 'User' AND et.userId = :memberId) OR " +
           "(et.memberType = 'ExternalPerson' AND et.externalPersonId = :memberId)) " +
           "AND et.isActive = :isActive " +
           "AND et.activeFlag = :activeFlag " +
           "ORDER BY et.assignmentDate DESC")
    List<EventTeams> findByMemberIdAndIsActive(
            @Param("memberId") String memberId,
            @Param("isActive") Boolean isActive,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find by member and event
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND ((et.memberType = 'User' AND et.userId = :memberId) OR " +
           "(et.memberType = 'ExternalPerson' AND et.externalPersonId = :memberId)) " +
           "AND et.activeFlag = :activeFlag")
    Optional<EventTeams> findByEventIdAndMemberId(
            @Param("eventId") String eventId,
            @Param("memberId") String memberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Check if member is already assigned to event
    @Query("SELECT CASE WHEN COUNT(et) > 0 THEN true ELSE false END FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND ((et.memberType = 'User' AND et.userId = :memberId) OR " +
           "(et.memberType = 'ExternalPerson' AND et.externalPersonId = :memberId)) " +
           "AND et.isActive = true " +
           "AND et.activeFlag = true")
    boolean existsByEventIdAndMemberId(
            @Param("eventId") String eventId,
            @Param("memberId") String memberId);
    
    // ===== ROLE-BASED QUERIES =====
    
    // Find team members by role
    List<EventTeams> findByEventIdAndEventRoleAndIsActiveAndActiveFlag(
            String eventId,
            String eventRole,
            Boolean isActive,
            Boolean activeFlag);
    
    // Find all Heads for an event
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.eventRole = 'Head' " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag")
    List<EventTeams> findHeadsByEvent(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find all Supervisors for an event
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.eventRole = 'Supervisor' " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag")
    List<EventTeams> findSupervisorsByEvent(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find all SalesReps for an event
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.eventRole = 'SalesRep' " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag")
    List<EventTeams> findSalesRepsByEvent(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Count members by role
    @Query("SELECT et.eventRole, COUNT(et) FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag " +
           "GROUP BY et.eventRole")
    List<Object[]> countMembersByRole(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== MEMBER TYPE QUERIES =====
    
    // Find by member type (User vs ExternalPerson)
    List<EventTeams> findByEventIdAndMemberTypeAndIsActiveAndActiveFlag(
            String eventId,
            String memberType,
            Boolean isActive,
            Boolean activeFlag);
    
    // Count members by type
    @Query("SELECT et.memberType, COUNT(et) FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag " +
           "GROUP BY et.memberType")
    List<Object[]> countMembersByType(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== USER-SPECIFIC QUERIES =====
    
    // Find events for a User
    List<EventTeams> findByUserIdAndIsActiveAndActiveFlag(
            String userId,
            Boolean isActive,
            Boolean activeFlag);
    
    Page<EventTeams> findByUserIdAndIsActiveAndActiveFlag(
            String userId,
            Boolean isActive,
            Boolean activeFlag,
            Pageable pageable);
    
    // ===== EXTERNAL PERSON-SPECIFIC QUERIES =====
    
    // Find events for an ExternalPerson
    List<EventTeams> findByExternalPersonIdAndIsActiveAndActiveFlag(
            String externalPersonId,
            Boolean isActive,
            Boolean activeFlag);
    
    Page<EventTeams> findByExternalPersonIdAndIsActiveAndActiveFlag(
            String externalPersonId,
            Boolean isActive,
            Boolean activeFlag,
            Pageable pageable);
    
    // ===== ASSIGNMENT DATE QUERIES =====
    
    // Find assignments within date range
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.assignmentDate BETWEEN :startDate AND :endDate " +
           "AND et.activeFlag = :activeFlag " +
           "ORDER BY et.assignmentDate DESC")
    List<EventTeams> findByEventIdAndAssignmentDateBetween(
            @Param("eventId") String eventId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find recently assigned members
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.assignmentDate >= :sinceDate " +
           "AND et.activeFlag = :activeFlag " +
           "ORDER BY et.assignmentDate DESC")
    List<EventTeams> findRecentAssignments(
            @Param("eventId") String eventId,
            @Param("sinceDate") LocalDate sinceDate,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== DETAILED QUERIES WITH JOINS =====
    
    // Find team with event details
    @Query("SELECT et FROM EventTeams et " +
           "LEFT JOIN FETCH et.event e " +
           "WHERE et.eventId = :eventId " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag " +
           "ORDER BY et.eventRole, et.assignmentDate")
    List<EventTeams> findByEventIdWithEventDetails(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find team member with User details (for User members)
    @Query("SELECT et FROM EventTeams et " +
           "LEFT JOIN FETCH et.user u " +
           "WHERE et.recCode = :teamMemberId " +
           "AND et.memberType = 'User' " +
           "AND et.activeFlag = :activeFlag")
    Optional<EventTeams> findByIdWithUserDetails(
            @Param("teamMemberId") String teamMemberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find team member with ExternalPerson details
    @Query("SELECT et FROM EventTeams et " +
           "LEFT JOIN FETCH et.externalPerson ep " +
           "WHERE et.recCode = :teamMemberId " +
           "AND et.memberType = 'ExternalPerson' " +
           "AND et.activeFlag = :activeFlag")
    Optional<EventTeams> findByIdWithExternalPersonDetails(
            @Param("teamMemberId") String teamMemberId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== PERFORMANCE/TARGET QUERIES =====
    
    // Find team members with targets set
    @Query("SELECT et FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.targetLeads IS NOT NULL " +
           "AND et.isActive = true " +
           "AND et.activeFlag = :activeFlag")
    List<EventTeams> findMembersWithTargets(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Deactivate team member
    @Modifying
    @Query("UPDATE EventTeams et SET " +
           "et.isActive = false, " +
           "et.removedDate = :removedDate, " +
           "et.updateDate = CURRENT_TIMESTAMP, " +
           "et.updateUser = :userId " +
           "WHERE et.recCode = :teamMemberId")
    void deactivateTeamMember(
            @Param("teamMemberId") String teamMemberId,
            @Param("removedDate") LocalDate removedDate,
            @Param("userId") String userId);
    
    // Update role
    @Modifying
    @Query("UPDATE EventTeams et SET " +
           "et.eventRole = :eventRole, " +
           "et.updateDate = CURRENT_TIMESTAMP, " +
           "et.updateUser = :userId " +
           "WHERE et.recCode = :teamMemberId")
    void updateEventRole(
            @Param("teamMemberId") String teamMemberId,
            @Param("eventRole") String eventRole,
            @Param("userId") String userId);
    
    // Update targets
    @Modifying
    @Query("UPDATE EventTeams et SET " +
           "et.targetLeads = :targetLeads, " +
           "et.targetQuality = :targetQuality, " +
           "et.updateDate = CURRENT_TIMESTAMP, " +
           "et.updateUser = :userId " +
           "WHERE et.recCode = :teamMemberId")
    void updateTargets(
            @Param("teamMemberId") String teamMemberId,
            @Param("targetLeads") Integer targetLeads,
            @Param("targetQuality") String targetQuality,
            @Param("userId") String userId);
    
    // ===== VALIDATION QUERIES =====
    
    // Check if member has specific role in event
    @Query("SELECT CASE WHEN COUNT(et) > 0 THEN true ELSE false END FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND ((et.memberType = 'User' AND et.userId = :memberId) OR " +
           "(et.memberType = 'ExternalPerson' AND et.externalPersonId = :memberId)) " +
           "AND et.eventRole = :role " +
           "AND et.isActive = true " +
           "AND et.activeFlag = true")
    boolean memberHasRoleInEvent(
            @Param("eventId") String eventId,
            @Param("memberId") String memberId,
            @Param("role") String role);
    
    // ===== STATISTICS =====
    
    // Get team summary for event
    @Query("SELECT " +
           "COUNT(et) as totalMembers, " +
           "COUNT(CASE WHEN et.isActive = true THEN 1 END) as activeMembers, " +
           "COUNT(CASE WHEN et.eventRole = 'Head' THEN 1 END) as heads, " +
           "COUNT(CASE WHEN et.eventRole = 'Supervisor' THEN 1 END) as supervisors, " +
           "COUNT(CASE WHEN et.eventRole = 'SalesRep' THEN 1 END) as salesReps " +
           "FROM EventTeams et WHERE " +
           "et.eventId = :eventId " +
           "AND et.activeFlag = :activeFlag")
    Object[] getTeamSummary(
            @Param("eventId") String eventId,
            @Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE EventTeams et SET " +
           "et.activeFlag = false, " +
           "et.updateDate = CURRENT_TIMESTAMP, " +
           "et.updateUser = :userId " +
           "WHERE et.recCode = :teamMemberId")
    void softDelete(
            @Param("teamMemberId") String teamMemberId,
            @Param("userId") String userId);
    
    // Soft delete all team members for an event
    @Modifying
    @Query("UPDATE EventTeams et SET " +
           "et.activeFlag = false, " +
           "et.updateDate = CURRENT_TIMESTAMP, " +
           "et.updateUser = :userId " +
           "WHERE et.eventId = :eventId")
    void softDeleteByEvent(
            @Param("eventId") String eventId,
            @Param("userId") String userId);
}