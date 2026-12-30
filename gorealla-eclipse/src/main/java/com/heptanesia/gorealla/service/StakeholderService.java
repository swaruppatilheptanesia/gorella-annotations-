package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.stakeholder.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StakeholderService {
	public List<NodeAssignmentDTO> getAssignmentsWithInheritance(String nodeId);
	
	// Add these method declarations to StakeholderService interface
	List<String> getAssignmentConflicts(String nodeId, String stakeholderId, String assignmentType);
	void rateStakeholder(String stakeholderId, BigDecimal rating, String comments);
    
    // Stakeholder CRUD
    StakeholderDTO createStakeholder(StakeholderDTO stakeholderDTO);
    StakeholderDTO updateStakeholder(String stakeholderId, StakeholderDTO stakeholderDTO);
    StakeholderDTO getStakeholderById(String stakeholderId);
    void deleteStakeholder(String stakeholderId);
    
    // Stakeholder Queries
    Page<StakeholderDTO> getAllStakeholders(Pageable pageable);
    Page<StakeholderDTO> getStakeholdersByType(String stakeholderType, Pageable pageable);
    Page<StakeholderDTO> getStakeholdersBySpecialization(String specialization, Pageable pageable);
    Page<StakeholderDTO> searchStakeholders(String searchTerm, Pageable pageable);
    List<StakeholderDTO> getPreferredStakeholders();
    List<StakeholderDTO> getStakeholdersByRatingRange(BigDecimal minRating, BigDecimal maxRating);
    Page<StakeholderDTO> getStakeholdersByTypeAndSpecialization(String type, String specialization, Pageable pageable);
    List<StakeholderDTO> getTopRatedStakeholdersByType(String type, int limit);
    
    // Node Assignment Management
    NodeAssignmentDTO createAssignment(CreateAssignmentRequest request);
    NodeAssignmentDTO updateAssignment(String assignmentId, NodeAssignmentDTO assignmentDTO);
    NodeAssignmentDTO getAssignmentById(String assignmentId);
    void deleteAssignment(String assignmentId);
    void endAssignment(String assignmentId, LocalDate endDate);
    
    // Assignment Queries
    List<NodeAssignmentDTO> getNodeAssignments(String nodeId);
    List<NodeAssignmentDTO> getStakeholderAssignments(String stakeholderId);
    List<NodeAssignmentDTO> getActiveAssignmentsForNode(String nodeId);
    List<NodeAssignmentDTO> getActiveAssignmentsForStakeholder(String stakeholderId);
    List<NodeAssignmentDTO> getAssignmentsByType(String assignmentType);
    List<NodeAssignmentDTO> getAssignmentsInDateRange(LocalDate startDate, LocalDate endDate);
    List<NodeAssignmentDTO> getCurrentAssignmentsForNode(String nodeId);
    List<NodeAssignmentDTO> getCurrentAssignmentsForStakeholder(String stakeholderId);
    
    // Assignment Validation
    boolean isStakeholderAssignedToNode(String nodeId, String stakeholderId);
    boolean canAssignStakeholder(String nodeId, String stakeholderId, String assignmentType);
    List<String> validateAssignment(CreateAssignmentRequest request);
    
    // Performance and Analytics
    StakeholderPerformanceDTO getStakeholderPerformance(String stakeholderId);
    Map<String, Object> getStakeholderStatistics(String stakeholderId);
    List<StakeholderPerformanceDTO> getTopPerformers(int limit);
    Map<String, Object> getAssignmentSummaryForProject(String projectId);
    BigDecimal getTotalContractValueForStakeholder(String stakeholderId);
    
    // Rating Management
    void updateStakeholderRating(String stakeholderId, BigDecimal rating);
    BigDecimal calculateAverageRating(String stakeholderId);
    
    // Preference Management
    void markAsPreferred(String stakeholderId);
    void unmarkAsPreferred(String stakeholderId);
    
    // Utility Methods
    boolean isEmailAvailable(String email);
    boolean isPhoneAvailable(String phone);
    List<String> getAvailableSpecializations();
    List<String> getStakeholderTypes();
    Map<String, Long> getStakeholderCountByType();
	List<StakeholderDTO> searchStakeholders(String searchTerm);
	List<StakeholderDTO> getStakeholdersByType(String stakeholderType);
	List<StakeholderDTO> getTopRatedStakeholders(int limit);
}