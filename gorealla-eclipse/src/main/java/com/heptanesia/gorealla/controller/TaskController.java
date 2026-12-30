package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.task.*;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.service.TaskService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);
    
    private final TaskService taskService;
    private final ApiResponseBuilder responseBuilder;
    
    public TaskController(TaskService taskService, ApiResponseBuilder responseBuilder) {
        this.taskService = taskService;
        this.responseBuilder = responseBuilder;
    }
    
    /**
     * Create new task
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeTaskDTO>> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Creating new task: {} for node: {}", 
                    request.getTaskName(), request.getNodeId());
        
        try {
            NodeTaskDTO task = taskService.createTask(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Task created successfully", task)
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Node not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating task: ", e);
            throw new ServerErrorException("Failed to create task");
        }
    }
    
    /**
     * Get task by ID
     */
    @GetMapping("/{taskId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeTaskDTO>> getTaskById(
            @PathVariable String taskId,
            HttpServletRequest request) {
        
        logger.info("Fetching task with ID: {}", taskId);
        
        try {
            NodeTaskDTO task = taskService.getTaskById(taskId);
            return ResponseEntity.ok(
                responseBuilder.success("Task retrieved successfully", task)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Task not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching task: ", e);
            throw new ServerErrorException("Failed to fetch task");
        }
    }
    
    /**
     * Update task
     */
    @PutMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<NodeTaskDTO>> updateTask(
            @PathVariable String taskId,
            @Valid @RequestBody NodeTaskDTO taskDTO,
            HttpServletRequest request) {
        
        logger.info("Updating task with ID: {}", taskId);
        
        try {
            NodeTaskDTO updatedTask = taskService.updateTask(taskId, taskDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Task updated successfully", updatedTask)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Task not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating task: ", e);
            throw new ServerErrorException("Failed to update task");
        }
    }
    
    /**
     * Delete task
     */
    @DeleteMapping("/{taskId}")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable String taskId,
            HttpServletRequest request) {
        
        logger.info("Deleting task with ID: {}", taskId);
        
        try {
            taskService.deleteTask(taskId);
            return ResponseEntity.ok(
                responseBuilder.success("Task deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Task not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot delete task: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting task: ", e);
            throw new ServerErrorException("Failed to delete task");
        }
    }
    
    /**
     * Get tasks by node
     */
    @GetMapping("/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTaskDTO>>> getNodeTasks(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching tasks for node: {}", nodeId);
        
        try {
            List<NodeTaskDTO> tasks = taskService.getNodeTasks(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Node tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node tasks: ", e);
            throw new ServerErrorException("Failed to fetch node tasks");
        }
    }
    
    /**
     * Get tasks for current user
     */
    @GetMapping("/my-tasks")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTaskDTO>>> getMyTasks(
            @PageableDefault(size = 20, sort = "dueDate", direction = Sort.Direction.ASC) Pageable pageable,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching tasks for user: {}", userId);
        
        try {
            Page<NodeTaskDTO> tasks = taskService.getUserTasks(userId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("User tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user tasks: ", e);
            throw new ServerErrorException("Failed to fetch user tasks");
        }
    }
    
    /**
     * Get tasks by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTaskDTO>>> getTasksByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching tasks with status: {}", status);
        
        try {
            Page<NodeTaskDTO> tasks = taskService.getTasksByStatus(status, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tasks by status: ", e);
            throw new ServerErrorException("Failed to fetch tasks");
        }
    }
    
    /**
     * Get tasks by priority
     */
    @GetMapping("/priority/{priority}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTaskDTO>>> getTasksByPriority(
            @PathVariable String priority,
            @PageableDefault(size = 20, sort = "dueDate", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching tasks with priority: {}", priority);
        
        try {
            Page<NodeTaskDTO> tasks = taskService.getTasksByPriority(priority, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tasks by priority: ", e);
            throw new ServerErrorException("Failed to fetch tasks");
        }
    }
    
    /**
     * Search tasks
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeTaskDTO>>> searchTasks(
            @RequestParam String query,
            @PageableDefault(size = 20, sort = "taskName", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching tasks with query: {}", query);
        
        try {
            Page<NodeTaskDTO> tasks = taskService.searchTasks(query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching tasks: ", e);
            throw new ServerErrorException("Failed to search tasks");
        }
    }
    
    /**
     * Update task status
     */
    @PutMapping("/{taskId}/status")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer', 'Contractor')")
    public ResponseEntity<ApiResponse<Void>> updateTaskStatus(
            @PathVariable String taskId,
            @Valid @RequestBody TaskStatusUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Updating status for task: {} to {}", taskId, request.getStatus());
        
        try {
            taskService.updateTaskStatus(taskId, request);
            return ResponseEntity.ok(
                responseBuilder.success("Task status updated successfully")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Task not found: {}", e.getMessage());
            throw e;
        } catch (BusinessException e) {
            logger.error("Cannot change status: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating task status: ", e);
            throw new ServerErrorException("Failed to update task status");
        }
    }
    
    /**
     * Assign task to user/stakeholder
     */
    @PutMapping("/{taskId}/assign")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer')")
    public ResponseEntity<ApiResponse<Void>> assignTask(
            @PathVariable String taskId,
            @Valid @RequestBody TaskAssignmentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Assigning task: {} to user: {}", 
                    taskId, request.getAssignedToId());
        
        try {
            taskService.assignTask(taskId, request);
            return ResponseEntity.ok(
                responseBuilder.success("Task assigned successfully")
                    .withPath(httpRequest.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Resource not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error assigning task: ", e);
            throw new ServerErrorException("Failed to assign task");
        }
    }
    
    /**
     * Update task progress
     */
    @PutMapping("/{taskId}/progress")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager', 'Engineer', 'Contractor')")
    public ResponseEntity<ApiResponse<Void>> updateTaskProgress(
            @PathVariable String taskId,
            @RequestParam @Min(0) @Max(100) Integer progress,
            HttpServletRequest request) {
        
        logger.info("Updating progress for task: {} to {}%", taskId, progress);
        
        try {
            taskService.updateTaskProgress(taskId, progress);
            return ResponseEntity.ok(
                responseBuilder.success("Task progress updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Task not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating task progress: ", e);
            throw new ServerErrorException("Failed to update task progress");
        }
    }
    
    /**
     * Get overdue tasks
     */
    @GetMapping("/overdue")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTaskDTO>>> getOverdueTasks(
            HttpServletRequest request) {
        
        logger.info("Fetching overdue tasks");
        
        try {
            List<NodeTaskDTO> tasks = taskService.getOverdueTasks();
            return ResponseEntity.ok(
                responseBuilder.success("Overdue tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overdue tasks: ", e);
            throw new ServerErrorException("Failed to fetch overdue tasks");
        }
    }
    
    /**
     * Get tasks due today
     */
    @GetMapping("/due-today")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTaskDTO>>> getTasksDueToday(
            HttpServletRequest request) {
        
        logger.info("Fetching tasks due today");
        
        try {
            List<NodeTaskDTO> tasks = taskService.getTasksDueToday();
            return ResponseEntity.ok(
                responseBuilder.success("Tasks due today retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tasks due today: ", e);
            throw new ServerErrorException("Failed to fetch tasks due today");
        }
    }
    
    /**
     * Get tasks due in next N days
     */
    @GetMapping("/due-soon")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTaskDTO>>> getTasksDueInDays(
            @RequestParam(defaultValue = "7") int days,
            HttpServletRequest request) {
        
        logger.info("Fetching tasks due in {} days", days);
        
        try {
            List<NodeTaskDTO> tasks = taskService.getTasksDueInDays(days);
            return ResponseEntity.ok(
                responseBuilder.success("Upcoming tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching upcoming tasks: ", e);
            throw new ServerErrorException("Failed to fetch upcoming tasks");
        }
    }
    
    /**
     * Get tasks in date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeTaskDTO>>> getTasksInDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching tasks between {} and {}", startDate, endDate);
        
        try {
            List<NodeTaskDTO> tasks = taskService.getTasksInDateRange(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching tasks in date range: ", e);
            throw new ServerErrorException("Failed to fetch tasks");
        }
    }
    
    /**
     * Get user task summary
     */
    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserTaskSummary(
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching task summary for user: {}", userId);
        
        try {
            Map<String, Object> summary = taskService.getUserTaskSummary(userId);
            return ResponseEntity.ok(
                responseBuilder.success("Task summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching task summary: ", e);
            throw new ServerErrorException("Failed to fetch task summary");
        }
    }
    
    /**
     * Get upcoming tasks for user
     */
    @GetMapping("/upcoming")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TaskSummaryDTO>>> getUpcomingTasksForUser(
            @RequestParam(defaultValue = "30") int days,
            Authentication authentication,
            HttpServletRequest request) {
        
        String userId = authentication.getName();
        logger.info("Fetching upcoming tasks for user: {} for {} days", userId, days);
        
        try {
            List<TaskSummaryDTO> tasks = taskService.getUpcomingTasksForUser(userId, days);
            return ResponseEntity.ok(
                responseBuilder.success("Upcoming tasks retrieved successfully", tasks)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching upcoming tasks: ", e);
            throw new ServerErrorException("Failed to fetch upcoming tasks");
        }
    }
    
    /**
     * Get task count by status for a node
     */
    @GetMapping("/node/{nodeId}/status-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getTaskCountByStatus(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching task count by status for node: {}", nodeId);
        
        try {
            Map<String, Long> counts = taskService.getTaskCountByStatus(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Task status counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching task counts: ", e);
            throw new ServerErrorException("Failed to fetch task counts");
        }
    }
    
    /**
     * Get task completion statistics for a project
     */
    @GetMapping("/project/{projectId}/completion-stats")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTaskCompletionStats(
            @PathVariable String projectId,
            HttpServletRequest request) {
        
        logger.info("Fetching task completion stats for project: {}", projectId);
        
        try {
            Map<String, Object> stats = taskService.getTaskCompletionStats(projectId);
            return ResponseEntity.ok(
                responseBuilder.success("Task completion statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching task stats: ", e);
            throw new ServerErrorException("Failed to fetch task statistics");
        }
    }
    
    /**
     * Check if task can be deleted
     */
    @GetMapping("/{taskId}/can-delete")
    @PreAuthorize("hasAnyRole('Admin', 'ProjectManager')")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> canDeleteTask(
            @PathVariable String taskId,
            HttpServletRequest request) {
        
        logger.info("Checking if task {} can be deleted", taskId);
        
        try {
            boolean canDelete = taskService.canDeleteTask(taskId);
            Map<String, Boolean> response = Map.of("canDelete", canDelete);
            return ResponseEntity.ok(
                responseBuilder.success("Delete check completed", response)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error checking task deletion: ", e);
            throw new ServerErrorException("Failed to check task deletion");
        }
    }
}