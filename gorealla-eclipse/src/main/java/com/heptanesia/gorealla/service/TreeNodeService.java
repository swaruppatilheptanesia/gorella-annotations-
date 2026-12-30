package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.project.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TreeNodeService {
	/**
     * Select distinct node names for NLP (flexsearch)
     */
	List<TreeNodeDTO> getDistinctNodeNames();
	/**
	 * Hierarchical search with multiple keywords in tree path
	 * @param keywords List of keywords to search for in tree path and current node
	 * @param request Search filters and options
	 * @param pageable Pagination parameters
	 * @return Page of matching nodes with details
	 */
	Page<TreeNodeDTO> searchNodesWithPathsArray(List<String> keywords, SearchNodesRequest request, Pageable pageable);
	
	/**
	 * Move a node to a new parent
	 * @param nodeId The ID of the node to move
	 * @param newParentNodeId The ID of the new parent node (null for root)
	 */
	void moveNode(String nodeId, String newParentNodeId);
    
    // Node CRUD operations
    TreeNodeDTO createNode(CreateTreeNodeRequest request);
    TreeNodeDTO updateNode(String nodeId, TreeNodeDTO nodeDTO);
    TreeNodeDTO getNodeById(String nodeId);
    void deleteNode(String nodeId);
    
    // Project (root node) operations
    Page<TreeNodeDTO> getAllProjects(Pageable pageable);
    Page<TreeNodeDTO> getProjectsByCategory(String categoryId, Pageable pageable);
    Page<TreeNodeDTO> getProjectsByManager(String managerId, Pageable pageable);
    TreeNodeDTO createProject(CreateTreeNodeRequest request);
    
    // Tree operations
    List<TreeNodeTreeDTO> getProjectTree(String projectId);
    List<TreeNodeTreeDTO> getNodeChildren(String nodeId);
    List<TreeNodeDTO> getNodeAncestors(String nodeId);
    TreeNodeTreeDTO getNodeTreePath(String nodeId);
    
    // Node search and filtering
    Page<TreeNodeDTO> searchNodes(String searchTerm, Pageable pageable);
    List<TreeNodeDTO> getNodesByStatus(String projectId, String status);
    List<TreeNodeDTO> getCriticalNodes(String projectId, BigDecimal threshold);
    
    // Progress management
    void updateNodeProgress(String nodeId, BigDecimal completionPercentage);
    void recalculateParentProgress(String nodeId);
    Map<String, BigDecimal> getProgressSummary(String projectId);
    
    // Status management
    void updateNodeStatus(String nodeId, String status);
    boolean canChangeStatus(String nodeId, String newStatus);
    
    // Custom properties
    void updateCustomProperties(String nodeId, Map<String, Object> properties);
    Map<String, Object> getCustomProperties(String nodeId);
    
    // Validation
    boolean isNodeNameUnique(String parentId, String nodeName, String excludeId);
    boolean canDeleteNode(String nodeId);
    boolean hasChildren(String nodeId);
    
    // Tree categories and types
    List<TreeCategoryDTO> getAllTreeCategories();
    List<NodeTypeDTO> getAllNodeTypes();
    TreeCategoryDTO getTreeCategoryById(String categoryId);
    NodeTypeDTO getNodeTypeById(String typeId);
    
    // Bulk Operations
    BulkOperationResult<TreeNodeDTO> bulkCreateNodes(BulkNodeCreateRequest request);
    BulkOperationResult<TreeNodeDTO> bulkUpdateNodes(BulkNodeUpdateRequest request);
    BulkOperationResult<String> bulkDeleteNodes(BulkNodeDeleteRequest request);
    BulkDeleteValidationResult validateBulkDelete(List<String> nodeIds);
    
    // Enhanced Search
    Page<TreeNodeDTO> searchNodesWithDetails(String searchTerm, SearchNodesRequest request, Pageable pageable);
}