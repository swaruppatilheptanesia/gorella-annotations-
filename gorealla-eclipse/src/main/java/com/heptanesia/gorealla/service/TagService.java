package com.heptanesia.gorealla.service;

import com.heptanesia.gorealla.dto.tag.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface TagService {
    
    // Tag Category Management
    TagCategoryDTO createTagCategory(TagCategoryDTO tagCategoryDTO);
    TagCategoryDTO updateTagCategory(String categoryId, TagCategoryDTO tagCategoryDTO);
    TagCategoryDTO getTagCategoryById(String categoryId);
    void deleteTagCategory(String categoryId);
    List<TagCategoryDTO> getAllTagCategories();
    List<TagCategoryDTO> getTagCategoriesByType(String categoryType);
    
    // Tag Definition Management
    TagDefinitionDTO createTagDefinition(String categoryId, TagDefinitionDTO tagDefinitionDTO);
    TagDefinitionDTO updateTagDefinition(String tagId, TagDefinitionDTO tagDefinitionDTO);
    TagDefinitionDTO getTagDefinitionById(String tagId);
    void deleteTagDefinition(String tagId);
    List<TagDefinitionDTO> getTagDefinitionsByCategory(String categoryId);
    List<TagDefinitionDTO> getDefaultTags();
    List<TagDefinitionDTO> searchTagDefinitions(String searchTerm);
    
    // Tag Permission Management
    TagPermissionDTO createTagPermission(TagPermissionDTO tagPermissionDTO);
    TagPermissionDTO updateTagPermission(String permissionId, TagPermissionDTO tagPermissionDTO);
    void deleteTagPermission(String permissionId);
    List<TagPermissionDTO> getPermissionsByRole(String userRole);
    boolean hasTagPermission(String tagCategoryId, String tagDefinitionId, String userRole, String permissionType);
    
    // Node Tag Assignment
    NodeTagDTO assignTagToNode(TagAssignmentRequest request);
    void assignTagsToNodes(BulkTagAssignmentRequest request);
    void removeTagFromNode(String nodeId, String tagId);
    List<NodeTagDTO> getNodeTags(String nodeId);
    List<NodeTagDTO> getNodeTagsByType(String nodeId, String tagType);
    
    // Tag Search and Queries
    Page<NodeTagDTO> getNodesByTag(String tagId, Pageable pageable);
    Page<NodeTagDTO> getNodesByFreeFormTag(String tagValue, Pageable pageable);
    List<String> searchFreeFormTags(String searchTerm);
    List<String> findNodesWithAllTags(List<String> tagIds);
    List<String> findNodesWithAnyTags(List<String> tagIds);
    
    // Tag Analytics
    List<TagCloudDTO> getTagCloud(String tagType, int limit);
    Map<String, Long> getTagUsageStatistics(String categoryId);
    List<TagDefinitionDTO> getPopularTags(int limit);
    Map<String, Object> getTagSummaryForNode(String nodeId);
    
    // Tag Validation
    boolean isTagValueUnique(String categoryId, String tagValue);
    boolean canUserCreateTag(String userId, String categoryId);
    boolean canUserAssignTag(String userId, String tagId);
    List<String> validateTagAssignment(String nodeId, String tagId);
	Page<NodeTagDTO> getNodesByCategory(String categoryId, Pageable pageable);
	Page<NodeTagDTO> searchNodeTags(String query, Pageable pageable);
	boolean isTagOwner(String nodeTagId, String userId);
}