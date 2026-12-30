package com.heptanesia.gorealla.controller.sales;

import com.heptanesia.gorealla.dto.sales.ChecklistQuestionsDTO;
import com.heptanesia.gorealla.dto.ApiResponse;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.sales.ChecklistQuestionsService;
import com.heptanesia.gorealla.util.ApiResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales/checklist-questions")
public class ChecklistQuestionsController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChecklistQuestionsController.class);
    
    private final ChecklistQuestionsService checklistQuestionsService;
    private final ApiResponseBuilder responseBuilder;
    
    public ChecklistQuestionsController(ChecklistQuestionsService checklistQuestionsService, 
                                       ApiResponseBuilder responseBuilder) {
        this.checklistQuestionsService = checklistQuestionsService;
        this.responseBuilder = responseBuilder;
    }
    
    // ===== CRUD OPERATIONS =====
    
    /**
     * Create checklist question
     * Authorization: Admin, Head, Supervisor
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<ChecklistQuestionsDTO>> createQuestion(
            @Valid @RequestBody ChecklistQuestionsDTO checklistQuestionsDTO,
            HttpServletRequest request) {
        
        logger.info("Creating new checklist question");
        
        try {
            ChecklistQuestionsDTO createdQuestion = checklistQuestionsService.createChecklistQuestion(checklistQuestionsDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                responseBuilder.success("Checklist question created successfully", createdQuestion)
                    .withPath(request.getRequestURI())
            );
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error creating question: ", e);
            throw new ServerErrorException("Failed to create checklist question");
        }
    }
    
    /**
     * Update checklist question
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<ChecklistQuestionsDTO>> updateQuestion(
            @PathVariable String recCode,
            @Valid @RequestBody ChecklistQuestionsDTO checklistQuestionsDTO,
            HttpServletRequest request) {
        
        logger.info("Updating checklist question: {}", recCode);
        
        try {
            ChecklistQuestionsDTO updatedQuestion = checklistQuestionsService.updateChecklistQuestion(recCode, checklistQuestionsDTO);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist question updated successfully", updatedQuestion)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Question not found: {}", e.getMessage());
            throw e;
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating question: ", e);
            throw new ServerErrorException("Failed to update checklist question");
        }
    }
    
    /**
     * Get question by ID
     * Authorization: All roles
     */
    @GetMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<ChecklistQuestionsDTO>> getQuestionById(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Fetching checklist question with ID: {}", recCode);
        
        try {
            ChecklistQuestionsDTO question = checklistQuestionsService.getChecklistQuestionById(recCode);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist question retrieved successfully", question)
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Question not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching question: ", e);
            throw new ServerErrorException("Failed to retrieve checklist question");
        }
    }
    
    /**
     * Delete question (soft delete)
     * Authorization: Admin, Head, Supervisor
     */
    @DeleteMapping("/{recCode}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @PathVariable String recCode,
            HttpServletRequest request) {
        
        logger.info("Deleting checklist question: {}", recCode);
        
        try {
            String userId = getCurrentUserId();
            checklistQuestionsService.deleteChecklistQuestion(recCode, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Checklist question deleted successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Question not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error deleting question: ", e);
            throw new ServerErrorException("Failed to delete checklist question");
        }
    }
    
    // ===== TEMPLATE-BASED QUERIES =====
    
    /**
     * Get questions by template
     * Authorization: All roles
     */
    @GetMapping("/template/{templateId}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getQuestionsByTemplate(
            @PathVariable String templateId,
            HttpServletRequest request) {
        
        logger.info("Fetching questions for template: {}", templateId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getQuestionsByTemplate(templateId);
            return ResponseEntity.ok(
                responseBuilder.success("Questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching questions by template: ", e);
            throw new ServerErrorException("Failed to retrieve questions by template");
        }
    }
    
    // ===== EVENT-BASED QUERIES =====
    
    /**
     * Get questions by event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getQuestionsByEvent(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching questions for event: {}", eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getQuestionsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching questions by event: ", e);
            throw new ServerErrorException("Failed to retrieve questions by event");
        }
    }
    
    /**
     * Get required questions by event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/required")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getRequiredQuestions(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching required questions for event: {}", eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getRequiredQuestionsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Required questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching required questions: ", e);
            throw new ServerErrorException("Failed to retrieve required questions");
        }
    }
    
    /**
     * Get questions by type
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/type/{questionType}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getQuestionsByType(
            @PathVariable String eventId,
            @PathVariable String questionType,
            HttpServletRequest request) {
        
        logger.info("Fetching questions of type {} for event: {}", questionType, eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getQuestionsByEventAndType(eventId, questionType);
            return ResponseEntity.ok(
                responseBuilder.success("Questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching questions by type: ", e);
            throw new ServerErrorException("Failed to retrieve questions by type");
        }
    }
    
    /**
     * Get questions by category
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/category/{questionCategory}")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getQuestionsByCategory(
            @PathVariable String eventId,
            @PathVariable String questionCategory,
            HttpServletRequest request) {
        
        logger.info("Fetching questions of category {} for event: {}", questionCategory, eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getQuestionsByEventAndCategory(eventId, questionCategory);
            return ResponseEntity.ok(
                responseBuilder.success("Questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching questions by category: ", e);
            throw new ServerErrorException("Failed to retrieve questions by category");
        }
    }
    
    /**
     * Get AI analyzed questions
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/ai-analyzed")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getAIAnalyzedQuestions(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching AI analyzed questions for event: {}", eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getAIAnalyzedQuestionsByEvent(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("AI analyzed questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching AI analyzed questions: ", e);
            throw new ServerErrorException("Failed to retrieve AI analyzed questions");
        }
    }
    
    /**
     * Get high weighted questions
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/high-weighted")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getHighWeightedQuestions(
            @PathVariable String eventId,
            @RequestParam(defaultValue = "0.8") BigDecimal minWeight,
            HttpServletRequest request) {
        
        logger.info("Fetching high weighted questions for event {} (minWeight: {})", eventId, minWeight);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getHighWeightedQuestions(eventId, minWeight);
            return ResponseEntity.ok(
                responseBuilder.success("High weighted questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching high weighted questions: ", e);
            throw new ServerErrorException("Failed to retrieve high weighted questions");
        }
    }
    
    /**
     * Get distinct categories for event
     * Authorization: All roles
     */
    @GetMapping("/event/{eventId}/categories/distinct")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor', 'Team', 'ExternalPerson')")
    public ResponseEntity<ApiResponse<List<String>>> getDistinctCategories(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching distinct categories for event: {}", eventId);
        
        try {
            List<String> categories = checklistQuestionsService.getDistinctCategories(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Categories retrieved successfully", categories)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching distinct categories: ", e);
            throw new ServerErrorException("Failed to retrieve distinct categories");
        }
    }
    
    /**
     * Get questions modified after event start
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/modified-after-start")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<ChecklistQuestionsDTO>>> getModifiedAfterStart(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching questions modified after start for event: {}", eventId);
        
        try {
            List<ChecklistQuestionsDTO> questions = checklistQuestionsService.getQuestionsModifiedAfterEventStart(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Modified questions retrieved successfully", questions)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching modified questions: ", e);
            throw new ServerErrorException("Failed to retrieve modified questions");
        }
    }
    
    // ===== UPDATE OPERATIONS =====
    
    /**
     * Update display order
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/display-order")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateDisplayOrder(
            @PathVariable String recCode,
            @RequestParam Integer displayOrder,
            HttpServletRequest request) {
        
        logger.info("Updating display order for question {} to {}", recCode, displayOrder);
        
        try {
            String userId = getCurrentUserId();
            checklistQuestionsService.updateDisplayOrder(recCode, displayOrder, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Display order updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Question not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating display order: ", e);
            throw new ServerErrorException("Failed to update display order");
        }
    }
    
    /**
     * Update question weight
     * Authorization: Admin, Head, Supervisor
     */
    @PutMapping("/{recCode}/weight")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Void>> updateWeight(
            @PathVariable String recCode,
            @RequestParam BigDecimal weight,
            HttpServletRequest request) {
        
        logger.info("Updating weight for question {} to {}", recCode, weight);
        
        try {
            String userId = getCurrentUserId();
            checklistQuestionsService.updateQuestionWeight(recCode, weight, userId);
            return ResponseEntity.ok(
                responseBuilder.success("Question weight updated successfully")
                    .withPath(request.getRequestURI())
            );
        } catch (ResourceNotFoundException e) {
            logger.error("Question not found: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error updating weight: ", e);
            throw new ServerErrorException("Failed to update question weight");
        }
    }
    
    // ===== STATISTICS =====
    
    /**
     * Get question statistics summary
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/summary")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<Object[]>> getQuestionSummary(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching question summary for event: {}", eventId);
        
        try {
            Object[] summary = checklistQuestionsService.getQuestionSummary(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Question summary retrieved successfully", summary)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching question summary: ", e);
            throw new ServerErrorException("Failed to retrieve question summary");
        }
    }
    
    /**
     * Get question count by type
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/by-type")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByType(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching question count by type for event: {}", eventId);
        
        try {
            List<Object[]> counts = checklistQuestionsService.getCountByQuestionType(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Question counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching question count by type: ", e);
            throw new ServerErrorException("Failed to retrieve question count by type");
        }
    }
    
    /**
     * Get question count by category
     * Authorization: Admin, Head, Supervisor
     */
    @GetMapping("/event/{eventId}/statistics/by-category")
    @PreAuthorize("hasAnyRole('Admin', 'Head', 'Supervisor')")
    public ResponseEntity<ApiResponse<List<Object[]>>> getCountByCategory(
            @PathVariable String eventId,
            HttpServletRequest request) {
        
        logger.info("Fetching question count by category for event: {}", eventId);
        
        try {
            List<Object[]> counts = checklistQuestionsService.getCountByCategory(eventId);
            return ResponseEntity.ok(
                responseBuilder.success("Question counts retrieved successfully", counts)
                    .withPath(request.getRequestURI())
            );
        } catch (Exception e) {
            logger.error("Error fetching question count by category: ", e);
            throw new ServerErrorException("Failed to retrieve question count by category");
        }
    }
    
    // ===== HELPER METHODS =====
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
                CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
            }
            return "SYSTEM";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "SYSTEM";
        }
    }
}