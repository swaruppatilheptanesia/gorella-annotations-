package com.heptanesia.gorealla.controller;

import com.heptanesia.gorealla.dto.node.NodeUpdateLogDTO;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogSearchRequest;
import com.heptanesia.gorealla.dto.node.NodeUpdateLogStatsDTO;
import com.heptanesia.gorealla.dto.node.NodeActivityTimelineDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.ResourceNotFoundException;
import com.heptanesia.gorealla.exception.ServerErrorException;
import com.heptanesia.gorealla.service.NodeUpdateLogService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/node-updates")
public class NodeUpdateLogController {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeUpdateLogController.class);
    
    private final NodeUpdateLogService nodeUpdateLogService;
    private final ApiResponseBuilder responseBuilder;
    
    public NodeUpdateLogController(NodeUpdateLogService nodeUpdateLogService,
                                   ApiResponseBuilder responseBuilder) {
        this.nodeUpdateLogService = nodeUpdateLogService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== BASIC RETRIEVAL ENDPOINTS =====
    
    /**
     * Get update log by ID
     */
    @GetMapping("/{logId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeUpdateLogDTO>> getUpdateLogById(
            @PathVariable String logId,
            HttpServletRequest request) {
        
        logger.info("Fetching update log with ID: {}", logId);
        
        try {
            NodeUpdateLogDTO log = nodeUpdateLogService.getUpdateLogById(logId);
            return ResponseEntity.ok(
                responseBuilder.success("Update log retrieved successfully", log)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Update log not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching update log: ", e);
            throw new ServerErrorException("Failed to fetch update log");
        }
    }
    
    /**
     * Get all updates for a node
     */
    @GetMapping("/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesByNode(
            @PathVariable String nodeId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates for node: {}", nodeId);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getUpdatesByNode(nodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Node updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node updates: ", e);
            throw new ServerErrorException("Failed to fetch node updates");
        }
    }
    
    /**
     * Get updates for a specific entity
     */
    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesByEntity(
            @PathVariable String entityType,
            @PathVariable String entityId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates for entity type: {}, ID: {}", entityType, entityId);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getUpdatesByEntity(entityType, entityId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Entity updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching entity updates: ", e);
            throw new ServerErrorException("Failed to fetch entity updates");
        }
    }
    
    /**
     * Get updates by entity type for a node
     */
    @GetMapping("/node/{nodeId}/entity-type/{entityType}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesByNodeAndEntityType(
            @PathVariable String nodeId,
            @PathVariable String entityType,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates for node: {} and entity type: {}", nodeId, entityType);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService
                    .getUpdatesByNodeAndEntityType(nodeId, entityType, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching updates: ", e);
            throw new ServerErrorException("Failed to fetch updates");
        }
    }
    
    // ===== SEARCH ENDPOINTS =====
    
    /**
     * Advanced search with multiple filters
     */
    @PostMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> searchUpdateLogs(
            @Valid @RequestBody NodeUpdateLogSearchRequest searchRequest,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching update logs with filters");
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.searchUpdateLogs(searchRequest, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching update logs: ", e);
            throw new ServerErrorException("Failed to search update logs");
        }
    }
    
    /**
     * Search by description/content
     */
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> searchByDescription(
            @RequestParam String query,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Searching updates by description: {}", query);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.searchByDescription(query, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Search results retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error searching by description: ", e);
            throw new ServerErrorException("Failed to search updates");
        }
    }
    
    // ===== MAJOR UPDATES ENDPOINTS =====
    
    /**
     * Get major updates for a node
     */
    @GetMapping("/node/{nodeId}/major")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getMajorUpdatesByNode(
            @PathVariable String nodeId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching major updates for node: {}", nodeId);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getMajorUpdatesByNode(nodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Major updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching major updates: ", e);
            throw new ServerErrorException("Failed to fetch major updates");
        }
    }
    
    /**
     * Get all major updates
     */
    @GetMapping("/major")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getAllMajorUpdates(
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching all major updates");
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getAllMajorUpdates(pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Major updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching major updates: ", e);
            throw new ServerErrorException("Failed to fetch major updates");
        }
    }
    
    /**
     * Get recent major updates
     */
    @GetMapping("/major/recent")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getRecentMajorUpdates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            HttpServletRequest request) {
        
        logger.info("Fetching recent major updates after: {}", afterDate);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getRecentMajorUpdates(afterDate);
            return ResponseEntity.ok(
                responseBuilder.success("Recent major updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent major updates: ", e);
            throw new ServerErrorException("Failed to fetch recent major updates");
        }
    }
    
    // ===== TYPE-SPECIFIC ENDPOINTS =====
    
    /**
     * Get status changes for a node
     */
    @GetMapping("/node/{nodeId}/status-changes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getStatusChanges(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching status changes for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getStatusChanges(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Status changes retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching status changes: ", e);
            throw new ServerErrorException("Failed to fetch status changes");
        }
    }
    
    /**
     * Get progress updates for a node
     */
    @GetMapping("/node/{nodeId}/progress-updates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getProgressUpdates(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching progress updates for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getProgressUpdates(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Progress updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching progress updates: ", e);
            throw new ServerErrorException("Failed to fetch progress updates");
        }
    }
    
    /**
     * Get assignment changes for a node
     */
    @GetMapping("/node/{nodeId}/assignment-changes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getAssignmentChanges(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching assignment changes for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getAssignmentChanges(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Assignment changes retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching assignment changes: ", e);
            throw new ServerErrorException("Failed to fetch assignment changes");
        }
    }
    
    /**
     * Get task updates for a node
     */
    @GetMapping("/node/{nodeId}/task-updates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getTaskUpdates(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching task updates for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getTaskUpdates(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Task updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching task updates: ", e);
            throw new ServerErrorException("Failed to fetch task updates");
        }
    }
    
    /**
     * Get note updates for a node
     */
    @GetMapping("/node/{nodeId}/note-updates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getNoteUpdates(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching note updates for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getNoteUpdates(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Note updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching note updates: ", e);
            throw new ServerErrorException("Failed to fetch note updates");
        }
    }
    
    /**
     * Get gallery updates for a node
     */
    @GetMapping("/node/{nodeId}/gallery-updates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getGalleryUpdates(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching gallery updates for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getGalleryUpdates(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Gallery updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching gallery updates: ", e);
            throw new ServerErrorException("Failed to fetch gallery updates");
        }
    }
    
    /**
     * Get chat updates for a node
     */
    @GetMapping("/node/{nodeId}/chat-updates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getChatUpdates(
            @PathVariable String nodeId,
            HttpServletRequest request) {
        
        logger.info("Fetching chat updates for node: {}", nodeId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getChatUpdates(nodeId);
            return ResponseEntity.ok(
                responseBuilder.success("Chat updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching chat updates: ", e);
            throw new ServerErrorException("Failed to fetch chat updates");
        }
    }
    
    // ===== BATCH AND DATE RANGE ENDPOINTS =====
    
    /**
     * Get updates by batch ID
     */
    @GetMapping("/batch/{batchId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getUpdatesByBatch(
            @PathVariable String batchId,
            HttpServletRequest request) {
        
        logger.info("Fetching updates for batch: {}", batchId);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getUpdatesByBatch(batchId);
            return ResponseEntity.ok(
                responseBuilder.success("Batch updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching batch updates: ", e);
            throw new ServerErrorException("Failed to fetch batch updates");
        }
    }
    
    /**
     * Get updates in date range
     */
    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesInDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates between {} and {}", startDate, endDate);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService
                    .getUpdatesInDateRange(startDate, endDate, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Updates in date range retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching updates in date range: ", e);
            throw new ServerErrorException("Failed to fetch updates in date range");
        }
    }
    
    /**
     * Get updates for multiple nodes
     */
    @PostMapping("/nodes/multiple")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesForNodes(
            @RequestBody List<String> nodeIds,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates for {} nodes", nodeIds.size());
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getUpdatesForNodes(nodeIds, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Updates for multiple nodes retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching updates for multiple nodes: ", e);
            throw new ServerErrorException("Failed to fetch updates for multiple nodes");
        }
    }
    
    // ===== USER ACTIVITY ENDPOINTS =====
    
    /**
     * Get updates by user
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getUpdatesByUser(
            @PathVariable String userId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching updates by user: {}", userId);
        
        try {
            Page<NodeUpdateLogDTO> updates = nodeUpdateLogService.getUpdatesByUser(userId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("User updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching user updates: ", e);
            throw new ServerErrorException("Failed to fetch user updates");
        }
    }
    
    /**
     * Get recent updates by user
     */
    @GetMapping("/user/{userId}/recent")
    @PreAuthorize("hasRole('Admin') or #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<List<NodeUpdateLogDTO>>> getRecentUpdatesByUser(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            HttpServletRequest request) {
        
        logger.info("Fetching recent updates by user: {} after {}", userId, afterDate);
        
        try {
            List<NodeUpdateLogDTO> updates = nodeUpdateLogService.getRecentUpdatesByUser(userId, afterDate);
            return ResponseEntity.ok(
                responseBuilder.success("Recent user updates retrieved successfully", updates)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching recent user updates: ", e);
            throw new ServerErrorException("Failed to fetch recent user updates");
        }
    }
    
    // ===== TIMELINE ENDPOINTS =====
    
    /**
     * Get complete timeline for a node
     */
    @GetMapping("/node/{nodeId}/timeline")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getNodeTimeline(
            @PathVariable String nodeId,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching timeline for node: {}", nodeId);
        
        try {
            Page<NodeUpdateLogDTO> timeline = nodeUpdateLogService.getNodeTimeline(nodeId, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Node timeline retrieved successfully", timeline)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node timeline: ", e);
            throw new ServerErrorException("Failed to fetch node timeline");
        }
    }
    
    /**
     * Get filtered timeline for a node
     */
    @GetMapping("/node/{nodeId}/timeline/filtered")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<NodeUpdateLogDTO>>> getFilteredNodeTimeline(
            @PathVariable String nodeId,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Boolean isMajorUpdate,
            @PageableDefault(size = 50, sort = "insertDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest request) {
        
        logger.info("Fetching filtered timeline for node: {}", nodeId);
        
        try {
            Page<NodeUpdateLogDTO> timeline = nodeUpdateLogService
                    .getFilteredNodeTimeline(nodeId, entityType, isMajorUpdate, pageable);
            return ResponseEntity.ok(
                responseBuilder.success("Filtered timeline retrieved successfully", timeline)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching filtered timeline: ", e);
            throw new ServerErrorException("Failed to fetch filtered timeline");
        }
    }
    
    /**
     * Get activity timeline grouped by date
     */
    @GetMapping("/node/{nodeId}/activity-timeline")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeActivityTimelineDTO>>> getActivityTimeline(
            @PathVariable String nodeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching activity timeline for node: {}", nodeId);
        
        try {
            List<NodeActivityTimelineDTO> timeline = nodeUpdateLogService
                    .getActivityTimeline(nodeId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Activity timeline retrieved successfully", timeline)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activity timeline: ", e);
            throw new ServerErrorException("Failed to fetch activity timeline");
        }
    }
    
    /**
     * Get project activity timeline
     */
    @GetMapping("/project/{projectId}/activity-timeline")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<NodeActivityTimelineDTO>>> getProjectActivityTimeline(
            @PathVariable String projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching activity timeline for project: {}", projectId);
        
        try {
            List<NodeActivityTimelineDTO> timeline = nodeUpdateLogService
                    .getProjectActivityTimeline(projectId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Project activity timeline retrieved successfully", timeline)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project activity timeline: ", e);
            throw new ServerErrorException("Failed to fetch project activity timeline");
        }
    }
    
    /**
     * Get recent activity summary for multiple nodes
     */
    @PostMapping("/nodes/activity-summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Map<String, Object>>>> getRecentActivitySummary(
            @RequestBody List<String> nodeIds,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            HttpServletRequest request) {
        
        logger.info("Fetching activity summary for {} nodes", nodeIds.size());
        
        try {
            Map<String, Map<String, Object>> summary = nodeUpdateLogService
                    .getRecentActivitySummary(nodeIds, afterDate);
            return ResponseEntity.ok(
                responseBuilder.success("Activity summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching activity summary: ", e);
            throw new ServerErrorException("Failed to fetch activity summary");
        }
    }
    
    // ===== STATISTICS ENDPOINTS =====
    
    /**
     * Get overall statistics
     */
    @GetMapping("/statistics/overall")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeUpdateLogStatsDTO>> getOverallStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching overall statistics");
        
        try {
            NodeUpdateLogStatsDTO stats = nodeUpdateLogService.getOverallStatistics(startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Overall statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching overall statistics: ", e);
            throw new ServerErrorException("Failed to fetch overall statistics");
        }
    }
    
    /**
     * Get node statistics
     */
    @GetMapping("/statistics/node/{nodeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeUpdateLogStatsDTO>> getNodeStatistics(
            @PathVariable String nodeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching statistics for node: {}", nodeId);
        
        try {
            NodeUpdateLogStatsDTO stats = nodeUpdateLogService.getNodeStatistics(nodeId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Node statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching node statistics: ", e);
            throw new ServerErrorException("Failed to fetch node statistics");
        }
    }
    
    /**
     * Get project statistics
     */
    @GetMapping("/statistics/project/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<NodeUpdateLogStatsDTO>> getProjectStatistics(
            @PathVariable String projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletRequest request) {
        
        logger.info("Fetching statistics for project: {}", projectId);
        
        try {
            NodeUpdateLogStatsDTO stats = nodeUpdateLogService.getProjectStatistics(projectId, startDate, endDate);
            return ResponseEntity.ok(
                responseBuilder.success("Project statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching project statistics: ", e);
            throw new ServerErrorException("Failed to fetch project statistics");
        }
    }
    
    /**
     * Get update counts by entity type
     */
    @GetMapping("/statistics/counts/entity-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUpdateCountsByEntityType(
            HttpServletRequest request) {
        
        logger.info("Fetching update counts by entity type");
        
        try {
            Map<String, Long> counts = nodeUpdateLogService.getUpdateCountsByEntityType();
            return ResponseEntity.ok(
                responseBuilder.success("Entity type counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching entity type counts: ", e);
            throw new ServerErrorException("Failed to fetch entity type counts");
        }
    }
    
    /**
     * Get update counts by update type
     */
    @GetMapping("/statistics/counts/update-type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUpdateCountsByUpdateType(
            HttpServletRequest request) {
        
        logger.info("Fetching update counts by update type");
        
        try {
            Map<String, Long> counts = nodeUpdateLogService.getUpdateCountsByUpdateType();
            return ResponseEntity.ok(
                responseBuilder.success("Update type counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching update type counts: ", e);
            throw new ServerErrorException("Failed to fetch update type counts");
        }
    }
    
    /**
     * Get daily update statistics
     */
    @GetMapping("/statistics/daily")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getDailyUpdateStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            HttpServletRequest request) {
        
        logger.info("Fetching daily update statistics from: {}", startDate);
        
        try {
            Map<String, Long> stats = nodeUpdateLogService.getDailyUpdateStatistics(startDate);
            return ResponseEntity.ok(
                responseBuilder.success("Daily statistics retrieved successfully", stats)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching daily statistics: ", e);
            throw new ServerErrorException("Failed to fetch daily statistics");
        }
    }
    
    /**
     * Get most active users
     */
    @GetMapping("/statistics/active-users")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getMostActiveUsers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching most active users since: {}", afterDate);
        
        try {
            Map<String, Long> activeUsers = nodeUpdateLogService.getMostActiveUsers(afterDate, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Active users retrieved successfully", activeUsers)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching active users: ", e);
            throw new ServerErrorException("Failed to fetch active users");
        }
    }
    
    /**
     * Get busiest nodes
     */
    @GetMapping("/statistics/busiest-nodes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getBusiestNodes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching busiest nodes since: {}", afterDate);
        
        try {
            Map<String, Long> busiestNodes = nodeUpdateLogService.getBusiestNodes(afterDate, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Busiest nodes retrieved successfully", busiestNodes)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching busiest nodes: ", e);
            throw new ServerErrorException("Failed to fetch busiest nodes");
        }
    }
    
    /**
     * Get update frequency by hour of day
     */
    @GetMapping("/statistics/frequency-by-hour")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<Integer, Long>>> getUpdateFrequencyByHour(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            HttpServletRequest request) {
        
        logger.info("Fetching update frequency by hour since: {}", afterDate);
        
        try {
            Map<Integer, Long> frequency = nodeUpdateLogService.getUpdateFrequencyByHour(afterDate);
            return ResponseEntity.ok(
                responseBuilder.success("Frequency by hour retrieved successfully", frequency)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching frequency by hour: ", e);
            throw new ServerErrorException("Failed to fetch frequency by hour");
        }
    }
    
    /**
     * Get entities with most updates
     */
    @GetMapping("/statistics/top-entities")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getEntitiesWithMostUpdates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime afterDate,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {
        
        logger.info("Fetching entities with most updates since: {}", afterDate);
        
        try {
            List<Map<String, Object>> entities = nodeUpdateLogService.getEntitiesWithMostUpdates(afterDate, limit);
            return ResponseEntity.ok(
                responseBuilder.success("Top entities retrieved successfully", entities)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching top entities: ", e);
            throw new ServerErrorException("Failed to fetch top entities");
        }
    }
}
