package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.task.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TaskService {
    
    // Task CRUD
    NodeTaskDTO createTask(CreateTaskRequest request);
    NodeTaskDTO updateTask(String taskId, NodeTaskDTO taskDTO);
    NodeTaskDTO getTaskById(String taskId);
    void deleteTask(String taskId);
    
    // Task Queries
    List<NodeTaskDTO> getNodeTasks(String nodeId);
    Page<NodeTaskDTO> getUserTasks(String userId, Pageable pageable);
    Page<NodeTaskDTO> getTasksByStatus(String status, Pageable pageable);
    Page<NodeTaskDTO> getTasksByPriority(String priority, Pageable pageable);
    Page<NodeTaskDTO> searchTasks(String searchTerm, Pageable pageable);
    
    // Task Management
    void updateTaskStatus(String taskId, TaskStatusUpdateRequest request);
    void assignTask(String taskId, TaskAssignmentRequest request);
    void updateTaskProgress(String taskId, Integer progress);
    
    // Due Date Management
    List<NodeTaskDTO> getOverdueTasks();
    List<NodeTaskDTO> getTasksDueToday();
    List<NodeTaskDTO> getTasksDueInDays(int days);
    List<NodeTaskDTO> getTasksInDateRange(LocalDate startDate, LocalDate endDate);
    
    // User Task Dashboard
    Map<String, Object> getUserTaskSummary(String userId);
    List<TaskSummaryDTO> getUpcomingTasksForUser(String userId, int days);
    
    // Task Analytics
    Map<String, Long> getTaskCountByStatus(String nodeId);
    Map<String, Object> getTaskCompletionStats(String projectId);
    
    // Task Validation
    boolean canDeleteTask(String taskId);
    boolean canChangeTaskStatus(String taskId, String newStatus);
}