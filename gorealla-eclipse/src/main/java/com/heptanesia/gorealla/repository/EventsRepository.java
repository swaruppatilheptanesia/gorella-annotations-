package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.Events;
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
public interface EventsRepository extends JpaRepository<Events, String> {
    
    // ===== BASIC FINDERS =====
    
    Optional<Events> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find all active events
    Page<Events> findByActiveFlag(Boolean activeFlag, Pageable pageable);
    
    // Find by event status
    Page<Events> findByEventStatusAndActiveFlag(String eventStatus, Boolean activeFlag, Pageable pageable);
    List<Events> findByEventStatusAndActiveFlag(String eventStatus, Boolean activeFlag);
    
    // Find by event type
    Page<Events> findByEventTypeAndActiveFlag(String eventType, Boolean activeFlag, Pageable pageable);
    
    // Find by event manager
    Page<Events> findByEventManagerAndActiveFlag(String eventManager, Boolean activeFlag, Pageable pageable);
    List<Events> findByEventManagerAndActiveFlag(String eventManager, Boolean activeFlag);
    
    // Find by linked project
    List<Events> findByLinkedProjectIdAndActiveFlag(String linkedProjectId, Boolean activeFlag);
    
    // ===== DATE-BASED QUERIES =====
    
    // Find ongoing events (current date between start and end)
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND CURRENT_DATE BETWEEN e.startDate AND e.endDate " +
           "ORDER BY e.startDate DESC")
    List<Events> findOngoingEvents(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND CURRENT_DATE BETWEEN e.startDate AND e.endDate")
    Page<Events> findOngoingEvents(@Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Find upcoming events (start date in future)
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND e.startDate > CURRENT_DATE " +
           "ORDER BY e.startDate ASC")
    List<Events> findUpcomingEvents(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND e.startDate > CURRENT_DATE")
    Page<Events> findUpcomingEvents(@Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Find completed events (end date in past)
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND e.endDate < CURRENT_DATE " +
           "ORDER BY e.endDate DESC")
    List<Events> findCompletedEvents(@Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND e.endDate < CURRENT_DATE")
    Page<Events> findCompletedEvents(@Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Find events within date range
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND e.startDate <= :endDate " +
           "AND e.endDate >= :startDate " +
           "ORDER BY e.startDate ASC")
    List<Events> findEventsByDateRange(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       @Param("activeFlag") Boolean activeFlag);
    
    // Find events starting on specific date
    List<Events> findByStartDateAndActiveFlag(LocalDate startDate, Boolean activeFlag);
    
    // Find events ending on specific date
    List<Events> findByEndDateAndActiveFlag(LocalDate endDate, Boolean activeFlag);
    
    // ===== SEARCH QUERIES =====
    
    // Search events by name or description
    @Query("SELECT e FROM Events e WHERE " +
           "(LOWER(e.eventName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.eventDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.eventLocation) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND e.activeFlag = :activeFlag")
    Page<Events> searchEvents(@Param("searchTerm") String searchTerm,
                              @Param("activeFlag") Boolean activeFlag,
                              Pageable pageable);
    
    // Advanced search with multiple filters
    @Query("SELECT e FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
           "     LOWER(e.eventName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "     LOWER(e.eventDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:eventType IS NULL OR e.eventType = :eventType) " +
           "AND (:eventStatus IS NULL OR e.eventStatus = :eventStatus) " +
           "AND (:eventManager IS NULL OR e.eventManager = :eventManager) " +
           "AND (:startDate IS NULL OR e.startDate >= :startDate) " +
           "AND (:endDate IS NULL OR e.endDate <= :endDate)")
    Page<Events> searchEventsWithFilters(
            @Param("searchTerm") String searchTerm,
            @Param("eventType") String eventType,
            @Param("eventStatus") String eventStatus,
            @Param("eventManager") String eventManager,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // ===== EVENT DETAILS WITH JOINS =====
    
    // Find event with related data (for detail view)
    @Query("SELECT e FROM Events e " +
           "LEFT JOIN FETCH e.linkedProject " +
           "LEFT JOIN FETCH e.eventManagerUser " +
           "WHERE e.recCode = :eventId AND e.activeFlag = :activeFlag")
    Optional<Events> findByIdWithDetails(@Param("eventId") String eventId,
                                         @Param("activeFlag") Boolean activeFlag);
    
    // ===== STATUS-BASED QUERIES =====
    
    // Find events by multiple statuses
    @Query("SELECT e FROM Events e WHERE " +
           "e.eventStatus IN :statuses " +
           "AND e.activeFlag = :activeFlag " +
           "ORDER BY e.startDate DESC")
    List<Events> findByEventStatusIn(@Param("statuses") List<String> statuses,
                                     @Param("activeFlag") Boolean activeFlag);
    
    // Count events by status
    @Query("SELECT e.eventStatus, COUNT(e) FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "GROUP BY e.eventStatus")
    List<Object[]> countEventsByStatus(@Param("activeFlag") Boolean activeFlag);
    
    // Count events by type
    @Query("SELECT e.eventType, COUNT(e) FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "GROUP BY e.eventType")
    List<Object[]> countEventsByType(@Param("activeFlag") Boolean activeFlag);
    
    // Count events by manager
    @Query("SELECT e.eventManager, COUNT(e) FROM Events e WHERE " +
           "e.activeFlag = :activeFlag " +
           "GROUP BY e.eventManager")
    List<Object[]> countEventsByManager(@Param("activeFlag") Boolean activeFlag);
    
    // ===== CHECKLIST CONFIGURATION =====
    
    // Find events with checklist enabled
    @Query("SELECT e FROM Events e WHERE " +
           "e.hasChecklist = true " +
           "AND e.activeFlag = :activeFlag " +
           "ORDER BY e.startDate DESC")
    List<Events> findEventsWithChecklist(@Param("activeFlag") Boolean activeFlag);
    
    // Find events using specific template
    List<Events> findByChecklistTemplateIdAndActiveFlag(String checklistTemplateId, Boolean activeFlag);
    
    // ===== UPDATE OPERATIONS =====
    
    // Update event status
    @Modifying
    @Query("UPDATE Events e SET " +
           "e.eventStatus = :eventStatus, " +
           "e.updateDate = CURRENT_TIMESTAMP, " +
           "e.updateUser = :userId " +
           "WHERE e.recCode = :eventId")
    void updateEventStatus(@Param("eventId") String eventId,
                          @Param("eventStatus") String eventStatus,
                          @Param("userId") String userId);
    
    // Update event manager
    @Modifying
    @Query("UPDATE Events e SET " +
           "e.eventManager = :eventManager, " +
           "e.updateDate = CURRENT_TIMESTAMP, " +
           "e.updateUser = :userId " +
           "WHERE e.recCode = :eventId")
    void updateEventManager(@Param("eventId") String eventId,
                           @Param("eventManager") String eventManager,
                           @Param("userId") String userId);
    
    // ===== VALIDATION QUERIES =====
    
    // Check if event name exists (for duplicate prevention)
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Events e WHERE " +
           "LOWER(e.eventName) = LOWER(:eventName) " +
           "AND e.recCode != :excludeId " +
           "AND e.activeFlag = true")
    boolean existsByEventName(@Param("eventName") String eventName,
                             @Param("excludeId") String excludeId);
    
    // Check if event exists at same location and overlapping dates
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Events e WHERE " +
           "LOWER(e.eventLocation) = LOWER(:location) " +
           "AND e.recCode != :excludeId " +
           "AND e.activeFlag = true " +
           "AND e.startDate <= :endDate " +
           "AND e.endDate >= :startDate")
    boolean existsOverlappingEventAtLocation(@Param("location") String location,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate,
                                            @Param("excludeId") String excludeId);
    
    // ===== STATISTICS & REPORTING =====
    
    // Get event summary statistics
    @Query("SELECT " +
           "COUNT(e) as totalEvents, " +
           "COUNT(CASE WHEN CURRENT_DATE BETWEEN e.startDate AND e.endDate THEN 1 END) as ongoingEvents, " +
           "COUNT(CASE WHEN e.startDate > CURRENT_DATE THEN 1 END) as upcomingEvents, " +
           "COUNT(CASE WHEN e.endDate < CURRENT_DATE THEN 1 END) as completedEvents " +
           "FROM Events e WHERE e.activeFlag = :activeFlag")
    Object[] getEventSummaryStatistics(@Param("activeFlag") Boolean activeFlag);
    
    // Get events by manager with counts
    @Query("SELECT e.eventManager, COUNT(e), " +
           "COUNT(CASE WHEN CURRENT_DATE BETWEEN e.startDate AND e.endDate THEN 1 END) " +
           "FROM Events e WHERE e.activeFlag = :activeFlag " +
           "GROUP BY e.eventManager")
    List<Object[]> getEventCountsByManager(@Param("activeFlag") Boolean activeFlag);
    
    // ===== SOFT DELETE =====
    
    @Modifying
    @Query("UPDATE Events e SET " +
           "e.activeFlag = false, " +
           "e.updateDate = CURRENT_TIMESTAMP, " +
           "e.updateUser = :userId " +
           "WHERE e.recCode = :eventId")
    void softDelete(@Param("eventId") String eventId, @Param("userId") String userId);
}