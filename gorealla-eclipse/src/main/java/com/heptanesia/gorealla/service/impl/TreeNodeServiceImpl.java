package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.project.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.TreeNodeService;
import com.heptanesia.gorealla.util.AppConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class TreeNodeServiceImpl implements TreeNodeService {
    
    private static final Logger logger = LoggerFactory.getLogger(TreeNodeServiceImpl.class);
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private TreeCategoriesRepository treeCategoriesRepository;
    
    @Autowired
    private NodeTypesRepository nodeTypesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NodePropertiesRepository nodePropertiesRepository;
    
    @Autowired
    private NodeDependenciesRepository nodeDependenciesRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private String getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
            	CustomUserPrincipal userPrincipal = (CustomUserPrincipal) authentication.getPrincipal();
                return userPrincipal.getId();
                // HITS 20250827
                // return authentication.getName();
            }
            return "UNKNOWN_USER";
        } catch (Exception e) {
            logger.warn("Error getting current user ID: {}", e.getMessage());
            return "UNKNOWN_USER";
        }
    }
    
    @Override
    public Page<TreeNodeDTO> searchNodesWithPathsArray(List<String> keywords, SearchNodesRequest request, Pageable pageable) {
        logger.info("Hierarchical search with keywords: {} and filters", keywords);
        
        try {
            if (keywords == null || keywords.isEmpty()) {
                return searchNodesWithDetails("", request, pageable);
            }
            
            List<String> validKeywords = keywords.stream()
                    .filter(keyword -> keyword != null && !keyword.trim().isEmpty())
                    .map(String::trim)
                    .collect(Collectors.toList());
            
            if (validKeywords.isEmpty()) {
                return searchNodesWithDetails("", request, pageable);
            }
            
            // Convert keywords to JSON array for MySQL
            String keywordsJson;
            try {
                keywordsJson = objectMapper.writeValueAsString(validKeywords);
            } catch (JsonProcessingException e) {
                logger.error("Error converting keywords to JSON", e);
                throw new ServerErrorException("Failed to process search keywords");
            }
            
            Page<TreeNodes> nodesPage = projectNodesRepository.searchNodesWithKeywordsOptimized(
                keywordsJson,
                request.getProjectId(),
                request.getNodeTypeId(),
                request.getStatus(),
                request.getPriority(),
                true,
                pageable
            );
            
            return nodesPage.map(node -> {
                TreeNodeDTO dto = mapEntityToDto(node);
                
                if (request.getIncludePaths()) {
                    dto = enrichWithBreadcrumbPath(dto, node);
                }
                if (request.getIncludeStakeholders()) {
                    dto = enrichWithStakeholders(dto, node.getRecCode());
                }
                if (request.getIncludeProperties()) {
                    dto = enrichWithProperties(dto, node.getRecCode());
                }
                
                return dto;
            });
            
        } catch (Exception e) {
            logger.error("Error in hierarchical search", e);
            throw new ServerErrorException("Failed to perform hierarchical search");
        }
    }
    
    @Override
    public TreeNodeDTO createNode(CreateTreeNodeRequest request) {
        logger.info("Creating new node: {}", request.getNodeName());
        
        // Validate node type
        NodeTypes nodeType = nodeTypesRepository.findById(request.getNodeTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("NodeType", request.getNodeTypeId()));
        
        TreeNodes node = new TreeNodes();
        node.setNodeType(nodeType);
        node.setNodeName(request.getNodeName());
        node.setNodeDescription(request.getNodeDescription());
        node.setNodeOrder(request.getNodeOrder() != null ? request.getNodeOrder() : 0);
        
        // Handle parent node
        if (request.getParentNodeId() != null) {
            TreeNodes parentNode = projectNodesRepository.findById(request.getParentNodeId())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getParentNodeId()));
            
            // Validate name uniqueness at same level
            if (projectNodesRepository.existsByParentAndName(
                    request.getParentNodeId(), request.getNodeName(), "")) {
                throw new DuplicateResourceException("Node", "name", request.getNodeName());
            }
            
            node.setParentNode(parentNode);
            node.setRootNode(parentNode.getRootNode());
            node.setIsRootNode(false);
            
            // Calculate tree path and level using Java logic
            node.setTreePath(calculateTreePath(request.getParentNodeId()));
            node.setTreeLevel(calculateTreeLevel(request.getParentNodeId()));
            
        } else {
            // This is a root node (project)
            if (request.getTreeCategoryId() == null) {
                throw new ValidationException("Tree category is required for root nodes");
            }
            
            TreeCategories treeCategory = treeCategoriesRepository.findById(request.getTreeCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeCategory", request.getTreeCategoryId()));
            
            node.setTreeCategory(treeCategory);
            node.setIsRootNode(true);
            node.setProjectType(request.getProjectType());
            node.setProjectLocation(request.getProjectLocation());
            node.setCurrency(request.getCurrency() != null ? request.getCurrency() : "INR");
            
            // Root nodes have empty tree path and level 0
            node.setTreePath("[]");
            node.setTreeLevel(0);
            
            // Set project manager if provided
            if (request.getProjectManagerId() != null) {
                User projectManager = userRepository.findById(request.getProjectManagerId())
                        .orElseThrow(() -> new ResourceNotFoundException("User", request.getProjectManagerId()));
                node.setProjectManager(projectManager);
            }
        }
        
        // Set common fields
        node.setStartDate(request.getStartDate());
        node.setEndDate(request.getEndDate());
        node.setStatus(request.getStatus() != null ? request.getStatus() : AppConstants.STATUS_NOT_STARTED);
        node.setPriority(request.getPriority() != null ? request.getPriority() : AppConstants.PRIORITY_MEDIUM);
        node.setBudgetAmount(request.getBudgetAmount() != null ? request.getBudgetAmount() : BigDecimal.ZERO);
        node.setInsertUser(getCurrentUserId());
        
        // Set custom properties
        if (request.getCustomProperties() != null) {
            node.setCustomProperties(convertMapToJson(request.getCustomProperties()));
        }
        
        TreeNodes savedNode = projectNodesRepository.save(node);
        
        // Update root node reference for root nodes
        if (savedNode.getIsRootNode()) {
            savedNode.setRootNode(savedNode);
            savedNode = projectNodesRepository.save(savedNode);
        }
        
        return mapEntityToDto(savedNode);
    }
    
    @Override
    public TreeNodeDTO updateNode(String nodeId, TreeNodeDTO nodeDTO) {
        logger.info("Updating node: {}", nodeId);
        
        TreeNodes node = getNodeEntityById(nodeId);
        
        // Validate name uniqueness if changed
        if (!node.getNodeName().equals(nodeDTO.getNodeName())) {
            String parentId = node.getParentNode() != null ? node.getParentNode().getRecCode() : null;
            if (projectNodesRepository.existsByParentAndName(parentId, nodeDTO.getNodeName(), nodeId)) {
                throw new DuplicateResourceException("Node", "name", nodeDTO.getNodeName());
            }
        }
        
        // Update fields
        mapDtoToEntity(nodeDTO, node);
        
        TreeNodes updatedNode = projectNodesRepository.save(node);
        
        // If completion percentage changed, update parent nodes
        if (!node.getCompletionPercentage().equals(nodeDTO.getCompletionPercentage())) {
            recalculateParentProgress(nodeId);
        }
        
        return mapEntityToDto(updatedNode);
    }
    
    @Override
    public TreeNodeDTO getNodeById(String nodeId) {
        TreeNodes node = projectNodesRepository.findByIdWithDetails(nodeId, true)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
        return mapEntityToDto(node);
    }
    
    @Override
    public void deleteNode(String nodeId) {
        logger.info("Deleting node: {}", nodeId);
        
        TreeNodes node = getNodeEntityById(nodeId);
        
        // Check if node can be deleted
        if (!canDeleteNode(nodeId)) {
            throw new BusinessException("Cannot delete node with active children or dependencies");
        }
        
        // Soft delete
        node.setActiveFlag(false);
        projectNodesRepository.save(node);
        
        // Also soft delete properties
        nodePropertiesRepository.softDeleteByNodeId(nodeId);
    }
    
    @Override
    public Page<TreeNodeDTO> getAllProjects(Pageable pageable) {
        return projectNodesRepository.findByIsRootNodeAndActiveFlag(true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<TreeNodeDTO> getProjectsByCategory(String categoryId, Pageable pageable) {
        return projectNodesRepository.findByTreeCategoryRecCodeAndIsRootNodeAndActiveFlag(
                categoryId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public Page<TreeNodeDTO> getProjectsByManager(String managerId, Pageable pageable) {
        return projectNodesRepository.findByProjectManagerRecCodeAndIsRootNodeAndActiveFlag(
                managerId, true, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public TreeNodeDTO createProject(CreateTreeNodeRequest request) {
        request.setParentNodeId(null); // Ensure it's a root node
        return createNode(request);
    }
    
    @Override
    public List<TreeNodeTreeDTO> getProjectTree(String projectId) {
        TreeNodes rootNode = getNodeEntityById(projectId);
        
        if (!rootNode.getIsRootNode()) {
            throw new ValidationException("Node is not a project root");
        }
        
        return buildTree(rootNode);
    }
    
    @Override
    public List<TreeNodeTreeDTO> getNodeChildren(String nodeId) {
        List<TreeNodes> children = projectNodesRepository
                .findByParentNodeRecCodeAndActiveFlagOrderByNodeName(nodeId, true);
        
        return children.stream()
                .map(this::mapToTreeDto)
                .collect(Collectors.toList());
    }
    
    @Override
	public List<TreeNodeDTO> getDistinctNodeNames() {
    	return projectNodesRepository.findDistinctNodeNames(true)
    			.stream()
    			 .map(nodeName -> {
	                TreeNodeDTO dto = new TreeNodeDTO();
	                dto.setNodeName(nodeName);  // nodeName is already a String
	                return dto;
	            })
    			.collect(Collectors.toList());
	}
    
    @Override
    public List<TreeNodeDTO> getNodeAncestors(String nodeId) {
        TreeNodes node = getNodeEntityById(nodeId);
        List<TreeNodes> ancestors = projectNodesRepository
                .findAncestors(node.getTreePath(), true);
        
        return ancestors.stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public TreeNodeTreeDTO getNodeTreePath(String nodeId) {
        TreeNodes node = getNodeEntityById(nodeId);
        return mapToTreeDto(node);
    }
    
    @Override
    public Page<TreeNodeDTO> searchNodes(String searchTerm, Pageable pageable) {
        return projectNodesRepository.searchNodes(searchTerm, true, pageable)
                .map(this::mapEntityToDto);
    }
    
    @Override
    public List<TreeNodeDTO> getNodesByStatus(String projectId, String status) {
        return projectNodesRepository.findByRootNodeRecCodeAndStatusAndActiveFlag(projectId, status, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TreeNodeDTO> getCriticalNodes(String projectId, BigDecimal threshold) {
        return projectNodesRepository.findCriticalNodes(projectId, threshold, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void updateNodeProgress(String nodeId, BigDecimal completionPercentage) {
        if (completionPercentage.compareTo(BigDecimal.ZERO) < 0 || 
            completionPercentage.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException("Completion percentage must be between 0 and 100");
        }
        
        projectNodesRepository.updateCompletionPercentage(nodeId, completionPercentage);
        
        // Update parent nodes
        recalculateParentProgress(nodeId);
    }
    
    @Override
    public void recalculateParentProgress(String nodeId) {
        TreeNodes node = getNodeEntityById(nodeId);
        
        if (node.getParentNode() != null) {
            TreeNodes parent = node.getParentNode();
            List<TreeNodes> children = projectNodesRepository
                    .findByParentNodeRecCodeAndActiveFlagOrderByNodeName(parent.getRecCode(), true);
            
            if (!children.isEmpty()) {
                BigDecimal totalProgress = children.stream()
                        .map(TreeNodes::getCompletionPercentage)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal avgProgress = totalProgress.divide(
                        new BigDecimal(children.size()), 2, RoundingMode.HALF_UP);
                
                parent.setCompletionPercentage(avgProgress);
                projectNodesRepository.save(parent);
                
                // Recursively update parent's parent
                if (parent.getParentNode() != null) {
                    recalculateParentProgress(parent.getRecCode());
                }
            }
        }
    }
    
    @Override
    public Map<String, BigDecimal> getProgressSummary(String projectId) {
        Map<String, BigDecimal> summary = new HashMap<>();
        
        // Get status counts
        List<TreeNodeDTO> allNodes = projectNodesRepository
                .findByRootNodeRecCodeAndActiveFlag(projectId, true)
                .stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
        
        // Group by status
        Map<String, Long> statusCounts = allNodes.stream()
                .collect(Collectors.groupingBy(TreeNodeDTO::getStatus, Collectors.counting()));
        
        statusCounts.forEach((status, count) -> 
                summary.put(status, new BigDecimal(count)));
        
        // Calculate overall progress
        TreeNodes rootNode = getNodeEntityById(projectId);
        summary.put("overallProgress", rootNode.getCompletionPercentage());
        
        return summary;
    }
    
    @Override
    public void updateNodeStatus(String nodeId, String status) {
        logger.info("Updating node {} status to {}", nodeId, status);
        
        TreeNodes node = getNodeEntityById(nodeId);
        
        if (!canChangeStatus(nodeId, status)) {
            throw new BusinessException("Cannot change status due to dependencies or business rules");
        }
        
        node.setStatus(status);
        
        // Update dates based on status
        if (AppConstants.STATUS_IN_PROGRESS.equals(status) && node.getActualStartDate() == null) {
            node.setActualStartDate(java.time.LocalDate.now());
        } else if (AppConstants.STATUS_COMPLETED.equals(status)) {
            node.setActualEndDate(java.time.LocalDate.now());
            node.setCompletionPercentage(new BigDecimal("100"));
        }
        
        projectNodesRepository.save(node);
    }
    
    @Override
    public boolean canChangeStatus(String nodeId, String newStatus) {
        // Check if there are blocking dependencies
        if (AppConstants.STATUS_IN_PROGRESS.equals(newStatus) || 
            AppConstants.STATUS_COMPLETED.equals(newStatus)) {
            List<NodeDependencies> blockingDeps = nodeDependenciesRepository
                    .findBlockingDependencies(nodeId);
            return blockingDeps.isEmpty();
        }
        return true;
    }
    
    @Override
    public void updateCustomProperties(String nodeId, Map<String, Object> properties) {
        TreeNodes node = getNodeEntityById(nodeId);
        node.setCustomProperties(convertMapToJson(properties));
        projectNodesRepository.save(node);
    }
    
    @Override
    public Map<String, Object> getCustomProperties(String nodeId) {
        TreeNodes node = getNodeEntityById(nodeId);
        return convertJsonToMap(node.getCustomProperties());
    }
    
    @Override
    public boolean isNodeNameUnique(String parentId, String nodeName, String excludeId) {
        return !projectNodesRepository.existsByParentAndName(parentId, nodeName, 
                excludeId != null ? excludeId : "");
    }
    
    @Override
    public boolean canDeleteNode(String nodeId) {
        // Check if node has active children
        if (hasChildren(nodeId)) {
            return false;
        }
        
        // Check if node has dependencies
        long depCount = nodeDependenciesRepository.countDependenciesForNode(nodeId);
        return depCount == 0;
    }
    
    @Override
    public boolean hasChildren(String nodeId) {
        return projectNodesRepository.countByParentNodeRecCodeAndActiveFlag(nodeId, true) > 0;
    }
    
    @Override
    public List<TreeCategoryDTO> getAllTreeCategories() {
        return treeCategoriesRepository.findAllActive(true).stream()
                .map(this::mapTreeCategoryToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeTypeDTO> getAllNodeTypes() {
        return nodeTypesRepository.findAllActive(true).stream()
                .map(this::mapNodeTypeToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public TreeCategoryDTO getTreeCategoryById(String categoryId) {
        TreeCategories category = treeCategoriesRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("TreeCategory", categoryId));
        return mapTreeCategoryToDto(category);
    }
    
    @Override
    public NodeTypeDTO getNodeTypeById(String typeId) {
        NodeTypes nodeType = nodeTypesRepository.findById(typeId)
                .orElseThrow(() -> new ResourceNotFoundException("NodeType", typeId));
        return mapNodeTypeToDto(nodeType);
    }
    
    // Helper methods
    private TreeNodes getNodeEntityById(String nodeId) {
        return projectNodesRepository.findById(nodeId)
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", nodeId));
    }
    
    private List<TreeNodeTreeDTO> buildTree(TreeNodes node) {
        List<TreeNodeTreeDTO> result = new ArrayList<>();
        TreeNodeTreeDTO treeNode = mapToTreeDto(node);
        
        List<TreeNodes> children = projectNodesRepository
                .findByParentNodeRecCodeAndActiveFlagOrderByNodeName(node.getRecCode(), true);
        
        if (!children.isEmpty()) {
            List<TreeNodeTreeDTO> childrenDtos = new ArrayList<>();
            for (TreeNodes child : children) {
                childrenDtos.addAll(buildTree(child));
            }
            treeNode.setChildren(childrenDtos);
            treeNode.setHasChildren(true);
        }
        
        result.add(treeNode);
        return result;
    }
    
    private TreeNodeDTO mapEntityToDto(TreeNodes entity) {
        TreeNodeDTO dto = new TreeNodeDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setParentNodeId(entity.getParentNode() != null ? 
                entity.getParentNode().getRecCode() : null);
        dto.setNodeTypeId(entity.getNodeType().getRecCode());
        dto.setNodeTypeName(entity.getNodeType().getTypeName());
        dto.setTreeCategoryId(entity.getTreeCategory() != null ? entity.getTreeCategory().getRecCode() : null);
        dto.setTreeCategoryName(entity.getTreeCategory() != null ? entity.getTreeCategory().getCategoryName() : null);
        dto.setNodeName(entity.getNodeName());
        dto.setNodeDescription(entity.getNodeDescription());
        dto.setNodeOrder(entity.getNodeOrder());
        dto.setTreePath(entity.getTreePath());
        dto.setTreeLevel(entity.getTreeLevel());
        dto.setProjectType(entity.getProjectType());
        dto.setProjectManagerId(entity.getProjectManager() != null ? entity.getProjectManager().getRecCode() : null);
        dto.setProjectManagerName(entity.getProjectManager() != null ? entity.getProjectManager().getShortName() : null);
        dto.setProjectLocation(entity.getProjectLocation());
        dto.setCurrency(entity.getCurrency());
        dto.setCompletionPercentage(entity.getCompletionPercentage());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setActualStartDate(entity.getActualStartDate());
        dto.setActualEndDate(entity.getActualEndDate());
        dto.setStatus(entity.getStatus());
        dto.setPriority(entity.getPriority());
        dto.setBudgetAmount(entity.getBudgetAmount());
        dto.setActualCost(entity.getActualCost());
        dto.setCustomProperties(convertJsonToMap(entity.getCustomProperties()));
        dto.setIsRootNode(entity.getIsRootNode());
        dto.setRootNodeId(entity.getRootNode() != null ? entity.getRootNode().getRecCode() : null);
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
        // Add computed fields
        dto.setChildCount((int) projectNodesRepository.countByParentNodeRecCodeAndActiveFlag(entity.getRecCode(), true));
        
        return dto;
    }
    
    private TreeNodeTreeDTO mapToTreeDto(TreeNodes entity) {
        TreeNodeTreeDTO dto = new TreeNodeTreeDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setParentNodeId(entity.getParentNode() != null ? 
                entity.getParentNode().getRecCode() : null);
        dto.setNodeName(entity.getNodeName());
        dto.setNodeTypeName(entity.getNodeType().getTypeName());
        dto.setNodeTypeId(entity.getNodeType().getRecCode());
        dto.setIconName(entity.getNodeType().getIconName());
        dto.setColorCode(entity.getNodeType().getColorCode());
        dto.setTreeLevel(entity.getTreeLevel());
        dto.setCompletionPercentage(entity.getCompletionPercentage());
        dto.setStatus(entity.getStatus());
        dto.setHasChildren(hasChildren(entity.getRecCode()));
        dto.setIsExpanded(false);
        return dto;
    }
    
    private void mapDtoToEntity(TreeNodeDTO dto, TreeNodes entity) {
        if (dto.getNodeName() != null) entity.setNodeName(dto.getNodeName());
        if (dto.getNodeDescription() != null) entity.setNodeDescription(dto.getNodeDescription());
        if (dto.getNodeOrder() != null) entity.setNodeOrder(dto.getNodeOrder());
        if (dto.getProjectType() != null) entity.setProjectType(dto.getProjectType());
        if (dto.getProjectLocation() != null) entity.setProjectLocation(dto.getProjectLocation());
        if (dto.getCurrency() != null) entity.setCurrency(dto.getCurrency());
        if (dto.getCompletionPercentage() != null) entity.setCompletionPercentage(dto.getCompletionPercentage());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) entity.setEndDate(dto.getEndDate());
        if (dto.getActualStartDate() != null) entity.setActualStartDate(dto.getActualStartDate());
        if (dto.getActualEndDate() != null) entity.setActualEndDate(dto.getActualEndDate());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getPriority() != null) entity.setPriority(dto.getPriority());
        if (dto.getBudgetAmount() != null) entity.setBudgetAmount(dto.getBudgetAmount());
        if (dto.getActualCost() != null) entity.setActualCost(dto.getActualCost());
        if (dto.getCustomProperties() != null) entity.setCustomProperties(convertMapToJson(dto.getCustomProperties()));
        
        // Update project manager if changed
        if (dto.getProjectManagerId() != null && entity.getIsRootNode()) {
            User projectManager = userRepository.findById(dto.getProjectManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", dto.getProjectManagerId()));
            entity.setProjectManager(projectManager);
        }
    }
    
    private TreeCategoryDTO mapTreeCategoryToDto(TreeCategories entity) {
        TreeCategoryDTO dto = new TreeCategoryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setCategoryName(entity.getCategoryName());
        dto.setCategoryDescription(entity.getCategoryDescription());
        dto.setIconName(entity.getIconName());
        dto.setColorCode(entity.getColorCode());
        dto.setIsSystemCategory(entity.getIsSystemCategory());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setCategoryMetadata(convertJsonToMap(entity.getCategoryMetadata()));
        dto.setActiveFlag(entity.getActiveFlag());
        return dto;
    }
    
    private NodeTypeDTO mapNodeTypeToDto(NodeTypes entity) {
        NodeTypeDTO dto = new NodeTypeDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setTypeName(entity.getTypeName());
        dto.setTypeDescription(entity.getTypeDescription());
        dto.setIconName(entity.getIconName());
        dto.setColorCode(entity.getColorCode());
        dto.setDefaultProperties(convertJsonToMap(entity.getDefaultProperties()));
        dto.setIsSystemType(entity.getIsSystemType());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setActiveFlag(entity.getActiveFlag());
        return dto;
    }
    
    private String convertMapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            logger.error("Error converting map to JSON", e);
            return null;
        }
    }
    
    private Map<String, Object> convertJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("Error converting JSON to map", e);
            return new HashMap<>();
        }
    }
    
    @Override
    public Page<TreeNodeDTO> searchNodesWithDetails(String searchTerm, SearchNodesRequest request, Pageable pageable) {
        logger.info("Enhanced search with term: '{}' and filters", searchTerm);
        
        try {
            Page<TreeNodes> nodesPage = projectNodesRepository.searchNodesWithFilters(
                searchTerm.trim().isEmpty() ? null : searchTerm,
                request.getProjectId(),
                request.getNodeTypeId(),
                request.getStatus(),
                request.getPriority(),
                true,
                pageable
            );
            
            return nodesPage.map(node -> {
                TreeNodeDTO dto = mapEntityToDto(node);
                
                // Add breadcrumb paths if requested
                if (request.getIncludePaths()) {
                    dto = enrichWithBreadcrumbPath(dto, node);
                }
                
                // Add stakeholder assignments if requested
                if (request.getIncludeStakeholders()) {
                    dto = enrichWithStakeholders(dto, node.getRecCode());
                }
                
                // Add custom properties if requested
                if (request.getIncludeProperties()) {
                    dto = enrichWithProperties(dto, node.getRecCode());
                }
                
                return dto;
            });
            
        } catch (Exception e) {
            logger.error("Error in enhanced search", e);
            throw new ServerErrorException("Failed to perform enhanced search");
        }
    }

    // Helper method to enrich DTO with breadcrumb path
    private TreeNodeDTO enrichWithBreadcrumbPath(TreeNodeDTO dto, TreeNodes node) {
        try {
            if (node.getTreePath() != null && !node.getTreePath().isEmpty()) {
                List<TreeNodeDTO> breadcrumbs = buildBreadcrumbPath(node.getTreePath());
                // Add breadcrumbs as a custom property or extend DTO
                Map<String, Object> customProps = dto.getCustomProperties();
                if (customProps == null) {
                    customProps = new HashMap<>();
                    dto.setCustomProperties(customProps);
                }
                customProps.put("breadcrumbPath", breadcrumbs);
            }
        } catch (Exception e) {
            logger.warn("Failed to build breadcrumb path for node: {}", node.getRecCode(), e);
        }
        return dto;
    }

    // Helper method to enrich DTO with stakeholder assignments
    private TreeNodeDTO enrichWithStakeholders(TreeNodeDTO dto, String nodeId) {
        try {
            // This would integrate with stakeholder service
            // For now, we'll simulate the data structure expected by frontend
            List<Map<String, Object>> stakeholders = getStakeholderAssignmentsForNode(nodeId);
            
            Map<String, Object> customProps = dto.getCustomProperties();
            if (customProps == null) {
                customProps = new HashMap<>();
                dto.setCustomProperties(customProps);
            }
            customProps.put("stakeholders", stakeholders);
            
        } catch (Exception e) {
            logger.warn("Failed to load stakeholders for node: {}", nodeId, e);
        }
        return dto;
    }

    // Helper method to enrich DTO with custom properties
    private TreeNodeDTO enrichWithProperties(TreeNodeDTO dto, String nodeId) {
        try {
            // Load additional properties from NodeProperties table if exists
            Map<String, Object> additionalProps = getAdditionalPropertiesForNode(nodeId);
            
            Map<String, Object> customProps = dto.getCustomProperties();
            if (customProps == null) {
                customProps = new HashMap<>();
            }
            customProps.putAll(additionalProps);
            dto.setCustomProperties(customProps);
            
        } catch (Exception e) {
            logger.warn("Failed to load properties for node: {}", nodeId, e);
        }
        return dto;
    }

    // Helper method to build breadcrumb path from tree path
    private List<TreeNodeDTO> buildBreadcrumbPath(String treePath) {
        List<TreeNodeDTO> breadcrumbs = new ArrayList<>();
        
        try {
            // Parse tree path (format: /rootId/parentId/grandparentId/)
            String[] pathParts = treePath.split("/");
            
            for (String nodeId : pathParts) {
                if (nodeId != null && !nodeId.trim().isEmpty()) {
                    Optional<TreeNodes> nodeOpt = projectNodesRepository.findById(nodeId);
                    if (nodeOpt.isPresent() && nodeOpt.get().getActiveFlag()) {
                        TreeNodeDTO breadcrumb = new TreeNodeDTO();
                        breadcrumb.setRecCode(nodeOpt.get().getRecCode());
                        breadcrumb.setNodeName(nodeOpt.get().getNodeName());
                        breadcrumb.setNodeTypeName(nodeOpt.get().getNodeType().getTypeName());
                        breadcrumbs.add(breadcrumb);
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Error building breadcrumb path from: {}", treePath, e);
        }
        
        return breadcrumbs;
    }

    // Simulated stakeholder assignments (would integrate with actual stakeholder service)
    private List<Map<String, Object>> getStakeholderAssignmentsForNode(String nodeId) {
        // This would be replaced with actual stakeholder service call
        // stakeholderService.getActiveAssignmentsForNode(nodeId)
        return new ArrayList<>();
    }

    // Get additional properties for a node
    private Map<String, Object> getAdditionalPropertiesForNode(String nodeId) {
        Map<String, Object> properties = new HashMap<>();
        
        try {
            // Load from NodeProperties table if it exists
            // For now, return empty map
            return properties;
        } catch (Exception e) {
            logger.warn("Failed to load additional properties for node: {}", nodeId, e);
            return properties;
        }
    }

    // Batch operation helper methods

    /**
     * Optimize bulk create by using batch inserts where possible
     */
    @SuppressWarnings("unused")
	private void optimizedBulkCreate(List<BulkNodeCreateItem> nodes) {
        // Group nodes by type for batch processing
        Map<String, List<BulkNodeCreateItem>> nodesByType = nodes.stream()
                .collect(Collectors.groupingBy(BulkNodeCreateItem::getNodeTypeId));
        
        for (Map.Entry<String, List<BulkNodeCreateItem>> entry : nodesByType.entrySet()) {
            String nodeTypeId = entry.getKey();
            List<BulkNodeCreateItem> typeNodes = entry.getValue();
            
            logger.info("Batch creating {} nodes of type {}", typeNodes.size(), nodeTypeId);
            
            // Process in chunks of 100 for memory efficiency
            int chunkSize = 100;
            for (int i = 0; i < typeNodes.size(); i += chunkSize) {
                int endIndex = Math.min(i + chunkSize, typeNodes.size());
                List<BulkNodeCreateItem> chunk = typeNodes.subList(i, endIndex);
                
                processBulkCreateChunk(chunk);
            }
        }
    }

    /**
     * Process a chunk of nodes for bulk create
     */
    private void processBulkCreateChunk(List<BulkNodeCreateItem> chunk) {
        List<TreeNodes> nodesToSave = new ArrayList<>();
        
        for (BulkNodeCreateItem item : chunk) {
            try {
                TreeNodes node = createNodeFromBulkItem(item);
                nodesToSave.add(node);
            } catch (Exception e) {
                logger.error("Error preparing node for bulk create: {}", item.getNodeName(), e);
                throw e;
            }
        }
        
        // Save all nodes in the chunk
        projectNodesRepository.saveAll(nodesToSave);
        
        // Handle post-processing for each node
        for (int i = 0; i < chunk.size(); i++) {
            BulkNodeCreateItem item = chunk.get(i);
            TreeNodes savedNode = nodesToSave.get(i);
            
            try {
                // Handle stakeholder assignments
                if (item.getStakeholderAssignments() != null && !item.getStakeholderAssignments().isEmpty()) {
                    createStakeholderAssignments(savedNode.getRecCode(), item.getStakeholderAssignments());
                }
                
                // Update tree paths if needed
                if (savedNode.getIsRootNode()) {
                    savedNode.setRootNode(savedNode);
                    projectNodesRepository.save(savedNode);
                }
            } catch (Exception e) {
                logger.error("Error in post-processing for node: {}", item.getNodeName(), e);
            }
        }
    }

    /**
     * Optimize bulk update by using batch queries where possible
     */
    @SuppressWarnings("unused")
	private void optimizedBulkUpdate(List<BulkNodeUpdateItem> updates) {
        // Group updates by operation type for batch processing
        Map<String, List<String>> statusUpdates = new HashMap<>();
        Map<String, List<String>> priorityUpdates = new HashMap<>();
        Map<BigDecimal, List<String>> completionUpdates = new HashMap<>();
        List<BulkNodeUpdateItem> complexUpdates = new ArrayList<>();
        
        for (BulkNodeUpdateItem item : updates) {
            boolean isBatchable = false;
            
            // Check if this is a simple status update
            if (isSimpleStatusUpdate(item)) {
                statusUpdates.computeIfAbsent(item.getStatus(), k -> new ArrayList<>()).add(item.getNodeId());
                isBatchable = true;
            }
            
            // Check if this is a simple priority update
            if (isSimplePriorityUpdate(item)) {
                priorityUpdates.computeIfAbsent(item.getPriority(), k -> new ArrayList<>()).add(item.getNodeId());
                isBatchable = true;
            }
            
            // Check if this is a simple completion update
            if (isSimpleCompletionUpdate(item)) {
                completionUpdates.computeIfAbsent(item.getCompletionPercentage(), k -> new ArrayList<>()).add(item.getNodeId());
                isBatchable = true;
            }
            
            // If not batchable, handle individually
            if (!isBatchable) {
                complexUpdates.add(item);
            }
        }
        
        // Execute batch updates
        executeBatchStatusUpdates(statusUpdates);
        executeBatchPriorityUpdates(priorityUpdates);
        executeBatchCompletionUpdates(completionUpdates);
        
        // Handle complex updates individually
        for (BulkNodeUpdateItem item : complexUpdates) {
            try {
                TreeNodes node = getNodeEntityById(item.getNodeId());
                updateNodeFromBulkItem(node, item);
                projectNodesRepository.save(node);
            } catch (Exception e) {
                logger.error("Error in complex update for node: {}", item.getNodeId(), e);
                throw e;
            }
        }
    }

    // Helper methods for batch update optimization
    private boolean isSimpleStatusUpdate(BulkNodeUpdateItem item) {
        return item.getStatus() != null &&
               item.getNodeDescription() == null &&
               item.getPriority() == null &&
               item.getCompletionPercentage() == null &&
               item.getBudgetAmount() == null &&
               item.getCustomProperties() == null &&
               item.getStakeholderAssignments() == null;
    }

    private boolean isSimplePriorityUpdate(BulkNodeUpdateItem item) {
        return item.getPriority() != null &&
               item.getNodeDescription() == null &&
               item.getStatus() == null &&
               item.getCompletionPercentage() == null &&
               item.getBudgetAmount() == null &&
               item.getCustomProperties() == null &&
               item.getStakeholderAssignments() == null;
    }

    private boolean isSimpleCompletionUpdate(BulkNodeUpdateItem item) {
        return item.getCompletionPercentage() != null &&
               item.getNodeDescription() == null &&
               item.getStatus() == null &&
               item.getPriority() == null &&
               item.getBudgetAmount() == null &&
               item.getCustomProperties() == null &&
               item.getStakeholderAssignments() == null;
    }

    private void executeBatchStatusUpdates(Map<String, List<String>> statusUpdates) {
        for (Map.Entry<String, List<String>> entry : statusUpdates.entrySet()) {
            String status = entry.getKey();
            List<String> nodeIds = entry.getValue();
            
            logger.info("Batch updating status to '{}' for {} nodes", status, nodeIds.size());
            projectNodesRepository.batchUpdateStatus(nodeIds, status);
        }
    }

    private void executeBatchPriorityUpdates(Map<String, List<String>> priorityUpdates) {
        for (Map.Entry<String, List<String>> entry : priorityUpdates.entrySet()) {
            String priority = entry.getKey();
            List<String> nodeIds = entry.getValue();
            
            logger.info("Batch updating priority to '{}' for {} nodes", priority, nodeIds.size());
            projectNodesRepository.batchUpdatePriority(nodeIds, priority);
        }
    }

    private void executeBatchCompletionUpdates(Map<BigDecimal, List<String>> completionUpdates) {
        for (Map.Entry<BigDecimal, List<String>> entry : completionUpdates.entrySet()) {
            BigDecimal completion = entry.getKey();
            List<String> nodeIds = entry.getValue();
            
            logger.info("Batch updating completion to {}% for {} nodes", completion, nodeIds.size());
            projectNodesRepository.batchUpdateCompletionPercentage(nodeIds, completion);
        }
    }

    /**
     * Handle tree path recalculation for bulk operations
     */
    @SuppressWarnings("unused")
	private void recalculateTreePathsAfterBulkOperation(List<String> affectedNodeIds) {
        logger.info("Recalculating tree paths for {} affected nodes", affectedNodeIds.size());
        
        // Find all nodes that need tree path updates
        List<TreeNodes> nodesToUpdate = projectNodesRepository.findNodesNeedingTreePathUpdate(true);
        
        for (TreeNodes node : nodesToUpdate) {
            try {
                String newTreePath = calculateTreePath(node);
                Integer newTreeLevel = calculateTreeLevel(node);
                
                projectNodesRepository.updateTreePathAndLevel(node.getRecCode(), newTreePath, newTreeLevel);
            } catch (Exception e) {
                logger.error("Error updating tree path for node: {}", node.getRecCode(), e);
            }
        }
    }

    /**
     * Calculate tree path for a node
     */
    private String calculateTreePath(TreeNodes node) {
        if (node.getParentNode() == null) {
            return "/" + node.getRecCode() + "/";
        }
        
        List<String> pathParts = new ArrayList<>();
        TreeNodes current = node;
        
        while (current != null && pathParts.size() < 50) { // Prevent infinite loops
            pathParts.add(0, current.getRecCode());
            current = current.getParentNode();
        }
        
        return "/" + String.join("/", pathParts) + "/";
    }

    /**
     * Calculate tree level for a node
     */
    private Integer calculateTreeLevel(TreeNodes node) {
        int level = 0;
        TreeNodes current = node.getParentNode();
        
        while (current != null && level < 50) { // Prevent infinite loops
            level++;
            current = current.getParentNode();
        }
        
        return level;
    }

    /**
     * Get bulk operation performance metrics
     */
    public BulkOperationMetrics getBulkOperationMetrics(String operationType, Long startTime) {
        BulkOperationMetrics metrics = new BulkOperationMetrics();
        metrics.setOperationType(operationType);
        metrics.setStartTime(startTime);
        metrics.setEndTime(System.currentTimeMillis());
        metrics.setDurationMs(metrics.getEndTime() - metrics.getStartTime());
        
        // Add memory usage if needed
        Runtime runtime = Runtime.getRuntime();
        metrics.setMemoryUsedMB((runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024);
        
        return metrics;
    }
    
    @Transactional
    public BulkOperationResult<TreeNodeDTO> bulkCreateNodes(BulkNodeCreateRequest request) {
        logger.info("Starting bulk create for {} nodes", request.getNodes().size());
        
        BulkOperationResult<TreeNodeDTO> result = new BulkOperationResult<>();
        List<TreeNodeDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            // Validate all nodes first
            for (BulkNodeCreateItem item : request.getNodes()) {
                try {
                    validateBulkCreateItem(item);
                } catch (Exception e) {
                    errors.add(new BulkOperationError(
                        item.getRecCode(), 
                        item.getNodeName(),
                        "VALIDATION_ERROR", 
                        e.getMessage()
                    ));
                }
            }
            
            // If there are validation errors, return early
            if (!errors.isEmpty()) {
                result.setSuccess(false);
                result.setTotalProcessed(request.getNodes().size());
                result.setSuccessCount(0);
                result.setFailureCount(errors.size());
                result.setErrors(errors);
                result.setMessage("Validation failed for " + errors.size() + " items");
                return result;
            }
            
            // Process nodes in order - parents before children
            List<BulkNodeCreateItem> sortedNodes = sortNodesByHierarchy(request.getNodes());
            
            for (BulkNodeCreateItem item : sortedNodes) {
                try {
                    TreeNodes node = createNodeFromBulkItem(item);
                    TreeNodes savedNode = projectNodesRepository.save(node);
                    
                    // Update root node reference for root nodes
                    if (savedNode.getIsRootNode()) {
                        savedNode.setRootNode(savedNode);
                        savedNode = projectNodesRepository.save(savedNode);
                    }
                    
                    // Handle stakeholder assignments
                    if (item.getStakeholderAssignments() != null && !item.getStakeholderAssignments().isEmpty()) {
                        createStakeholderAssignments(savedNode.getRecCode(), item.getStakeholderAssignments());
                    }
                    
                    successItems.add(mapEntityToDto(savedNode));
                    
                } catch (Exception e) {
                    logger.error("Error creating node: {}", item.getNodeName(), e);
                    errors.add(new BulkOperationError(
                        item.getRecCode(),
                        item.getNodeName(),
                        "CREATION_ERROR",
                        e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getNodes().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Created %d of %d nodes successfully", 
                                           successItems.size(), request.getNodes().size()));
            
            logger.info("Bulk create completed: {} success, {} errors", 
                       successItems.size(), errors.size());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk create operation failed", e);
            throw new ServerErrorException("Bulk create operation failed: " + e.getMessage());
        }
    }

    @Transactional
    public BulkOperationResult<TreeNodeDTO> bulkUpdateNodes(BulkNodeUpdateRequest request) {
        logger.info("Starting bulk update for {} nodes", request.getUpdates().size());
        
        BulkOperationResult<TreeNodeDTO> result = new BulkOperationResult<>();
        List<TreeNodeDTO> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            for (BulkNodeUpdateItem item : request.getUpdates()) {
                try {
                    TreeNodes node = getNodeEntityById(item.getNodeId());
                    
                    // Update fields
                    updateNodeFromBulkItem(node, item);
                    
                    TreeNodes updatedNode = projectNodesRepository.save(node);
                    
                    // Handle stakeholder assignments
                    if (item.getStakeholderAssignments() != null) {
                        updateStakeholderAssignments(node.getRecCode(), item.getStakeholderAssignments());
                    }
                    
                    // Recalculate parent progress if completion changed
                    if (item.getCompletionPercentage() != null) {
                        recalculateParentProgress(node.getRecCode());
                    }
                    
                    successItems.add(mapEntityToDto(updatedNode));
                    
                } catch (Exception e) {
                    logger.error("Error updating node: {}", item.getNodeId(), e);
                    errors.add(new BulkOperationError(
                        item.getNodeId(),
                        "Unknown",
                        "UPDATE_ERROR",
                        e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getUpdates().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Updated %d of %d nodes successfully", 
                                           successItems.size(), request.getUpdates().size()));
            
            logger.info("Bulk update completed: {} success, {} errors", 
                       successItems.size(), errors.size());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk update operation failed", e);
            throw new ServerErrorException("Bulk update operation failed: " + e.getMessage());
        }
    }

    @Transactional
    public BulkOperationResult<String> bulkDeleteNodes(BulkNodeDeleteRequest request) {
        logger.info("Starting bulk delete for {} nodes, force: {}", 
                   request.getNodeIds().size(), request.getForce());
        
        BulkOperationResult<String> result = new BulkOperationResult<>();
        List<String> successItems = new ArrayList<>();
        List<BulkOperationError> errors = new ArrayList<>();
        
        try {
            // Validate deletion first if not forced
            if (!request.getForce()) {
                BulkDeleteValidationResult validation = validateBulkDelete(request.getNodeIds());
                if (!validation.getCanDeleteAll()) {
                    for (NonDeletableNode nonDeletable : validation.getNonDeletableNodes()) {
                        errors.add(new BulkOperationError(
                            nonDeletable.getNodeId(),
                            nonDeletable.getNodeName(),
                            "CANNOT_DELETE",
                            nonDeletable.getReason()
                        ));
                    }
                }
            }
            
            // Process deletions in reverse hierarchy order (children first)
            List<String> sortedNodeIds = sortNodeIdsForDeletion(request.getNodeIds());
            
            for (String nodeId : sortedNodeIds) {
                try {
                    if (!request.getForce() && !canDeleteNode(nodeId)) {
                        TreeNodes node = getNodeEntityById(nodeId);
                        errors.add(new BulkOperationError(
                            nodeId,
                            node.getNodeName(),
                            "CANNOT_DELETE",
                            "Node has dependencies or children"
                        ));
                        continue;
                    }
                    
                    TreeNodes node = getNodeEntityById(nodeId);
                    
                    // Soft delete
                    node.setActiveFlag(false);
                    node.setUpdateUser(getCurrentUserId());
                    projectNodesRepository.save(node);
                    
                    // Also soft delete properties and assignments
                    softDeleteRelatedEntities(nodeId);
                    
                    successItems.add(nodeId);
                    
                } catch (Exception e) {
                    logger.error("Error deleting node: {}", nodeId, e);
                    errors.add(new BulkOperationError(
                        nodeId,
                        "Unknown",
                        "DELETE_ERROR",
                        e.getMessage()
                    ));
                }
            }
            
            result.setSuccess(errors.isEmpty());
            result.setTotalProcessed(request.getNodeIds().size());
            result.setSuccessCount(successItems.size());
            result.setFailureCount(errors.size());
            result.setSuccessItems(successItems);
            result.setErrors(errors);
            result.setMessage(String.format("Deleted %d of %d nodes successfully", 
                                           successItems.size(), request.getNodeIds().size()));
            
            logger.info("Bulk delete completed: {} success, {} errors", 
                       successItems.size(), errors.size());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Bulk delete operation failed", e);
            throw new ServerErrorException("Bulk delete operation failed: " + e.getMessage());
        }
    }

    public BulkDeleteValidationResult validateBulkDelete(List<String> nodeIds) {
        logger.info("Validating bulk delete for {} nodes", nodeIds.size());
        
        BulkDeleteValidationResult result = new BulkDeleteValidationResult();
        List<String> deletableNodeIds = new ArrayList<>();
        List<NonDeletableNode> nonDeletableNodes = new ArrayList<>();
        
        for (String nodeId : nodeIds) {
            try {
                TreeNodes node = getNodeEntityById(nodeId);
                
                if (canDeleteNode(nodeId)) {
                    deletableNodeIds.add(nodeId);
                } else {
                    NonDeletableNode nonDeletable = new NonDeletableNode(
                        nodeId,
                        node.getNodeName(),
                        buildNonDeletableReason(nodeId)
                    );
                    nonDeletable.setChildCount((int) projectNodesRepository
                        .countByParentNodeRecCodeAndActiveFlag(nodeId, true));
                    nonDeletable.setDependencyCount((int) nodeDependenciesRepository
                        .countDependenciesForNode(nodeId));
                    
                    nonDeletableNodes.add(nonDeletable);
                }
            } catch (Exception e) {
                nonDeletableNodes.add(new NonDeletableNode(
                    nodeId,
                    "Unknown",
                    "Node not found or inaccessible"
                ));
            }
        }
        
        result.setCanDeleteAll(nonDeletableNodes.isEmpty());
        result.setDeletableCount(deletableNodeIds.size());
        result.setNonDeletableCount(nonDeletableNodes.size());
        result.setDeletableNodeIds(deletableNodeIds);
        result.setNonDeletableNodes(nonDeletableNodes);
        result.setMessage(String.format("%d nodes can be deleted, %d cannot be deleted", 
                                       deletableNodeIds.size(), nonDeletableNodes.size()));
        
        return result;
    }

    // Helper methods

    private void validateBulkCreateItem(BulkNodeCreateItem item) {
        // Validate node type
        if (!nodeTypesRepository.existsById(item.getNodeTypeId())) {
            throw new ResourceNotFoundException("NodeType", item.getNodeTypeId());
        }
        
        // Validate parent node if specified
        if (item.getParentNodeId() != null) {
            @SuppressWarnings("unused")
			TreeNodes parent = projectNodesRepository.findById(item.getParentNodeId())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", item.getParentNodeId()));
            
            // Check name uniqueness at same level
            if (projectNodesRepository.existsByParentAndName(
                    item.getParentNodeId(), item.getNodeName(), "")) {
                throw new DuplicateResourceException("Node", "name", item.getNodeName());
            }
        }
        
        // Validate tree category for root nodes
        if (item.getParentNodeId() == null && item.getTreeCategoryId() == null) {
            throw new ValidationException("Tree category is required for root nodes");
        }
        
        if (item.getTreeCategoryId() != null && 
            !treeCategoriesRepository.existsById(item.getTreeCategoryId())) {
            throw new ResourceNotFoundException("TreeCategory", item.getTreeCategoryId());
        }
        
        // Validate project manager if specified
        if (item.getProjectManagerId() != null && 
            !userRepository.existsById(item.getProjectManagerId())) {
            throw new ResourceNotFoundException("User", item.getProjectManagerId());
        }
    }

    private List<BulkNodeCreateItem> sortNodesByHierarchy(List<BulkNodeCreateItem> nodes) {
        // Sort nodes so parents are processed before children
        // Root nodes (no parent) first, then by hierarchy level
        return nodes.stream()
                .sorted((a, b) -> {
                    // Root nodes first
                    if (a.getParentNodeId() == null && b.getParentNodeId() != null) return -1;
                    if (a.getParentNodeId() != null && b.getParentNodeId() == null) return 1;
                    
                    // Both root or both non-root, maintain original order
                    return 0;
                })
                .collect(Collectors.toList());
    }

    private List<String> sortNodeIdsForDeletion(List<String> nodeIds) {
        // Sort nodes in reverse hierarchy order (children first)
        List<TreeNodes> nodes = projectNodesRepository.findAllById(nodeIds)
                .stream()
                .filter(n -> n.getActiveFlag())
                .collect(Collectors.toList());
        
        return nodes.stream()
                .sorted((a, b) -> Integer.compare(b.getTreeLevel(), a.getTreeLevel()))
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toList());
    }

    private TreeNodes createNodeFromBulkItem(BulkNodeCreateItem item) {
        TreeNodes node = new TreeNodes();
        node.setRecCode(item.getRecCode());
        
        // Set node type
        NodeTypes nodeType = nodeTypesRepository.findById(item.getNodeTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("NodeType", item.getNodeTypeId()));
        node.setNodeType(nodeType);
        
        // Set basic properties
        node.setNodeName(item.getNodeName());
        node.setNodeDescription(item.getNodeDescription());
        node.setNodeOrder(item.getNodeOrder() != null ? item.getNodeOrder() : 0);
        
        // Handle parent/root setup
        if (item.getParentNodeId() != null) {
            TreeNodes parent = projectNodesRepository.findById(item.getParentNodeId())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeNode", item.getParentNodeId()));
            node.setParentNode(parent);
            node.setRootNode(parent.getRootNode());
            node.setIsRootNode(false);
            
            // Calculate tree path and level using Java logic
            node.setTreePath(calculateTreePath(item.getParentNodeId()));
            node.setTreeLevel(calculateTreeLevel(item.getParentNodeId()));
            
        } else {
            // Root node setup
            TreeCategories treeCategory = treeCategoriesRepository.findById(item.getTreeCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("TreeCategory", item.getTreeCategoryId()));
            node.setTreeCategory(treeCategory);
            node.setIsRootNode(true);
            node.setProjectType(item.getProjectType());
            node.setProjectLocation(item.getProjectLocation());
            node.setCurrency(item.getCurrency() != null ? item.getCurrency() : "INR");
            
            // Root nodes have empty tree path and level 0
            node.setTreePath("[]");
            node.setTreeLevel(0);
            
            if (item.getProjectManagerId() != null) {
                User projectManager = userRepository.findById(item.getProjectManagerId())
                        .orElseThrow(() -> new ResourceNotFoundException("User", item.getProjectManagerId()));
                node.setProjectManager(projectManager);
            }
        }
        
        // Set dates and status
        node.setStartDate(item.getStartDate());
        node.setEndDate(item.getEndDate());
        node.setStatus(item.getStatus() != null ? item.getStatus() : AppConstants.STATUS_NOT_STARTED);
        node.setPriority(item.getPriority() != null ? item.getPriority() : AppConstants.PRIORITY_MEDIUM);
        node.setBudgetAmount(item.getBudgetAmount() != null ? item.getBudgetAmount() : BigDecimal.ZERO);
        node.setCompletionPercentage(item.getCompletionPercentage() != null ? 
                                    item.getCompletionPercentage() : BigDecimal.ZERO);
        
        // Set audit fields
        node.setInsertUser(getCurrentUserId());
        
        // Set custom properties
        if (item.getCustomProperties() != null) {
            node.setCustomProperties(convertMapToJson(item.getCustomProperties()));
        }
        
        return node;
    }
    
    private void updateNodeFromBulkItem(TreeNodes node, BulkNodeUpdateItem item) {
        if (item.getNodeDescription() != null) {
            node.setNodeDescription(item.getNodeDescription());
        }
        if (item.getNodeOrder() != null) {
            node.setNodeOrder(item.getNodeOrder());
        }
        if (item.getProjectType() != null && node.getIsRootNode()) {
            node.setProjectType(item.getProjectType());
        }
        if (item.getProjectLocation() != null && node.getIsRootNode()) {
            node.setProjectLocation(item.getProjectLocation());
        }
        if (item.getCurrency() != null) {
            node.setCurrency(item.getCurrency());
        }
        if (item.getCompletionPercentage() != null) {
            node.setCompletionPercentage(item.getCompletionPercentage());
        }
        if (item.getStartDate() != null) {
            node.setStartDate(item.getStartDate());
        }
        if (item.getEndDate() != null) {
            node.setEndDate(item.getEndDate());
        }
        if (item.getStatus() != null) {
            node.setStatus(item.getStatus());
        }
        if (item.getPriority() != null) {
            node.setPriority(item.getPriority());
        }
        if (item.getBudgetAmount() != null) {
            node.setBudgetAmount(item.getBudgetAmount());
        }
        if (item.getCustomProperties() != null) {
            node.setCustomProperties(convertMapToJson(item.getCustomProperties()));
        }
        
        // Update project manager if specified and is root node
        if (item.getProjectManagerId() != null && node.getIsRootNode()) {
            User projectManager = userRepository.findById(item.getProjectManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", item.getProjectManagerId()));
            node.setProjectManager(projectManager);
        }
        
        node.setUpdateUser(getCurrentUserId());
    }

    private void createStakeholderAssignments(String nodeId, List<StakeholderAssignmentDTO> assignments) {
        // This would be implemented with stakeholder service
        // For now, just log the operation
        logger.info("Creating {} stakeholder assignments for node {}", assignments.size(), nodeId);
    }

    private void updateStakeholderAssignments(String nodeId, List<StakeholderAssignmentDTO> assignments) {
        // This would be implemented with stakeholder service
        // For now, just log the operation
        logger.info("Updating stakeholder assignments for node {}", nodeId);
    }

    private void softDeleteRelatedEntities(String nodeId) {
        // Soft delete properties
        nodePropertiesRepository.softDeleteByNodeId(nodeId);
        
        // Additional cleanup for other related entities can be added here
        logger.info("Soft deleted related entities for node {}", nodeId);
    }

    private String buildNonDeletableReason(String nodeId) {
        List<String> reasons = new ArrayList<>();
        
        long childCount = projectNodesRepository.countByParentNodeRecCodeAndActiveFlag(nodeId, true);
        if (childCount > 0) {
            reasons.add(childCount + " child node(s)");
        }
        
        long depCount = nodeDependenciesRepository.countDependenciesForNode(nodeId);
        if (depCount > 0) {
            reasons.add(depCount + " active dependenc(ies)");
        }
        
        if (reasons.isEmpty()) {
            return "Unknown reason";
        }
        
        return "Has " + String.join(" and ", reasons);
    }
    
    @Override
    @Transactional
    public void moveNode(String nodeId, String newParentNodeId) {
        logger.info("Moving node {} to new parent {}", nodeId, newParentNodeId);
        
        try {
            // Get the node to move
            TreeNodes nodeToMove = getNodeEntityById(nodeId);
            TreeNodes oldParent = nodeToMove.getParentNode();
            
            // Store parent IDs for async progress recalculation
            String oldParentId = oldParent != null ? oldParent.getRecCode() : null;
            
            // Validate the move operation
            validateMoveOperation(nodeToMove, newParentNodeId);
            
            // Get new parent node (null for root)
            TreeNodes newParent = null;
            if (newParentNodeId != null) {
                newParent = getNodeEntityById(newParentNodeId);
            }
            
            // Store old root for comparison
            TreeNodes oldRootNode = nodeToMove.getRootNode();
            TreeNodes newRootNode = newParent != null ? newParent.getRootNode() : nodeToMove;
            
            // Update the node's parent relationship FIRST (without tree path updates)
            nodeToMove.setParentNode(newParent);
            nodeToMove.setUpdateUser(getCurrentUserId());
            
            // Handle root node changes
            if (newParent == null) {
                nodeToMove.setIsRootNode(true);
                nodeToMove.setRootNode(nodeToMove); // Will be updated below
                
                // Set default tree category if not already set
                if (nodeToMove.getTreeCategory() == null) {
                    List<TreeCategories> categories = treeCategoriesRepository.findAllActive(true);
                    if (!categories.isEmpty()) {
                        nodeToMove.setTreeCategory(categories.get(0));
                    }
                }
            } else {
                nodeToMove.setIsRootNode(false);
                nodeToMove.setRootNode(newRootNode);
                nodeToMove.setTreeCategory(null); // Only root nodes have tree categories
            }
            
            // Save the basic move operation first
            projectNodesRepository.save(nodeToMove);
            
            // Now calculate and update tree paths using our Java logic
            updateTreePaths(nodeId, newParentNodeId);
            
            // If moving to a different project (different root), update all descendants
            if (oldRootNode != null && !oldRootNode.getRecCode().equals(newRootNode.getRecCode())) {
                updateDescendantsRootNode(nodeId, newRootNode);
            }
            
            logger.info("Successfully moved node {} to new parent {}", nodeId, newParentNodeId);
            
            // Schedule async progress recalculation after transaction commits
            CompletableFuture.runAsync(() -> {
                recalculateProgressAsync(oldParentId, newParentNodeId, nodeId);
            });
            
        } catch (ValidationException | ResourceNotFoundException | BusinessException e) {
            logger.error("Move operation validation failed: {}", e.getMessage());
            throw e; // Re-throw known exceptions
        } catch (Exception e) {
            logger.error("Unexpected error moving node {} to parent {}: {}", nodeId, newParentNodeId, e.getMessage(), e);
            throw new ServerErrorException("Failed to move node: " + e.getMessage());
        }
    }
    
    /**
     * Validate move operation before executing
     * @param nodeToMove Node being moved
     * @param newParentNodeId New parent ID
     */
    private void validateMoveOperation(TreeNodes nodeToMove, String newParentNodeId) {
        // Cannot move node to itself
        if (nodeToMove.getRecCode().equals(newParentNodeId)) {
            throw new ValidationException("Cannot move node to itself");
        }
        
        // Cannot move to current parent (no-op)
        String currentParentId = nodeToMove.getParentNode() != null ? 
            nodeToMove.getParentNode().getRecCode() : null;
        if (Objects.equals(currentParentId, newParentNodeId)) {
            throw new ValidationException("Node is already under this parent");
        }
        
        // Cannot move to a descendant (would create circular reference)
        if (newParentNodeId != null && isDescendantNode(newParentNodeId, nodeToMove.getRecCode())) {
            throw new ValidationException("Cannot move node to its own descendant - would create circular reference");
        }
        
        // If moving to root level, ensure we have tree categories available
        if (newParentNodeId == null) {
            List<TreeCategories> categories = treeCategoriesRepository.findAllActive(true);
            if (categories.isEmpty()) {
                throw new ValidationException("No active tree categories available for root level nodes");
            }
        }
    }
    
    /**
     * Check if targetNodeId is a descendant of ancestorNodeId
     * @param targetNodeId Potential descendant
     * @param ancestorNodeId Potential ancestor
     * @return true if targetNodeId is a descendant of ancestorNodeId
     */
    private boolean isDescendantNode(String targetNodeId, String ancestorNodeId) {
        try {
            Optional<TreeNodes> targetNodeOpt = projectNodesRepository.findById(targetNodeId);
            if (!targetNodeOpt.isPresent() || !targetNodeOpt.get().getActiveFlag()) {
                return false;
            }
            
            TreeNodes currentNode = targetNodeOpt.get();
            Set<String> visitedNodes = new HashSet<>();
            int maxDepth = 50; // Prevent infinite loops
            int depth = 0;
            
            while (currentNode.getParentNode() != null && depth < maxDepth) {
                String parentId = currentNode.getParentNode().getRecCode();
                
                // Check for circular reference in existing data
                if (visitedNodes.contains(parentId)) {
                    logger.warn("Circular reference detected in existing data for node {}", targetNodeId);
                    break;
                }
                visitedNodes.add(parentId);
                
                // Check if we found the ancestor
                if (parentId.equals(ancestorNodeId)) {
                    return true;
                }
                
                // Move up the tree
                currentNode = currentNode.getParentNode();
                depth++;
            }
            
            return false;
            
        } catch (Exception e) {
            logger.error("Error checking descendant relationship between {} and {}: {}", 
                        targetNodeId, ancestorNodeId, e.getMessage());
            return false; // Conservative approach - assume not descendant if error
        }
    }


    /**
     * Update root node for all descendants when moving between projects
     */
    private void updateDescendantsRootNode(String nodeId, TreeNodes newRootNode) {
        logger.info("Updating root node for descendants of {}", nodeId);
        
        // Get all descendants using a separate query to avoid trigger conflicts
        List<TreeNodes> descendants = projectNodesRepository.findDescendants(nodeId, true);
        
        if (!descendants.isEmpty()) {
            // Extract node IDs
            List<String> descendantIds = descendants.stream()
                    .map(TreeNodes::getRecCode)
                    .collect(Collectors.toList());
            
            // Batch update root node for all descendants
            projectNodesRepository.updateRootNodeForNodes(descendantIds, newRootNode, getCurrentUserId());
            
            logger.info("Updated root node for {} descendants", descendants.size());
        }
    }

    /**
     * Asynchronously recalculate progress for affected parent nodes
     */
    @Async("progressCalculationExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recalculateProgressAsync(String oldParentId, String newParentId, String movedNodeId) {
        try {
            logger.info("Starting async progress recalculation for parents: old={}, new={}", oldParentId, newParentId);
            
            // Small delay to ensure main transaction is fully committed
            Thread.sleep(100);
            
            // Recalculate progress for old parent (if exists)
            if (oldParentId != null) {
                try {
                    recalculateParentProgress(oldParentId);
                    logger.debug("Recalculated progress for old parent: {}", oldParentId);
                } catch (Exception e) {
                    logger.error("Error recalculating progress for old parent {}: {}", oldParentId, e.getMessage());
                }
            }
            
            // Recalculate progress for new parent (if exists)
            if (newParentId != null) {
                try {
                    recalculateParentProgress(newParentId);
                    logger.debug("Recalculated progress for new parent: {}", newParentId);
                } catch (Exception e) {
                    logger.error("Error recalculating progress for new parent {}: {}", newParentId, e.getMessage());
                }
            }
            
            logger.info("Completed async progress recalculation for moved node {}", movedNodeId);
            
        } catch (Exception e) {
            logger.error("Error in async progress recalculation for moved node {}: {}", movedNodeId, e.getMessage(), e);
        }
    }
    
    /**
     * Calculate and update tree path for a node and all its descendants
     * @param nodeId Node ID to update
     * @param newParentId New parent node ID (can be null for root)
     */
    @Transactional
    public void updateTreePaths(String nodeId, String newParentId) {
        try {
            TreeNodes node = getNodeEntityById(nodeId);
            
            // Calculate new tree path and level for the moved node
            String newTreePath = calculateTreePath(newParentId);
            Integer newTreeLevel = calculateTreeLevel(newParentId);
            TreeNodes newRootNode = findRootNode(newParentId);
            
            // Update the moved node
            node.setTreePath(newTreePath);
            node.setTreeLevel(newTreeLevel);
            node.setRootNode(newRootNode);
            
            // If moving to different project, update tree category
            if (newParentId == null) {
                // Moving to root level - needs tree category
                if (node.getTreeCategory() == null) {
                    List<TreeCategories> categories = treeCategoriesRepository.findAllActive(true);
                    if (!categories.isEmpty()) {
                        node.setTreeCategory(categories.get(0));
                    }
                }
            } else {
                // Moving under another node - clear tree category
                node.setTreeCategory(null);
            }
            
            projectNodesRepository.save(node);
            
            // Update all descendants recursively
            updateDescendantTreePaths(nodeId, newTreePath, newTreeLevel, newRootNode);
            
            logger.info("Successfully updated tree paths for node {} and its descendants", nodeId);
            
        } catch (Exception e) {
            logger.error("Failed to update tree paths for node {}: {}", nodeId, e.getMessage(), e);
            throw new ServerErrorException("Failed to update tree paths: " + e.getMessage());
        }
    }

    /**
     * Calculate tree path JSON for a node based on its parent
     * @param parentNodeId Parent node ID (null for root)
     * @return JSON string representing the tree path
     */
    private String calculateTreePath(String parentNodeId) {
        if (parentNodeId == null) {
            return "[]"; // Root node has empty path
        }
        
        try {
            List<Map<String, Object>> pathNodes = new ArrayList<>();
            
            // Build path by traversing up from parent
            String currentNodeId = parentNodeId;
            int maxDepth = 50; // Prevent infinite loops
            int depth = 0;
            
            while (currentNodeId != null && depth < maxDepth) {
                Optional<TreeNodes> nodeOpt = projectNodesRepository.findById(currentNodeId);
                if (nodeOpt.isPresent() && nodeOpt.get().getActiveFlag()) {
                    TreeNodes currentNode = nodeOpt.get();
                    
                    // Add to front of list (building path from leaf to root)
                    Map<String, Object> pathNode = new HashMap<>();
                    pathNode.put("recCode", currentNode.getRecCode());
                    pathNode.put("nodeName", currentNode.getNodeName());
                    pathNode.put("parentNodeId", 
                        currentNode.getParentNode() != null ? currentNode.getParentNode().getRecCode() : null);
                    
                    pathNodes.add(0, pathNode); // Add to front
                    
                    // Move to parent
                    currentNodeId = currentNode.getParentNode() != null ? 
                        currentNode.getParentNode().getRecCode() : null;
                } else {
                    break; // Invalid node, stop traversal
                }
                depth++;
            }
            
            // Convert to JSON string
            return objectMapper.writeValueAsString(pathNodes);
            
        } catch (Exception e) {
            logger.error("Error calculating tree path for parent {}: {}", parentNodeId, e.getMessage());
            return "[]"; // Fallback to empty path
        }
    }

    /**
     * Calculate tree level based on parent
     * @param parentNodeId Parent node ID (null for root)
     * @return Tree level (0 for root)
     */
    private Integer calculateTreeLevel(String parentNodeId) {
        if (parentNodeId == null) {
            return 0; // Root level
        }
        
        try {
            Optional<TreeNodes> parentOpt = projectNodesRepository.findById(parentNodeId);
            if (parentOpt.isPresent() && parentOpt.get().getActiveFlag()) {
                return parentOpt.get().getTreeLevel() + 1;
            }
        } catch (Exception e) {
            logger.error("Error calculating tree level for parent {}: {}", parentNodeId, e.getMessage());
        }
        
        return 0; // Fallback to root level
    }

    /**
     * Find root node for a given node
     * @param nodeId Node ID (can be null)
     * @return Root node
     */
    private TreeNodes findRootNode(String nodeId) {
        if (nodeId == null) {
            return null; // Will be set to self for root nodes
        }
        
        try {
            Optional<TreeNodes> nodeOpt = projectNodesRepository.findById(nodeId);
            if (nodeOpt.isPresent() && nodeOpt.get().getActiveFlag()) {
                TreeNodes node = nodeOpt.get();
                return node.getRootNode(); // Use existing root node reference
            }
        } catch (Exception e) {
            logger.error("Error finding root node for {}: {}", nodeId, e.getMessage());
        }
        
        return null;
    }

    /**
     * Update tree paths for all descendants of a node
     * @param parentNodeId Parent node ID
     * @param parentTreePath Parent's tree path
     * @param parentTreeLevel Parent's tree level
     * @param rootNode Root node reference
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateDescendantTreePaths(String parentNodeId, String parentTreePath, 
                                         Integer parentTreeLevel, TreeNodes rootNode) {
        try {
            // Get all direct children
            List<TreeNodes> children = projectNodesRepository
                .findByParentNodeRecCodeAndActiveFlagOrderByNodeName(parentNodeId, true);
            
            for (TreeNodes child : children) {
                // Calculate child's new tree path
                String childTreePath = calculateChildTreePath(parentTreePath, parentNodeId, 
                    child.getParentNode().getNodeName());
                Integer childTreeLevel = parentTreeLevel + 1;
                
                // Update child
                child.setTreePath(childTreePath);
                child.setTreeLevel(childTreeLevel);
                child.setRootNode(rootNode);
                projectNodesRepository.save(child);
                
                // Recursively update grandchildren
                updateDescendantTreePaths(child.getRecCode(), childTreePath, childTreeLevel, rootNode);
            }
            
        } catch (Exception e) {
            logger.error("Error updating descendant tree paths for parent {}: {}", parentNodeId, e.getMessage());
            throw new ServerErrorException("Failed to update descendant tree paths: " + e.getMessage());
        }
    }

    /**
     * Calculate tree path for a child node
     * @param parentTreePath Parent's tree path JSON
     * @param parentNodeId Parent node ID
     * @param parentNodeName Parent node name
     * @return Child's tree path JSON
     */
    private String calculateChildTreePath(String parentTreePath, String parentNodeId, String parentNodeName) {
        try {
            List<Map<String, Object>> pathNodes = new ArrayList<>();
            
            // Parse parent's path
            if (parentTreePath != null && !parentTreePath.equals("[]")) {
                TypeReference<List<Map<String, Object>>> typeRef = new TypeReference<List<Map<String, Object>>>() {};
                pathNodes = objectMapper.readValue(parentTreePath, typeRef);
            }
            
            // Add parent to path
            Map<String, Object> parentPathNode = new HashMap<>();
            parentPathNode.put("recCode", parentNodeId);
            parentPathNode.put("nodeName", parentNodeName);
            
            // Find parent's parent for parentNodeId field
            if (!pathNodes.isEmpty()) {
                Map<String, Object> grandParent = pathNodes.get(pathNodes.size() - 1);
                parentPathNode.put("parentNodeId", grandParent.get("recCode"));
            } else {
                parentPathNode.put("parentNodeId", null); // Parent is root
            }
            
            pathNodes.add(parentPathNode);
            
            return objectMapper.writeValueAsString(pathNodes);
            
        } catch (Exception e) {
            logger.error("Error calculating child tree path: {}", e.getMessage());
            return "[]"; // Fallback
        }
    }
}