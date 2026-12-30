package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeTasks;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NodeTasksRepository extends JpaRepository<NodeTasks, String> {
	
	// Search tasks
	@Query(value = "SELECT nt.*, " +
		       "CASE " +
		       "WHEN nt.AssigneeType = 'User' THEN u.FullName " +
		       "WHEN nt.AssigneeType = 'Stakeholder' THEN s.ContactPersonName " +
		       "ELSE NULL END as assignedToName " +
		       "FROM NodeTasks nt " +
		       "LEFT JOIN Users u ON nt.AssignedTo = u.RecCode AND nt.AssigneeType = 'User' " +
		       "LEFT JOIN Stakeholders s ON nt.AssignedTo = s.RecCode AND nt.AssigneeType = 'Stakeholder' " +
		       "WHERE (LOWER(nt.TaskName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
		       "LOWER(nt.TaskDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
		       "AND nt.ActiveFlag = :activeFlag " +
		       "ORDER BY ?#{#pageable}",
		       countQuery = "SELECT COUNT(*) FROM NodeTasks nt WHERE " +
		       "(LOWER(nt.TaskName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
		       "LOWER(nt.TaskDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
		       "AND nt.ActiveFlag = :activeFlag",
		       nativeQuery = true)
		Page<NodeTasks> searchTasks(@Param("searchTerm") String searchTerm,
		                           @Param("activeFlag") Boolean activeFlag,
		                           Pageable pageable);

		// Find by node with assignee name
		@Query(value = "SELECT nt.*, " +
		       "CASE " +
		       "WHEN nt.AssigneeType = 'User' THEN u.FullName " +
		       "WHEN nt.AssigneeType = 'Stakeholder' THEN s.ContactPersonName " +
		       "ELSE NULL END as assignedToName " +
		       "FROM NodeTasks nt " +
		       "LEFT JOIN Users u ON nt.AssignedTo = u.RecCode AND nt.AssigneeType = 'User' " +
		       "LEFT JOIN Stakeholders s ON nt.AssignedTo = s.RecCode AND nt.AssigneeType = 'Stakeholder' " +
		       "WHERE nt.NodeId = :nodeId AND nt.ActiveFlag = :activeFlag " +
		       "ORDER BY nt.TaskOrder",
		       nativeQuery = true)
		List<NodeTasks> findByNodeRecCodeAndActiveFlagOrderByTaskOrder(@Param("nodeId") String nodeId, 
		                                                                @Param("activeFlag") Boolean activeFlag);

		// Find by assignee with assignee name
		@Query(value = "SELECT nt.*, " +
		       "CASE " +
		       "WHEN nt.AssigneeType = 'User' THEN u.FullName " +
		       "WHEN nt.AssigneeType = 'Stakeholder' THEN s.ContactPersonName " +
		       "ELSE NULL END as assignedToName " +
		       "FROM NodeTasks nt " +
		       "LEFT JOIN Users u ON nt.AssignedTo = u.RecCode AND nt.AssigneeType = 'User' " +
		       "LEFT JOIN Stakeholders s ON nt.AssignedTo = s.RecCode AND nt.AssigneeType = 'Stakeholder' " +
		       "WHERE nt.AssignedTo = :assignedToId " +
		       "AND nt.AssigneeType = :assigneeType " +
		       "AND nt.ActiveFlag = :activeFlag " +
		       "ORDER BY ?#{#pageable}",
		       countQuery = "SELECT COUNT(*) FROM NodeTasks nt " +
		       "WHERE nt.AssignedTo = :assignedToId " +
		       "AND nt.AssigneeType = :assigneeType " +
		       "AND nt.ActiveFlag = :activeFlag",
		       nativeQuery = true)
		Page<NodeTasks> findByAssignedToAndAssigneeTypeAndActiveFlag(@Param("assignedToId") String assignedToId, 
		                                                             @Param("assigneeType") String assigneeType, 
		                                                             @Param("activeFlag") Boolean activeFlag, 
		                                                             Pageable pageable);

    
    // Find by status
    Page<NodeTasks> findByStatusAndActiveFlag(String status, Boolean activeFlag, Pageable pageable);
    
    // Find by priority
    Page<NodeTasks> findByPriorityAndActiveFlag(String priority, Boolean activeFlag, Pageable pageable);
    
    // Find overdue tasks
    @Query("SELECT t FROM NodeTasks t WHERE t.dueDate < :currentDate " +
           "AND t.status NOT IN ('Completed', 'Cancelled') " +
           "AND t.activeFlag = :activeFlag")
    List<NodeTasks> findOverdueTasks(@Param("currentDate") LocalDate currentDate,
                                    @Param("activeFlag") Boolean activeFlag);
    
    // Find tasks for user
    @Query(value = "SELECT nt.*, " +
    	       "CASE " +
    	       "WHEN nt.AssigneeType = 'User' THEN u.FullName " +
    	       "WHEN nt.AssigneeType = 'Stakeholder' THEN s.ContactPersonName " +
    	       "ELSE NULL END as assignedToName " +
    	       "FROM NodeTasks nt " +
    	       "LEFT JOIN Users u ON nt.AssignedTo = u.RecCode AND nt.AssigneeType = 'User' " +
    	       "LEFT JOIN Stakeholders s ON nt.AssignedTo = s.RecCode AND nt.AssigneeType = 'Stakeholder' " +
    	       "WHERE nt.AssignedTo = :userId " +
    	       "AND nt.AssigneeType = 'User' " +
    	       "AND nt.Status NOT IN ('Completed', 'Cancelled') " +
    	       "AND nt.ActiveFlag = :activeFlag " +
    	       "ORDER BY FIELD(nt.Priority, 'Urgent', 'High', 'Medium', 'Low'), nt.DueDate ASC " +
    	       "LIMIT :limit OFFSET :offset",
    	       countQuery = "SELECT COUNT(*) FROM NodeTasks nt " +
    	       "WHERE nt.AssignedTo = :userId " +
    	       "AND nt.AssigneeType = 'User' " +
    	       "AND nt.Status NOT IN ('Completed', 'Cancelled') " +
    	       "AND nt.ActiveFlag = :activeFlag",
    	       nativeQuery = true)
    	Page<NodeTasks> findActiveTasksForUser(@Param("userId") String userId,
    	                                      @Param("activeFlag") Boolean activeFlag,
    	                                      Pageable pageable);
    
    // Find tasks by date range
    @Query("SELECT t FROM NodeTasks t WHERE " +
           "(t.startDate BETWEEN :startDate AND :endDate OR " +
           "t.dueDate BETWEEN :startDate AND :endDate) " +
           "AND t.activeFlag = :activeFlag")
    List<NodeTasks> findTasksInDateRange(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        @Param("activeFlag") Boolean activeFlag);
    
    // Update task status
    @Modifying
    @Query("UPDATE NodeTasks t SET t.status = :status, t.completedDate = :completedDate " +
           "WHERE t.recCode = :taskId")
    void updateTaskStatus(@Param("taskId") String taskId,
                         @Param("status") String status,
                         @Param("completedDate") LocalDate completedDate);
    
    // Count tasks by status for node
    @Query("SELECT t.status, COUNT(t) FROM NodeTasks t " +
           "WHERE t.node.recCode = :nodeId AND t.activeFlag = true " +
           "GROUP BY t.status")
    List<Object[]> countTasksByStatusForNode(@Param("nodeId") String nodeId);
    
    // Find tasks for dashboard
    @Query(value = "SELECT nt.*, " +
    	       "CASE " +
    	       "WHEN nt.AssigneeType = 'User' THEN u.FullName " +
    	       "WHEN nt.AssigneeType = 'Stakeholder' THEN s.ContactPersonName " +
    	       "ELSE NULL END as assignedToName " +
    	       "FROM NodeTasks nt " +
    	       "INNER JOIN TreeNodes pn ON nt.NodeId = pn.RecCode " +
    	       "LEFT JOIN Users u ON nt.AssignedTo = u.RecCode AND nt.AssigneeType = 'User' " +
    	       "LEFT JOIN Stakeholders s ON nt.AssignedTo = s.RecCode AND nt.AssigneeType = 'Stakeholder' " +
    	       "WHERE nt.AssignedTo = :userId " +
    	       "AND nt.AssigneeType = 'User' " +
    	       "AND nt.DueDate BETWEEN :startDate AND :endDate " +
    	       "AND nt.ActiveFlag = 1 " +
    	       "ORDER BY nt.DueDate, FIELD(nt.Priority, 'Urgent', 'High', 'Medium', 'Low')",
    	       nativeQuery = true)
    	List<NodeTasks> findUpcomingTasksForUser(@Param("userId") String userId,
    	                                        @Param("startDate") LocalDate startDate,
    	                                        @Param("endDate") LocalDate endDate);
    
}