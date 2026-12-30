package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.dependency.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.service.DependencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DependencyServiceImpl implements DependencyService {
    
    private static final Logger logger = LoggerFactory.getLogger(DependencyServiceImpl.class);
    
    @Autowired
    private NodeDependenciesRepository nodeDependenciesRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Dependency CRUD
    @Override
    public NodeDependencyDTO createDependency(CreateDependencyRequest request) {
        logger.info("Creating dependency between {} and {}", 
                request.getDependentNodeId(), request.getPrerequisiteNodeId());
        
        // Validate the dependency
        DependencyValidationDTO validation = validateDependency(request);
        if (!validation.getIsValid()) {
            String errors = validation.getIssues().stream()
                    .map(DependencyValidationDTO.ValidationIssue::getMessage)
                    .collect(Collectors.joining(", "));
            throw new ValidationException("Invalid dependency: " + errors);
        }
        
        // Check if dependency already exists
        Optional<NodeDependencies> existing = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndPrerequisiteNodeRecCodeAndDependencyTypeAndActiveFlag(
                        request.getDependentNodeId(), 
                        request.getPrerequisiteNodeId(),
                        request.getDependencyType(), 
                        true);
        
        if (existing.isPresent()) {
            throw new DuplicateResourceException("NodeDependency", "nodes", 
                    request.getDependentNodeId() + "-" + request.getPrerequisiteNodeId());
        }
        
        // Get nodes
        TreeNodes dependentNode = getNodeById(request.getDependentNodeId());
        TreeNodes prerequisiteNode = getNodeById(request.getPrerequisiteNodeId());
        
        // Create dependency
        NodeDependencies dependency = new NodeDependencies();
        dependency.setDependentNode(dependentNode);
        dependency.setPrerequisiteNode(prerequisiteNode);
        dependency.setDependencyType(request.getDependencyType());
        dependency.setLagDays(request.getLagDays() != null ? request.getLagDays() : 0);
        dependency.setDependencyStrength(request.getDependencyStrength() != null ? 
                request.getDependencyStrength() : "Hard");
        dependency.setIsActive(true);
        dependency.setCreatedReason(request.getCreatedReason());
        dependency.setCanOverride(request.getCanOverride() != null ? 
                request.getCanOverride() : false);
        
        NodeDependencies savedDependency = nodeDependenciesRepository.save(dependency);
        return mapEntityToDto(savedDependency);
    }
    
    @Override
    public NodeDependencyDTO updateDependency(String dependencyId, NodeDependencyDTO dependencyDTO) {
        logger.info("Updating dependency: {}", dependencyId);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        
        // Update allowed fields
        if (dependencyDTO.getDependencyType() != null) {
            dependency.setDependencyType(dependencyDTO.getDependencyType());
        }
        if (dependencyDTO.getLagDays() != null) {
            dependency.setLagDays(dependencyDTO.getLagDays());
        }
        if (dependencyDTO.getDependencyStrength() != null) {
            dependency.setDependencyStrength(dependencyDTO.getDependencyStrength());
        }
        if (dependencyDTO.getCanOverride() != null) {
            dependency.setCanOverride(dependencyDTO.getCanOverride());
        }
        
        NodeDependencies updatedDependency = nodeDependenciesRepository.save(dependency);
        return mapEntityToDto(updatedDependency);
    }
    
    @Override
    public NodeDependencyDTO getDependencyById(String dependencyId) {
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        return mapEntityToDto(dependency);
    }
    
    @Override
    public void deleteDependency(String dependencyId) {
        logger.info("Deleting dependency: {}", dependencyId);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        dependency.setActiveFlag(false);
        nodeDependenciesRepository.save(dependency);
    }
    
    @Override
    public void deactivateDependency(String dependencyId) {
        logger.info("Deactivating dependency: {}", dependencyId);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        dependency.setIsActive(false);
        nodeDependenciesRepository.save(dependency);
    }
    
    @Override
    public void reactivateDependency(String dependencyId) {
        logger.info("Reactivating dependency: {}", dependencyId);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        
        // Validate reactivation won't create circular dependency
        if (hasCircularDependency(dependency.getDependentNode().getRecCode(),
                dependency.getPrerequisiteNode().getRecCode())) {
            throw new BusinessException("Cannot reactivate dependency - would create circular reference");
        }
        
        dependency.setIsActive(true);
        nodeDependenciesRepository.save(dependency);
    }
    
    // Dependency Queries
    @Override
    public List<NodeDependencyDTO> getNodeDependencies(String nodeId) {
        return nodeDependenciesRepository.findByDependentNodeRecCodeAndActiveFlag(nodeId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getNodePrerequisites(String nodeId) {
        return nodeDependenciesRepository.findByPrerequisiteNodeRecCodeAndActiveFlag(nodeId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getActiveDependencies(String nodeId) {
        return nodeDependenciesRepository.findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getDependenciesByType(String dependencyType) {
        return nodeDependenciesRepository.findByDependencyTypeAndActiveFlag(dependencyType, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getOverridableDependencies() {
        return nodeDependenciesRepository.findByCanOverrideAndIsActiveAndActiveFlag(true, true, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getOverriddenDependencies() {
        return nodeDependenciesRepository.findOverriddenDependencies(true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<NodeDependencyDTO> searchDependencies(String searchTerm, Pageable pageable) {
        // This would require a custom query implementation
        // For now, returning empty page
        return new PageImpl<>(new ArrayList<>(), pageable, 0);
    }
    
    // Dependency Chain Analysis
    @Override
    public DependencyChainDTO getDependencyChain(String nodeId) {
        logger.info("Getting dependency chain for node: {}", nodeId);
        
        TreeNodes node = getNodeById(nodeId);
        DependencyChainDTO chain = new DependencyChainDTO();
        
        chain.setNodeId(nodeId);
        chain.setNodeName(node.getNodeName());
        
        // Get upstream dependencies (prerequisites)
        List<DependencyChainDTO.DependencyNode> upstreamNodes = getUpstreamChain(nodeId, 0, new HashSet<>());
        chain.setUpstreamDependencies(upstreamNodes);
        chain.setTotalUpstreamCount(countAllUpstream(upstreamNodes));
        
        // Get downstream dependencies (dependents)
        List<DependencyChainDTO.DependencyNode> downstreamNodes = getDownstreamChain(nodeId, 0, new HashSet<>());
        chain.setDownstreamDependencies(downstreamNodes);
        chain.setTotalDownstreamCount(countAllDownstream(downstreamNodes));
        
        // Calculate critical path length
        chain.setCriticalPathLength(calculateCriticalPathLength(nodeId));
        
        // Get blocking nodes
        List<NodeDependencies> blockingDeps = nodeDependenciesRepository.findBlockingDependencies(nodeId);
        chain.setBlockingNodes(blockingDeps.stream()
                .map(dep -> dep.getPrerequisiteNode().getNodeName())
                .collect(Collectors.toList()));
        
        return chain;
    }
    
    @Override
    public List<NodeDependencyDTO> getUpstreamDependencies(String nodeId) {
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        return dependencies.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getDownstreamDependencies(String nodeId) {
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByPrerequisiteNodeRecCodeAndActiveFlag(nodeId, true);
        return dependencies.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getCriticalPath(String projectId) {
        // This would require a complex graph algorithm
        // Simplified implementation
        List<NodeDependencyDTO> allDependencies = new ArrayList<>();
        
        List<TreeNodes> projectNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        for (TreeNodes node : projectNodes) {
            allDependencies.addAll(getActiveDependencies(node.getRecCode()));
        }
        
        // Filter to only critical dependencies (simplified)
        return allDependencies.stream()
                .filter(dep -> "Hard".equals(dep.getDependencyStrength()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeDependencyDTO> getBlockingDependencies(String nodeId) {
        return nodeDependenciesRepository.findBlockingDependencies(nodeId)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getDependencyNetwork(String projectId) {
        Map<String, Object> network = new HashMap<>();
        
        // Get all nodes in project
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        network.put("nodeCount", nodes.size());
        
        // Get all dependencies
        List<NodeDependencies> allDeps = new ArrayList<>();
        for (TreeNodes node : nodes) {
            allDeps.addAll(nodeDependenciesRepository
                    .findByDependentNodeRecCodeAndActiveFlag(node.getRecCode(), true));
        }
        
        network.put("dependencyCount", allDeps.size());
        
        // Group by type
        Map<String, Long> depsByType = allDeps.stream()
                .collect(Collectors.groupingBy(NodeDependencies::getDependencyType, 
                        Collectors.counting()));
        network.put("dependenciesByType", depsByType);
        
        // Calculate complexity metrics
        network.put("averageDependenciesPerNode", 
                nodes.isEmpty() ? 0 : (double) allDeps.size() / nodes.size());
        
        return network;
    }
    
    // Dependency Validation
    @Override
    public DependencyValidationDTO validateDependency(CreateDependencyRequest request) {
        DependencyValidationDTO validation = new DependencyValidationDTO();
        List<DependencyValidationDTO.ValidationIssue> issues = new ArrayList<>();
        
        // Check if nodes exist
        if (!projectNodesRepository.existsById(request.getDependentNodeId())) {
            DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
            issue.setType("INVALID_NODE");
            issue.setSeverity("ERROR");
            issue.setMessage("Dependent node does not exist");
            issues.add(issue);
        }
        
        if (!projectNodesRepository.existsById(request.getPrerequisiteNodeId())) {
            DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
            issue.setType("INVALID_NODE");
            issue.setSeverity("ERROR");
            issue.setMessage("Prerequisite node does not exist");
            issues.add(issue);
        }
        
        if (!issues.isEmpty()) {
            validation.setIsValid(false);
            validation.setIssues(issues);
            return validation;
        }
        
        // Check for circular dependency
        if (hasCircularDependency(request.getDependentNodeId(), request.getPrerequisiteNodeId())) {
            DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
            issue.setType("CIRCULAR");
            issue.setSeverity("ERROR");
            issue.setMessage("This dependency would create a circular reference");
            issue.setAffectedNodes(Arrays.asList(request.getDependentNodeId(), 
                    request.getPrerequisiteNodeId()));
            issues.add(issue);
            
            validation.setHasCircularDependency(true);
            validation.setCircularPath(findCircularDependencyPath(request.getDependentNodeId()));
        }
        
        // Check if nodes are in same project
        TreeNodes depNode = getNodeById(request.getDependentNodeId());
        TreeNodes preNode = getNodeById(request.getPrerequisiteNodeId());
        
        if (!depNode.getRootNode().getRecCode().equals(preNode.getRootNode().getRecCode())) {
            DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
            issue.setType("INVALID_STATE");
            issue.setSeverity("ERROR");
            issue.setMessage("Dependencies can only be created between nodes in the same project");
            issues.add(issue);
        }
        
        validation.setIsValid(issues.isEmpty());
        validation.setIssues(issues);
        
        return validation;
    }
    
    @Override
    public boolean hasCircularDependency(String dependentNodeId, String prerequisiteNodeId) {
        return nodeDependenciesRepository.hasCircularDependency(dependentNodeId, prerequisiteNodeId);
    }
    
    @Override
    public boolean canCreateDependency(String dependentNodeId, String prerequisiteNodeId) {
        // Same as validation but returns boolean
        DependencyValidationDTO validation = validateDependency(
                createRequest(dependentNodeId, prerequisiteNodeId));
        return validation.getIsValid();
    }
    
    @Override
    public List<String> findCircularDependencyPath(String nodeId) {
        List<String> path = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        
        if (findCircularPath(nodeId, nodeId, visited, path)) {
            return path;
        }
        
        return new ArrayList<>();
    }
    
    @Override
    public List<DependencyValidationDTO.ValidationIssue> validateDependencyChain(String nodeId) {
        List<DependencyValidationDTO.ValidationIssue> issues = new ArrayList<>();
        
        // Check for circular dependencies in the chain
        List<String> circularPath = findCircularDependencyPath(nodeId);
        if (!circularPath.isEmpty()) {
            DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
            issue.setType("CIRCULAR");
            issue.setSeverity("ERROR");
            issue.setMessage("Circular dependency detected");
            issue.setAffectedNodes(circularPath);
            issues.add(issue);
        }
        
        // Check for conflicting dependencies
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndActiveFlag(nodeId, true);
        
        // Group by prerequisite
        Map<String, List<NodeDependencies>> depsByPrereq = dependencies.stream()
                .collect(Collectors.groupingBy(d -> d.getPrerequisiteNode().getRecCode()));
        
        for (Map.Entry<String, List<NodeDependencies>> entry : depsByPrereq.entrySet()) {
            if (entry.getValue().size() > 1) {
                DependencyValidationDTO.ValidationIssue issue = new DependencyValidationDTO.ValidationIssue();
                issue.setType("CONFLICT");
                issue.setSeverity("WARNING");
                issue.setMessage("Multiple dependencies to same prerequisite");
                issue.setAffectedNodes(Arrays.asList(nodeId, entry.getKey()));
                issues.add(issue);
            }
        }
        
        return issues;
    }
    
    // Dependency Override
    @Override
    public NodeDependencyDTO overrideDependency(OverrideDependencyRequest request) {
        logger.info("Overriding dependency: {}", request.getDependencyId());
        
        NodeDependencies dependency = getDependencyEntityById(request.getDependencyId());
        
        if (!dependency.getCanOverride()) {
            throw new BusinessException("This dependency cannot be overridden");
        }
        
        String currentUserId = getCurrentUserId();
        if (!canOverrideDependency(request.getDependencyId(), currentUserId)) {
            throw new BusinessException("You don't have permission to override this dependency");
        }
        
        User overrideUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
        
        nodeDependenciesRepository.overrideDependency(
                request.getDependencyId(), 
                currentUserId,
                LocalDateTime.now(),
                request.getOverrideReason());
        
        dependency.setOverriddenBy(overrideUser);
        dependency.setOverriddenDate(LocalDateTime.now());
        dependency.setOverrideReason(request.getOverrideReason());
        
        return mapEntityToDto(dependency);
    }
    
    @Override
    public void cancelOverride(String dependencyId) {
        logger.info("Cancelling override for dependency: {}", dependencyId);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        
        dependency.setOverriddenBy(null);
        dependency.setOverriddenDate(null);
        dependency.setOverrideReason(null);
        
        nodeDependenciesRepository.save(dependency);
    }
    
    @Override
    public List<NodeDependencyDTO> getOverrideHistory(String nodeId) {
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndActiveFlag(nodeId, true);
        
        return dependencies.stream()
                .filter(dep -> dep.getOverriddenBy() != null)
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean canOverrideDependency(String dependencyId, String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        // Only admin or project manager can override
        return "Admin".equals(user.getUserRole()) || 
               "ProjectManager".equals(user.getUserRole());
    }
    
    // Dependency Impact Analysis
    @Override
    public Map<String, Object> getDependencyImpactAnalysis(String nodeId) {
        Map<String, Object> impact = new HashMap<>();
        
        TreeNodes node = getNodeById(nodeId);
        impact.put("nodeId", nodeId);
        impact.put("nodeName", node.getNodeName());
        
        // Get all affected nodes
        List<String> affectedNodes = getAffectedNodes(nodeId);
        impact.put("totalAffectedNodes", affectedNodes.size());
        impact.put("affectedNodes", affectedNodes);
        
        // Get blocking dependencies
        List<NodeDependencyDTO> blockingDeps = getBlockingDependencies(nodeId);
        impact.put("blockingDependencies", blockingDeps.size());
        impact.put("isBlocked", !blockingDeps.isEmpty());
        
        // Calculate delay impact
        if (!blockingDeps.isEmpty()) {
            int maxDelay = blockingDeps.stream()
                    .mapToInt(NodeDependencyDTO::getLagDays)
                    .max()
                    .orElse(0);
            impact.put("potentialDelay", maxDelay);
        }
        
        return impact;
    }
    
    @Override
    public List<String> getAffectedNodes(String nodeId) {
        Set<String> affected = new HashSet<>();
        Queue<String> toProcess = new LinkedList<>();
        toProcess.add(nodeId);
        
        while (!toProcess.isEmpty()) {
            String currentId = toProcess.poll();
            if (affected.contains(currentId)) {
                continue;
            }
            
            affected.add(currentId);
            
            // Get all nodes that depend on current node
            List<NodeDependencies> dependents = nodeDependenciesRepository
                    .findByPrerequisiteNodeRecCodeAndActiveFlag(currentId, true);
            
            for (NodeDependencies dep : dependents) {
                toProcess.add(dep.getDependentNode().getRecCode());
            }
        }
        
        affected.remove(nodeId); // Remove the original node
        return new ArrayList<>(affected);
    }
    
    @Override
    public Map<String, Integer> calculateDependencyDepth(String projectId) {
        Map<String, Integer> depths = new HashMap<>();
        
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        for (TreeNodes node : nodes) {
            depths.put(node.getRecCode(), calculateNodeDepth(node.getRecCode()));
        }
        
        return depths;
    }
    
    @Override
    public List<NodeDependencyDTO> getUnmetDependencies(String nodeId) {
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        
        return dependencies.stream()
                .filter(dep -> {
                    TreeNodes prereq = dep.getPrerequisiteNode();
                    return prereq.getCompletionPercentage().compareTo(new java.math.BigDecimal("100")) < 0;
                })
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Dependency Statistics
    @Override
    public Map<String, Object> getDependencyStatistics(String projectId) {
        Map<String, Object> stats = new HashMap<>();
        
        // Get all nodes in project
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        // Get all dependencies
        List<NodeDependencies> allDeps = new ArrayList<>();
        for (TreeNodes node : nodes) {
            allDeps.addAll(nodeDependenciesRepository
                    .findByDependentNodeRecCodeAndActiveFlag(node.getRecCode(), true));
        }
        
        stats.put("totalNodes", nodes.size());
        stats.put("totalDependencies", allDeps.size());
        
        // Active vs inactive
        long activeDeps = allDeps.stream()
                .filter(NodeDependencies::getIsActive)
                .count();
        stats.put("activeDependencies", activeDeps);
        stats.put("inactiveDependencies", allDeps.size() - activeDeps);
        
        // By strength
        Map<String, Long> byStrength = allDeps.stream()
                .collect(Collectors.groupingBy(NodeDependencies::getDependencyStrength, 
                        Collectors.counting()));
        stats.put("dependenciesByStrength", byStrength);
        
        // Overridden count
        long overriddenCount = allDeps.stream()
                .filter(dep -> dep.getOverriddenBy() != null)
                .count();
        stats.put("overriddenDependencies", overriddenCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Long> getDependencyCountByType(String projectId) {
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        List<NodeDependencies> allDeps = new ArrayList<>();
        for (TreeNodes node : nodes) {
            allDeps.addAll(nodeDependenciesRepository
                    .findByDependentNodeRecCodeAndActiveFlag(node.getRecCode(), true));
        }
        
        return allDeps.stream()
                .collect(Collectors.groupingBy(NodeDependencies::getDependencyType, 
                        Collectors.counting()));
    }
    
    @Override
    public Map<String, Object> getDependencyComplexityMetrics(String projectId) {
        Map<String, Object> metrics = new HashMap<>();
        
        Map<String, Integer> depths = calculateDependencyDepth(projectId);
        
        metrics.put("maxDepth", depths.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0));
        
        metrics.put("averageDepth", depths.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0));
        
        // Calculate nodes with no dependencies
        long independentNodes = depths.values().stream()
                .filter(depth -> depth == 0)
                .count();
        metrics.put("independentNodes", independentNodes);
        
        return metrics;
    }
    
    // Bulk Operations
    @Override
    public void createBulkDependencies(List<CreateDependencyRequest> requests) {
        logger.info("Creating {} dependencies in bulk", requests.size());
        
        for (CreateDependencyRequest request : requests) {
            try {
                createDependency(request);
            } catch (Exception e) {
                logger.error("Failed to create dependency between {} and {}: {}", 
                        request.getDependentNodeId(), 
                        request.getPrerequisiteNodeId(), 
                        e.getMessage());
            }
        }
    }
    
    @Override
    public void deleteDependenciesForNode(String nodeId) {
        logger.info("Deleting all dependencies for node: {}", nodeId);
        
        // Delete where node is dependent
        List<NodeDependencies> asDependents = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndActiveFlag(nodeId, true);
        
        // Delete where node is prerequisite
        List<NodeDependencies> asPrerequisites = nodeDependenciesRepository
                .findByPrerequisiteNodeRecCodeAndActiveFlag(nodeId, true);
        
        for (NodeDependencies dep : asDependents) {
            dep.setActiveFlag(false);
            nodeDependenciesRepository.save(dep);
        }
        
        for (NodeDependencies dep : asPrerequisites) {
            dep.setActiveFlag(false);
            nodeDependenciesRepository.save(dep);
        }
    }
    
    @Override
    public void updateDependencyStrength(String dependencyId, String strength) {
        logger.info("Updating dependency {} strength to {}", dependencyId, strength);
        
        NodeDependencies dependency = getDependencyEntityById(dependencyId);
        dependency.setDependencyStrength(strength);
        nodeDependenciesRepository.save(dependency);
    }
    
    // Utility Methods
    @Override
    public boolean isNodeBlocked(String nodeId) {
        List<NodeDependencies> blockingDeps = nodeDependenciesRepository
                .findBlockingDependencies(nodeId);
        return !blockingDeps.isEmpty();
    }
    
    @Override
    public boolean canStartNode(String nodeId) {
        return !isNodeBlocked(nodeId);
    }
    
    @Override
    public List<String> getExecutionOrder(String projectId) {
        List<String> executionOrder = new ArrayList<>();
        Set<String> processed = new HashSet<>();
        
        List<TreeNodes> nodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true);
        
        // Find nodes with no dependencies
        for (TreeNodes node : nodes) {
            if (!hasUnmetDependencies(node.getRecCode())) {
                processNode(node.getRecCode(), executionOrder, processed);
            }
        }
        
        return executionOrder;
    }
    
    @Override
    public Map<String, Object> getDependencySummaryForNode(String nodeId) {
        Map<String, Object> summary = new HashMap<>();
        
        TreeNodes node = getNodeById(nodeId);
        summary.put("nodeId", nodeId);
        summary.put("nodeName", node.getNodeName());
        
        // Upstream dependencies
        List<NodeDependencyDTO> upstream = getUpstreamDependencies(nodeId);
        summary.put("upstreamCount", upstream.size());
        summary.put("blockedBy", upstream.stream()
                .filter(NodeDependencyDTO::getIsBlocking)
                .count());
        
        // Downstream dependencies
        List<NodeDependencyDTO> downstream = getDownstreamDependencies(nodeId);
        summary.put("downstreamCount", downstream.size());
        summary.put("blocking", downstream.stream()
                .filter(dep -> !dep.getIsEffective())
                .count());
        
        // Status
        summary.put("canStart", canStartNode(nodeId));
        summary.put("hasCircularDependency", !findCircularDependencyPath(nodeId).isEmpty());
        
        return summary;
    }
    
    // Helper methods
    private NodeDependencies getDependencyEntityById(String dependencyId) {
        return nodeDependenciesRepository.findById(dependencyId)
                .filter(NodeDependencies::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeDependency", dependencyId));
    }
    
    private TreeNodes getNodeById(String nodeId) {
        return projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
    }
    
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    
    private CreateDependencyRequest createRequest(String dependentNodeId, String prerequisiteNodeId) {
        CreateDependencyRequest request = new CreateDependencyRequest();
        request.setDependentNodeId(dependentNodeId);
        request.setPrerequisiteNodeId(prerequisiteNodeId);
        request.setDependencyType("Must Finish Before");
        return request;
    }
    
    private List<DependencyChainDTO.DependencyNode> getUpstreamChain(String nodeId, int level, Set<String> visited) {
        if (visited.contains(nodeId) || level > 10) { // Prevent infinite recursion
            return new ArrayList<>();
        }
        
        visited.add(nodeId);
        List<DependencyChainDTO.DependencyNode> chain = new ArrayList<>();
        
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        
        for (NodeDependencies dep : dependencies) {
            DependencyChainDTO.DependencyNode depNode = new DependencyChainDTO.DependencyNode();
            depNode.setNodeId(dep.getPrerequisiteNode().getRecCode());
            depNode.setNodeName(dep.getPrerequisiteNode().getNodeName());
            depNode.setDependencyType(dep.getDependencyType());
            depNode.setStatus(dep.getPrerequisiteNode().getStatus());
            depNode.setIsBlocking(dep.getPrerequisiteNode().getCompletionPercentage()
                    .compareTo(new java.math.BigDecimal("100")) < 0);
            depNode.setLevel(level);
            
            chain.add(depNode);
        }
        
        return chain;
    }
    
    private List<DependencyChainDTO.DependencyNode> getDownstreamChain(String nodeId, int level, Set<String> visited) {
        if (visited.contains(nodeId) || level > 10) { // Prevent infinite recursion
            return new ArrayList<>();
        }
        
        visited.add(nodeId);
        List<DependencyChainDTO.DependencyNode> chain = new ArrayList<>();
        
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByPrerequisiteNodeRecCodeAndActiveFlag(nodeId, true);
        
        for (NodeDependencies dep : dependencies) {
            DependencyChainDTO.DependencyNode depNode = new DependencyChainDTO.DependencyNode();
            depNode.setNodeId(dep.getDependentNode().getRecCode());
            depNode.setNodeName(dep.getDependentNode().getNodeName());
            depNode.setDependencyType(dep.getDependencyType());
            depNode.setStatus(dep.getDependentNode().getStatus());
            depNode.setIsBlocking(false);
            depNode.setLevel(level);
            
            chain.add(depNode);
        }
        
        return chain;
    }
    
    private int countAllUpstream(List<DependencyChainDTO.DependencyNode> nodes) {
        return nodes.size();
    }
    
    private int countAllDownstream(List<DependencyChainDTO.DependencyNode> nodes) {
        return nodes.size();
    }
    
    private int calculateCriticalPathLength(String nodeId) {
        // Simplified calculation - would need proper graph algorithm
        return calculateNodeDepth(nodeId);
    }
    
    private int calculateNodeDepth(String nodeId) {
        return calculateDepthRecursive(nodeId, new HashSet<>());
    }
    
    private int calculateDepthRecursive(String nodeId, Set<String> visited) {
        if (visited.contains(nodeId)) {
            return 0;
        }
        
        visited.add(nodeId);
        
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        
        if (dependencies.isEmpty()) {
            return 0;
        }
        
        int maxDepth = 0;
        for (NodeDependencies dep : dependencies) {
            int depth = calculateDepthRecursive(dep.getPrerequisiteNode().getRecCode(), visited);
            maxDepth = Math.max(maxDepth, depth);
        }
        
        return maxDepth + 1;
    }
    
    private boolean findCircularPath(String currentNode, String targetNode, Set<String> visited, List<String> path) {
        if (visited.contains(currentNode)) {
            return currentNode.equals(targetNode) && path.size() > 0;
        }
        
        visited.add(currentNode);
        path.add(currentNode);
        
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(currentNode, true, true);
        
        for (NodeDependencies dep : dependencies) {
            if (findCircularPath(dep.getPrerequisiteNode().getRecCode(), targetNode, visited, path)) {
                return true;
            }
        }
        
        path.remove(path.size() - 1);
        return false;
    }
    
    private boolean hasUnmetDependencies(String nodeId) {
        List<NodeDependencies> dependencies = nodeDependenciesRepository
                .findByDependentNodeRecCodeAndIsActiveAndActiveFlag(nodeId, true, true);
        
        for (NodeDependencies dep : dependencies) {
            if (dep.getPrerequisiteNode().getCompletionPercentage()
                    .compareTo(new java.math.BigDecimal("100")) < 0) {
                return true;
            }
        }
        
        return false;
    }
    
    private void processNode(String nodeId, List<String> executionOrder, Set<String> processed) {
        if (processed.contains(nodeId)) {
            return;
        }
        
        processed.add(nodeId);
        executionOrder.add(nodeId);
        
        // Find nodes that depend on this one
        List<NodeDependencies> dependents = nodeDependenciesRepository
                .findByPrerequisiteNodeRecCodeAndActiveFlag(nodeId, true);
        
        for (NodeDependencies dep : dependents) {
            if (!hasUnmetDependencies(dep.getDependentNode().getRecCode())) {
                processNode(dep.getDependentNode().getRecCode(), executionOrder, processed);
            }
        }
    }
    
    private NodeDependencyDTO mapEntityToDto(NodeDependencies entity) {
        NodeDependencyDTO dto = new NodeDependencyDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setDependentNodeId(entity.getDependentNode().getRecCode());
        dto.setDependentNodeName(entity.getDependentNode().getNodeName());
        dto.setPrerequisiteNodeId(entity.getPrerequisiteNode().getRecCode());
        dto.setPrerequisiteNodeName(entity.getPrerequisiteNode().getNodeName());
        dto.setDependencyType(entity.getDependencyType());
        dto.setLagDays(entity.getLagDays());
        dto.setDependencyStrength(entity.getDependencyStrength());
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedReason(entity.getCreatedReason());
        dto.setCanOverride(entity.getCanOverride());
        dto.setOverrideReason(entity.getOverrideReason());
        
        if (entity.getOverriddenBy() != null) {
            dto.setOverriddenById(entity.getOverriddenBy().getRecCode());
            dto.setOverriddenByName(entity.getOverriddenBy().getShortName());
        }
        
        dto.setOverriddenDate(entity.getOverriddenDate());
        
        // Computed fields
        dto.setIsOverridden(entity.getOverriddenBy() != null);
        dto.setIsEffective(entity.getIsActive() && entity.getOverriddenBy() == null);
        
        // Check if blocking
        boolean isBlocking = entity.getIsActive() && 
                "Must Finish Before".equals(entity.getDependencyType()) &&
                entity.getPrerequisiteNode().getCompletionPercentage()
                        .compareTo(new java.math.BigDecimal("100")) < 0;
        dto.setIsBlocking(isBlocking);
        
        if (isBlocking) {
            dto.setBlockingReason("Prerequisite node not completed");
        }
        
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        return dto;
    }
}