package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.model.NodeAssignments;
import com.heptanesia.gorealla.model.TreeNodes;
import com.heptanesia.gorealla.repository.NodeAssignmentsRepository;
import com.heptanesia.gorealla.repository.TreeNodesRepository;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionService {
    
    private static final Logger logger = LoggerFactory.getLogger(PermissionService.class);
    
    @Autowired
    private NodeAssignmentsRepository nodeAssignmentsRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    /**
     * Check if current user can modify a specific node
     */
    public boolean canModifyNode(String nodeId) {
        CustomUserPrincipal principal = getCurrentUser();
        if (principal == null) {
            return false;
        }
        
        return canModifyNode(nodeId, principal.getId(), principal.getUserType(), principal.getRole());
    }
    
    /**
     * Check if user can modify node (with explicit parameters)
     */
    public boolean canModifyNode(String nodeId, String userId, String userType, String role) {
        logger.debug("Checking modify permission for user {} on node {}", userId, nodeId);
        
        // Admin can do everything
        if (isAdmin(role, userType)) {
            return true;
        }
        
        // Check if user/stakeholder is assigned to this node or any parent node
        if (isAssignedToNodeOrParent(nodeId, userId, userType)) {
            return true;
        }
        
        // ProjectManager can modify nodes in their projects
        if (isProjectManager(role, userType)) {
            return isProjectManager(nodeId, userId);
        }
        
        return false;
    }
    
    /**
     * Check if current user can view a specific node
     */
    public boolean canViewNode(String nodeId) {
        CustomUserPrincipal principal = getCurrentUser();
        if (principal == null) {
            return false;
        }
        
        return canViewNode(nodeId, principal.getId(), principal.getUserType(), principal.getRole());
    }
    
    /**
     * Check if user can view node (more permissive than modify)
     */
    public boolean canViewNode(String nodeId, String userId, String userType, String role) {
        // Admin can see everything
        if (isAdmin(role, userType)) {
            return true;
        }
        
        // ProjectManager can see all nodes in their projects
        if (isProjectManager(role, userType) && isProjectManager(nodeId, userId)) {
            return true;
        }
        
        // Anyone assigned to the project can view the entire tree
        if (isAssignedToProject(nodeId, userId, userType)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Get all node IDs that user can modify
     */
    public Set<String> getModifiableNodeIds(String userId, String userType, String role) {
        if (isAdmin(role, userType)) {
            return projectNodesRepository.findAll().stream()
                    .filter(TreeNodes::getActiveFlag)
                    .map(TreeNodes::getRecCode)
                    .collect(Collectors.toSet());
        }
        
        // Get directly assigned nodes and their children
        Set<String> assignedNodes = getAssignedNodeIds(userId, userType);
        
        // Add all child nodes of assigned nodes
        Set<String> modifiableNodes = assignedNodes.stream()
                .flatMap(nodeId -> getAllChildNodeIds(nodeId).stream())
                .collect(Collectors.toSet());
        
        modifiableNodes.addAll(assignedNodes);
        
        return modifiableNodes;
    }
    
    /**
     * Check if user is assigned to node or any parent node (cascading permissions)
     */
    public boolean isAssignedToNodeOrParent(String nodeId, String userId, String userType) {
        // Check direct assignment
        if (isDirectlyAssigned(nodeId, userId, userType)) {
            return true;
        }
        
        // Check parent nodes up the hierarchy
        TreeNodes node = projectNodesRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return false;
        }
        
        // Walk up the tree
        String currentNodeId = node.getParentNodeId();
        while (currentNodeId != null) {
            if (isDirectlyAssigned(currentNodeId, userId, userType)) {
                return true;
            }
            
            TreeNodes parentNode = projectNodesRepository.findById(currentNodeId).orElse(null);
            if (parentNode == null) {
                break;
            }
            currentNodeId = parentNode.getParentNodeId();
        }
        
        return false;
    }
    
    /**
     * Check if user is assigned to the project (root node)
     */
    private boolean isAssignedToProject(String nodeId, String userId, String userType) {
        TreeNodes node = projectNodesRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return false;
        }
        
        // Find root node
        String rootNodeId = node.getRootNodeId();
        if (rootNodeId == null) {
            // This node is the root
            rootNodeId = nodeId;
        }
        
        return isDirectlyAssigned(rootNodeId, userId, userType);
    }
    
    /**
     * Check direct assignment to specific node
     */
    private boolean isDirectlyAssigned(String nodeId, String userId, String userType) {
        if ("USER".equals(userType)) {
            return nodeAssignmentsRepository.existsByNodeRecCodeAndUserRecCodeAndIsActiveAndActiveFlag(
                    nodeId, userId, true, true);
        } else if ("STAKEHOLDER".equals(userType)) {
            return nodeAssignmentsRepository.existsByNodeRecCodeAndStakeholderRecCodeAndIsActiveAndActiveFlag(
                    nodeId, userId, true, true);
        }
        return false;
    }
    
    /**
     * Get all node IDs directly assigned to user
     */
    private Set<String> getAssignedNodeIds(String userId, String userType) {
        List<NodeAssignments> assignments;
        
        if ("USER".equals(userType)) {
            assignments = nodeAssignmentsRepository.findByUserRecCodeAndIsActiveAndActiveFlag(userId, true, true);
        } else {
            assignments = nodeAssignmentsRepository.findByStakeholderRecCodeAndIsActiveAndActiveFlag(userId, true, true);
        }
        
        return assignments.stream()
                .map(assignment -> assignment.getNode().getRecCode())
                .collect(Collectors.toSet());
    }
    
    /**
     * Get all child node IDs recursively
     */
    private Set<String> getAllChildNodeIds(String nodeId) {
        List<TreeNodes> children = projectNodesRepository.findByParentNodeRecCodeAndActiveFlagOrderByNodeName(nodeId, true);
        
        Set<String> allChildren = children.stream()
                .map(TreeNodes::getRecCode)
                .collect(Collectors.toSet());
        
        // Recursively get children of children
        for (TreeNodes child : children) {
            allChildren.addAll(getAllChildNodeIds(child.getRecCode()));
        }
        
        return allChildren;
    }
    
    /**
     * Check if user is project manager for this node's project
     */
    private boolean isProjectManager(String nodeId, String userId) {
        TreeNodes node = projectNodesRepository.findById(nodeId).orElse(null);
        if (node == null) {
            return false;
        }
        
        // Find root node
        String rootNodeId = node.getRootNodeId();
        if (rootNodeId != null) {
            TreeNodes rootNode = projectNodesRepository.findById(rootNodeId).orElse(null);
            return rootNode != null && userId.equals(rootNode.getProjectManagerId());
        }
        
        // This is the root node
        return userId.equals(node.getProjectManagerId());
    }
    
    // Helper methods
    private boolean isAdmin(String role, String userType) {
        return "Admin".equals(role) && "USER".equals(userType);
    }
    
    @SuppressWarnings("unused")
	private boolean isProjectManagerOld(String role, String userType) {
        return "ProjectManager".equals(role) && "USER".equals(userType);
    }
    
    private CustomUserPrincipal getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserPrincipal) {
            return (CustomUserPrincipal) auth.getPrincipal();
        }
        return null;
    }
}