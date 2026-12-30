package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.dependency.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface DependencyService {
    
    // Dependency CRUD
    NodeDependencyDTO createDependency(CreateDependencyRequest request);
    NodeDependencyDTO updateDependency(String dependencyId, NodeDependencyDTO dependencyDTO);
    NodeDependencyDTO getDependencyById(String dependencyId);
    void deleteDependency(String dependencyId);
    void deactivateDependency(String dependencyId);
    void reactivateDependency(String dependencyId);
    
    // Dependency Queries
    List<NodeDependencyDTO> getNodeDependencies(String nodeId);
    List<NodeDependencyDTO> getNodePrerequisites(String nodeId);
    List<NodeDependencyDTO> getActiveDependencies(String nodeId);
    List<NodeDependencyDTO> getDependenciesByType(String dependencyType);
    List<NodeDependencyDTO> getOverridableDependencies();
    List<NodeDependencyDTO> getOverriddenDependencies();
    Page<NodeDependencyDTO> searchDependencies(String searchTerm, Pageable pageable);
    
    // Dependency Chain Analysis
    DependencyChainDTO getDependencyChain(String nodeId);
    List<NodeDependencyDTO> getUpstreamDependencies(String nodeId);
    List<NodeDependencyDTO> getDownstreamDependencies(String nodeId);
    List<NodeDependencyDTO> getCriticalPath(String projectId);
    List<NodeDependencyDTO> getBlockingDependencies(String nodeId);
    Map<String, Object> getDependencyNetwork(String projectId);
    
    // Dependency Validation
    DependencyValidationDTO validateDependency(CreateDependencyRequest request);
    boolean hasCircularDependency(String dependentNodeId, String prerequisiteNodeId);
    boolean canCreateDependency(String dependentNodeId, String prerequisiteNodeId);
    List<String> findCircularDependencyPath(String nodeId);
    List<DependencyValidationDTO.ValidationIssue> validateDependencyChain(String nodeId);
    
    // Dependency Override
    NodeDependencyDTO overrideDependency(OverrideDependencyRequest request);
    void cancelOverride(String dependencyId);
    List<NodeDependencyDTO> getOverrideHistory(String nodeId);
    boolean canOverrideDependency(String dependencyId, String userId);
    
    // Dependency Impact Analysis
    Map<String, Object> getDependencyImpactAnalysis(String nodeId);
    List<String> getAffectedNodes(String nodeId);
    Map<String, Integer> calculateDependencyDepth(String projectId);
    List<NodeDependencyDTO> getUnmetDependencies(String nodeId);
    
    // Dependency Statistics
    Map<String, Object> getDependencyStatistics(String projectId);
    Map<String, Long> getDependencyCountByType(String projectId);
    Map<String, Object> getDependencyComplexityMetrics(String projectId);
    
    // Bulk Operations
    void createBulkDependencies(List<CreateDependencyRequest> requests);
    void deleteDependenciesForNode(String nodeId);
    void updateDependencyStrength(String dependencyId, String strength);
    
    // Utility Methods
    boolean isNodeBlocked(String nodeId);
    boolean canStartNode(String nodeId);
    List<String> getExecutionOrder(String projectId);
    Map<String, Object> getDependencySummaryForNode(String nodeId);
}