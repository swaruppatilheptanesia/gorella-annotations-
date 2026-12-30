package com.heptanesia.gorealla.service.impl;

import com.heptanesia.gorealla.dto.tag.*;
import com.heptanesia.gorealla.exception.*;
import com.heptanesia.gorealla.model.*;
import com.heptanesia.gorealla.repository.*;
import com.heptanesia.gorealla.security.CustomUserPrincipal;
import com.heptanesia.gorealla.service.TagService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TagServiceImpl implements TagService {
    
    private static final Logger logger = LoggerFactory.getLogger(TagServiceImpl.class);
    
    @Autowired
    private TagCategoriesRepository tagCategoriesRepository;
    
    @Autowired
    private TagDefinitionsRepository tagDefinitionsRepository;
    
    @Autowired
    private TagPermissionsRepository tagPermissionsRepository;
    
    @Autowired
    private NodeTagsRepository nodeTagsRepository;
    
    @Autowired
    private TreeNodesRepository projectNodesRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public Page<NodeTagDTO> getNodesByCategory(String categoryId, Pageable pageable) {
        logger.info("Fetching nodes by category: {}", categoryId);
        
        return nodeTagsRepository.findByTagCategoryRecCodeAndActiveFlag(categoryId, true, pageable)
                .map(this::mapNodeTagEntityToDto);
    }

    @Override
    public Page<NodeTagDTO> searchNodeTags(String query, Pageable pageable) {
        logger.info("Searching node tags with query: {}", query);
        
        // Search in both structured and free-form tags
        return nodeTagsRepository.searchNodeTags(query, true, pageable)
                .map(this::mapNodeTagEntityToDto);
    }

    @Override
    public boolean isTagOwner(String nodeTagId, String userId) {
        logger.info("Checking if user {} owns tag {}", userId, nodeTagId);
        
        return nodeTagsRepository.findById(nodeTagId)
                .filter(NodeTags::getActiveFlag)
                .map(nodeTag -> nodeTag.getTaggedBy().getRecCode().equals(userId))
                .orElse(false);
    }
    
    // Tag Category Management
    @Override
    public TagCategoryDTO createTagCategory(TagCategoryDTO tagCategoryDTO) {
        logger.info("Creating tag category: {}", tagCategoryDTO.getCategoryName());
        
        // Check if category name already exists
        if (tagCategoriesRepository.existsByCategoryNameAndActiveFlag(
                tagCategoryDTO.getCategoryName(), true)) {
            throw new DuplicateResourceException("TagCategory", "categoryName", 
                    tagCategoryDTO.getCategoryName());
        }
        
        TagCategories tagCategory = new TagCategories();
        mapCategoryDtoToEntity(tagCategoryDTO, tagCategory);
        
        TagCategories savedCategory = tagCategoriesRepository.save(tagCategory);
        return mapCategoryEntityToDto(savedCategory);
    }
    
    @Override
    public TagCategoryDTO updateTagCategory(String categoryId, TagCategoryDTO tagCategoryDTO) {
        logger.info("Updating tag category: {}", categoryId);
        
        TagCategories tagCategory = getCategoryEntityById(categoryId);
        
        // Check name uniqueness if changed
        if (!tagCategory.getCategoryName().equals(tagCategoryDTO.getCategoryName())) {
            if (tagCategoriesRepository.existsByCategoryNameAndActiveFlag(
                    tagCategoryDTO.getCategoryName(), true)) {
                throw new DuplicateResourceException("TagCategory", "categoryName", 
                        tagCategoryDTO.getCategoryName());
            }
        }
        
        mapCategoryDtoToEntity(tagCategoryDTO, tagCategory);
        TagCategories updatedCategory = tagCategoriesRepository.save(tagCategory);
        return mapCategoryEntityToDto(updatedCategory);
    }
    
    @Override
    public TagCategoryDTO getTagCategoryById(String categoryId) {
        TagCategories tagCategory = getCategoryEntityById(categoryId);
        TagCategoryDTO dto = mapCategoryEntityToDto(tagCategory);
        
        // Load tags if needed
        List<TagDefinitions> tags = tagDefinitionsRepository
                .findByTagCategoryRecCodeAndActiveFlagOrderByDisplayOrder(categoryId, true);
        dto.setTags(tags.stream()
                .map(this::mapDefinitionEntityToDto)
                .collect(Collectors.toList()));
        
        return dto;
    }
    
    @Override
    public void deleteTagCategory(String categoryId) {
        logger.info("Deleting tag category: {}", categoryId);
        
        TagCategories tagCategory = getCategoryEntityById(categoryId);
        
        // Check if category has tags
        List<TagDefinitions> tags = tagDefinitionsRepository
                .findByTagCategoryRecCodeAndActiveFlagOrderByDisplayOrder(categoryId, true);
        if (!tags.isEmpty()) {
            throw new BusinessException("Cannot delete category with existing tags");
        }
        
        tagCategory.setActiveFlag(false);
        tagCategoriesRepository.save(tagCategory);
    }
    
    @Override
    public List<TagCategoryDTO> getAllTagCategories() {
        return tagCategoriesRepository.findAllOrdered(true).stream()
                .map(this::mapCategoryEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TagCategoryDTO> getTagCategoriesByType(String categoryType) {
        return tagCategoriesRepository
                .findByCategoryTypeAndActiveFlagOrderByDisplayOrder(categoryType, true)
                .stream()
                .map(this::mapCategoryEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Tag Definition Management
    @Override
    public TagDefinitionDTO createTagDefinition(String categoryId, TagDefinitionDTO tagDefinitionDTO) {
        logger.info("Creating tag definition: {} in category: {}", 
                tagDefinitionDTO.getTagName(), categoryId);
        
        // Validate category exists
        TagCategories category = getCategoryEntityById(categoryId);
        
        // Check if tag value already exists in category
        if (tagDefinitionsRepository.existsByTagValueAndTagCategoryRecCodeAndActiveFlag(
                tagDefinitionDTO.getTagValue(), categoryId, true)) {
            throw new DuplicateResourceException("TagDefinition", "tagValue", 
                    tagDefinitionDTO.getTagValue());
        }
        
        TagDefinitions tagDefinition = new TagDefinitions();
        tagDefinition.setTagCategory(category);
        mapDefinitionDtoToEntity(tagDefinitionDTO, tagDefinition);
        
        TagDefinitions savedDefinition = tagDefinitionsRepository.save(tagDefinition);
        return mapDefinitionEntityToDto(savedDefinition);
    }
    
    @Override
    public TagDefinitionDTO updateTagDefinition(String tagId, TagDefinitionDTO tagDefinitionDTO) {
        logger.info("Updating tag definition: {}", tagId);
        
        TagDefinitions tagDefinition = getDefinitionEntityById(tagId);
        
        // Check value uniqueness if changed
        if (!tagDefinition.getTagValue().equals(tagDefinitionDTO.getTagValue())) {
            if (tagDefinitionsRepository.existsByTagValueAndTagCategoryRecCodeAndActiveFlag(
                    tagDefinitionDTO.getTagValue(), 
                    tagDefinition.getTagCategory().getRecCode(), true)) {
                throw new DuplicateResourceException("TagDefinition", "tagValue", 
                        tagDefinitionDTO.getTagValue());
            }
        }
        
        mapDefinitionDtoToEntity(tagDefinitionDTO, tagDefinition);
        TagDefinitions updatedDefinition = tagDefinitionsRepository.save(tagDefinition);
        return mapDefinitionEntityToDto(updatedDefinition);
    }
    
    @Override
    public TagDefinitionDTO getTagDefinitionById(String tagId) {
        TagDefinitions tagDefinition = getDefinitionEntityById(tagId);
        return mapDefinitionEntityToDto(tagDefinition);
    }
    
    @Override
    public void deleteTagDefinition(String tagId) {
        logger.info("Deleting tag definition: {}", tagId);
        
        TagDefinitions tagDefinition = getDefinitionEntityById(tagId);
        
        // Check if tag is in use
        Page<NodeTags> usedTags = nodeTagsRepository
                .findByTagDefinitionRecCodeAndActiveFlag(tagId, true, PageRequest.of(0, 1));
        if (!usedTags.isEmpty()) {
            throw new BusinessException("Cannot delete tag that is in use");
        }
        
        tagDefinition.setActiveFlag(false);
        tagDefinitionsRepository.save(tagDefinition);
    }
    
    @Override
    public List<TagDefinitionDTO> getTagDefinitionsByCategory(String categoryId) {
        return tagDefinitionsRepository
                .findByTagCategoryRecCodeAndActiveFlagOrderByDisplayOrder(categoryId, true)
                .stream()
                .map(this::mapDefinitionEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TagDefinitionDTO> getDefaultTags() {
        return tagDefinitionsRepository
                .findByIsDefaultAndActiveFlagOrderByDisplayOrder(true, true)
                .stream()
                .map(this::mapDefinitionEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TagDefinitionDTO> searchTagDefinitions(String searchTerm) {
        return tagDefinitionsRepository
                .findByTagNameContainingIgnoreCaseAndActiveFlag(searchTerm, true)
                .stream()
                .map(this::mapDefinitionEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Tag Permission Management
    @Override
    public TagPermissionDTO createTagPermission(TagPermissionDTO tagPermissionDTO) {
        logger.info("Creating tag permission for role: {}", tagPermissionDTO.getUserRole());
        
        TagPermissions tagPermission = new TagPermissions();
        mapPermissionDtoToEntity(tagPermissionDTO, tagPermission);
        
        // Set category or definition
        if (tagPermissionDTO.getTagCategoryId() != null) {
            TagCategories category = getCategoryEntityById(tagPermissionDTO.getTagCategoryId());
            tagPermission.setTagCategory(category);
        }
        
        if (tagPermissionDTO.getTagDefinitionId() != null) {
            TagDefinitions definition = getDefinitionEntityById(tagPermissionDTO.getTagDefinitionId());
            tagPermission.setTagDefinition(definition);
        }
        
        TagPermissions savedPermission = tagPermissionsRepository.save(tagPermission);
        return mapPermissionEntityToDto(savedPermission);
    }
    
    @Override
    public TagPermissionDTO updateTagPermission(String permissionId, TagPermissionDTO tagPermissionDTO) {
        logger.info("Updating tag permission: {}", permissionId);
        
        TagPermissions tagPermission = tagPermissionsRepository.findById(permissionId)
                .filter(TagPermissions::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TagPermission", permissionId));
        
        mapPermissionDtoToEntity(tagPermissionDTO, tagPermission);
        TagPermissions updatedPermission = tagPermissionsRepository.save(tagPermission);
        return mapPermissionEntityToDto(updatedPermission);
    }
    
    @Override
    public void deleteTagPermission(String permissionId) {
        logger.info("Deleting tag permission: {}", permissionId);
        
        TagPermissions tagPermission = tagPermissionsRepository.findById(permissionId)
                .filter(TagPermissions::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TagPermission", permissionId));
        
        tagPermission.setActiveFlag(false);
        tagPermissionsRepository.save(tagPermission);
    }
    
    @Override
    public List<TagPermissionDTO> getPermissionsByRole(String userRole) {
        return tagPermissionsRepository.findByUserRoleAndActiveFlag(userRole, true)
                .stream()
                .map(this::mapPermissionEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean hasTagPermission(String tagCategoryId, String tagDefinitionId, 
                                   String userRole, String permissionType) {
        Boolean isAllowed = tagPermissionsRepository.checkPermission(
                tagCategoryId, tagDefinitionId, userRole, permissionType);
        return isAllowed != null ? isAllowed : true; // Default to allowed if no specific permission
    }
    
    // Node Tag Assignment
    @Override
    public NodeTagDTO assignTagToNode(TagAssignmentRequest request) {
        logger.info("Assigning tag to node: {}", request.getNodeId());
        
        // Validate node exists
        TreeNodes node = projectNodesRepository.findById(request.getNodeId())
                .filter(TreeNodes::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TreeNode", request.getNodeId()));
        
        // Check for existing assignment
        if ("Structured".equals(request.getTagType())) {
            Optional<NodeTags> existing = nodeTagsRepository
                    .findByNodeRecCodeAndTagDefinitionRecCodeAndActiveFlag(
                            request.getNodeId(), request.getTagDefinitionId(), true);
            if (existing.isPresent()) {
                throw new DuplicateResourceException("NodeTag", "tagDefinitionId", 
                        request.getTagDefinitionId());
            }
        } else if ("FreeForm".equals(request.getTagType())) {
            Optional<NodeTags> existing = nodeTagsRepository
                    .findByNodeRecCodeAndFreeFormTagValueAndActiveFlag(
                            request.getNodeId(), request.getFreeFormTagValue(), true);
            if (existing.isPresent()) {
                throw new DuplicateResourceException("NodeTag", "freeFormTagValue", 
                        request.getFreeFormTagValue());
            }
        }
        
        NodeTags nodeTag = new NodeTags();
        nodeTag.setNode(node);
        nodeTag.setTagType(request.getTagType());
        nodeTag.setTagNotes(request.getTagNotes());
        
        // Get current user
        String currentUserId = getCurrentUserId();
        User taggedBy = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
        nodeTag.setTaggedBy(taggedBy);
        nodeTag.setTaggedDate(LocalDateTime.now());
        
        if ("Structured".equals(request.getTagType())) {
            TagDefinitions tagDefinition = getDefinitionEntityById(request.getTagDefinitionId());
            nodeTag.setTagDefinition(tagDefinition);
            nodeTag.setTagCategory(tagDefinition.getTagCategory());
        } else {
            nodeTag.setFreeFormTagValue(request.getFreeFormTagValue());
        }
        
        NodeTags savedTag = nodeTagsRepository.save(nodeTag);
        return mapNodeTagEntityToDto(savedTag);
    }
    
    @Override
    public void assignTagsToNodes(BulkTagAssignmentRequest request) {
        logger.info("Bulk assigning {} tags to {} nodes", 
                request.getTags().size(), request.getNodeIds().size());
        
        for (String nodeId : request.getNodeIds()) {
            for (BulkTagAssignmentRequest.TagInfo tagInfo : request.getTags()) {
                try {
                    TagAssignmentRequest assignRequest = new TagAssignmentRequest();
                    assignRequest.setNodeId(nodeId);
                    assignRequest.setTagType(tagInfo.getTagType());
                    assignRequest.setTagDefinitionId(tagInfo.getTagDefinitionId());
                    assignRequest.setFreeFormTagValue(tagInfo.getFreeFormTagValue());
                    assignRequest.setTagNotes(tagInfo.getTagNotes());
                    
                    assignTagToNode(assignRequest);
                } catch (DuplicateResourceException e) {
                    // Skip if already assigned
                    logger.debug("Tag already assigned to node {}, skipping", nodeId);
                }
            }
        }
    }
    
    @Override
    public void removeTagFromNode(String nodeId, String tagId) {
        logger.info("Removing tag {} from node {}", tagId, nodeId);
        
        NodeTags nodeTag = nodeTagsRepository.findById(tagId)
                .filter(nt -> nt.getNode().getRecCode().equals(nodeId))
                .filter(NodeTags::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("NodeTag", tagId));
        
        nodeTag.setActiveFlag(false);
        nodeTagsRepository.save(nodeTag);
    }
    
    @Override
    public List<NodeTagDTO> getNodeTags(String nodeId) {
        return nodeTagsRepository.findByNodeRecCodeAndActiveFlag(nodeId, true)
                .stream()
                .map(this::mapNodeTagEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NodeTagDTO> getNodeTagsByType(String nodeId, String tagType) {
        return nodeTagsRepository.findByNodeRecCodeAndTagTypeAndActiveFlag(nodeId, tagType, true)
                .stream()
                .map(this::mapNodeTagEntityToDto)
                .collect(Collectors.toList());
    }
    
    // Tag Search and Queries
    @Override
    public Page<NodeTagDTO> getNodesByTag(String tagId, Pageable pageable) {
        return nodeTagsRepository.findByTagDefinitionRecCodeAndActiveFlag(tagId, true, pageable)
                .map(this::mapNodeTagEntityToDto);
    }
    
    @Override
    public Page<NodeTagDTO> getNodesByFreeFormTag(String tagValue, Pageable pageable) {
        return nodeTagsRepository.findByFreeFormTagValueAndActiveFlag(tagValue, true, pageable)
                .map(this::mapNodeTagEntityToDto);
    }
    
    @Override
    public List<String> searchFreeFormTags(String searchTerm) {
        return nodeTagsRepository.searchFreeFormTags(searchTerm, true);
    }
    
    @Override
    public List<String> findNodesWithAllTags(List<String> tagIds) {
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        return nodeTagsRepository.findNodesWithAllTags(tagIds, tagIds.size());
    }
    
    @Override
    public List<String> findNodesWithAnyTags(List<String> tagIds) {
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        return nodeTagsRepository.findNodesWithAnyTags(tagIds);
    }
    
    // Tag Analytics
    @Override
    public List<TagCloudDTO> getTagCloud(String tagType, int limit) {
        List<TagCloudDTO> tagCloud = new ArrayList<>();
        
        if ("FreeForm".equals(tagType) || tagType == null) {
            List<Object[]> freeFormTags = nodeTagsRepository
                    .getFreeFormTagCloud(PageRequest.of(0, limit));
            
            long maxCount = freeFormTags.isEmpty() ? 1 : 
                    ((Long) freeFormTags.get(0)[1]).longValue();
            
            for (Object[] row : freeFormTags) {
                TagCloudDTO dto = new TagCloudDTO();
                dto.setTagValue((String) row[0]);
                dto.setDisplayName((String) row[0]);
                dto.setCount(((Long) row[1]).intValue());
                dto.setWeight((double) dto.getCount() / maxCount);
                tagCloud.add(dto);
            }
        }
        
        return tagCloud;
    }
    
    @Override
    public Map<String, Long> getTagUsageStatistics(String categoryId) {
        List<Object[]> stats = tagDefinitionsRepository
                .findTagsWithUsageCount(categoryId, true);
        
        Map<String, Long> usageMap = new LinkedHashMap<>();
        for (Object[] row : stats) {
            TagDefinitions tag = (TagDefinitions) row[0];
            Long count = (Long) row[1];
            usageMap.put(tag.getTagValue(), count);
        }
        
        return usageMap;
    }
    
    @Override
    public List<TagDefinitionDTO> getPopularTags(int limit) {
        return tagDefinitionsRepository.findPopularTags(PageRequest.of(0, limit))
                .stream()
                .map(this::mapDefinitionEntityToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getTagSummaryForNode(String nodeId) {
        Map<String, Object> summary = new HashMap<>();
        
        List<NodeTags> nodeTags = nodeTagsRepository.findByNodeRecCodeAndActiveFlag(nodeId, true);
        
        // Group by type
        Map<String, List<NodeTags>> tagsByType = nodeTags.stream()
                .collect(Collectors.groupingBy(NodeTags::getTagType));
        
        summary.put("totalTags", nodeTags.size());
        summary.put("structuredTags", tagsByType.getOrDefault("Structured", new ArrayList<>()).size());
        summary.put("freeFormTags", tagsByType.getOrDefault("FreeForm", new ArrayList<>()).size());
        
        // Group structured tags by category
        Map<String, Long> categoryCount = tagsByType.getOrDefault("Structured", new ArrayList<>())
                .stream()
                .filter(nt -> nt.getTagCategory() != null)
                .collect(Collectors.groupingBy(
                        nt -> nt.getTagCategory().getCategoryName(),
                        Collectors.counting()
                ));
        
        summary.put("tagsByCategory", categoryCount);
        
        return summary;
    }
    
    // Tag Validation
    @Override
    public boolean isTagValueUnique(String categoryId, String tagValue) {
        return !tagDefinitionsRepository.existsByTagValueAndTagCategoryRecCodeAndActiveFlag(
                tagValue, categoryId, true);
    }
    
    @Override
    public boolean canUserCreateTag(String userId, String categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return hasTagPermission(categoryId, null, user.getUserRole(), "Create");
    }
    
    @Override
    public boolean canUserAssignTag(String userId, String tagId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        TagDefinitions tag = getDefinitionEntityById(tagId);
        return hasTagPermission(tag.getTagCategory().getRecCode(), tagId, 
                user.getUserRole(), "Edit");
    }
    
    @Override
    public List<String> validateTagAssignment(String nodeId, String tagId) {
        List<String> errors = new ArrayList<>();
        
        // Check if node exists
        if (!projectNodesRepository.existsById(nodeId)) {
            errors.add("Node does not exist");
            return errors;
        }
        
        // Check if tag is already assigned
        Optional<NodeTags> existing = nodeTagsRepository
                .findByNodeRecCodeAndTagDefinitionRecCodeAndActiveFlag(nodeId, tagId, true);
        if (existing.isPresent()) {
            errors.add("Tag is already assigned to this node");
        }
        
        // Add more validation rules as needed
        
        return errors;
    }
    
    // Helper methods
    private TagCategories getCategoryEntityById(String categoryId) {
        return tagCategoriesRepository.findById(categoryId)
                .filter(TagCategories::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TagCategory", categoryId));
    }
    
    private TagDefinitions getDefinitionEntityById(String tagId) {
        return tagDefinitionsRepository.findById(tagId)
                .filter(TagDefinitions::getActiveFlag)
                .orElseThrow(() -> new ResourceNotFoundException("TagDefinition", tagId));
    }
    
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
    
    private TagCategoryDTO mapCategoryEntityToDto(TagCategories entity) {
        TagCategoryDTO dto = new TagCategoryDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setCategoryName(entity.getCategoryName());
        dto.setCategoryDescription(entity.getCategoryDescription());
        dto.setCategoryType(entity.getCategoryType());
        dto.setIconName(entity.getIconName());
        dto.setColorCode(entity.getColorCode());
        dto.setIsSystemCategory(entity.getIsSystemCategory());
        dto.setIsMultiSelect(entity.getIsMultiSelect());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setCategoryMetadata(convertJsonToMap(entity.getCategoryMetadata()));
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapCategoryDtoToEntity(TagCategoryDTO dto, TagCategories entity) {
        if (dto.getCategoryName() != null) entity.setCategoryName(dto.getCategoryName());
        if (dto.getCategoryDescription() != null) entity.setCategoryDescription(dto.getCategoryDescription());
        if (dto.getCategoryType() != null) entity.setCategoryType(dto.getCategoryType());
        if (dto.getIconName() != null) entity.setIconName(dto.getIconName());
        if (dto.getColorCode() != null) entity.setColorCode(dto.getColorCode());
        if (dto.getIsSystemCategory() != null) entity.setIsSystemCategory(dto.getIsSystemCategory());
        if (dto.getIsMultiSelect() != null) entity.setIsMultiSelect(dto.getIsMultiSelect());
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        if (dto.getCategoryMetadata() != null) entity.setCategoryMetadata(convertMapToJson(dto.getCategoryMetadata()));
    }
    
    private TagDefinitionDTO mapDefinitionEntityToDto(TagDefinitions entity) {
        TagDefinitionDTO dto = new TagDefinitionDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setTagCategoryId(entity.getTagCategory() != null ? entity.getTagCategory().getRecCode() : null);
        dto.setCategoryName(entity.getTagCategory() != null ? entity.getTagCategory().getCategoryName() : null);
        dto.setTagName(entity.getTagName());
        dto.setTagDisplayName(entity.getTagDisplayName());
        dto.setTagDescription(entity.getTagDescription());
        dto.setTagValue(entity.getTagValue());
        dto.setIconName(entity.getIconName());
        dto.setColorCode(entity.getColorCode());
        dto.setIsDefault(entity.getIsDefault());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setTagMetadata(convertJsonToMap(entity.getTagMetadata()));
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapDefinitionDtoToEntity(TagDefinitionDTO dto, TagDefinitions entity) {
        if (dto.getTagName() != null) entity.setTagName(dto.getTagName());
        if (dto.getTagDisplayName() != null) entity.setTagDisplayName(dto.getTagDisplayName());
        if (dto.getTagDescription() != null) entity.setTagDescription(dto.getTagDescription());
        if (dto.getTagValue() != null) entity.setTagValue(dto.getTagValue());
        if (dto.getIconName() != null) entity.setIconName(dto.getIconName());
        if (dto.getColorCode() != null) entity.setColorCode(dto.getColorCode());
        if (dto.getIsDefault() != null) entity.setIsDefault(dto.getIsDefault());
        if (dto.getDisplayOrder() != null) entity.setDisplayOrder(dto.getDisplayOrder());
        if (dto.getTagMetadata() != null) entity.setTagMetadata(convertMapToJson(dto.getTagMetadata()));
    }
    
    private TagPermissionDTO mapPermissionEntityToDto(TagPermissions entity) {
        TagPermissionDTO dto = new TagPermissionDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setTagCategoryId(entity.getTagCategory() != null ? entity.getTagCategory().getRecCode() : null);
        dto.setCategoryName(entity.getTagCategory() != null ? entity.getTagCategory().getCategoryName() : null);
        dto.setTagDefinitionId(entity.getTagDefinition() != null ? entity.getTagDefinition().getRecCode() : null);
        dto.setTagName(entity.getTagDefinition() != null ? entity.getTagDefinition().getTagName() : null);
        dto.setUserRole(entity.getUserRole());
        dto.setPermissionType(entity.getPermissionType());
        dto.setIsAllowed(entity.getIsAllowed());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        return dto;
    }
    
    private void mapPermissionDtoToEntity(TagPermissionDTO dto, TagPermissions entity) {
        if (dto.getUserRole() != null) entity.setUserRole(dto.getUserRole());
        if (dto.getPermissionType() != null) entity.setPermissionType(dto.getPermissionType());
        if (dto.getIsAllowed() != null) entity.setIsAllowed(dto.getIsAllowed());
    }
    
    private NodeTagDTO mapNodeTagEntityToDto(NodeTags entity) {
        NodeTagDTO dto = new NodeTagDTO();
        dto.setRecCode(entity.getRecCode());
        dto.setNodeId(entity.getNode().getRecCode());
        dto.setNodeName(entity.getNode().getNodeName());
        dto.setTagType(entity.getTagType());
        
        if (entity.getTagCategory() != null) {
            dto.setTagCategoryId(entity.getTagCategory().getRecCode());
            dto.setCategoryName(entity.getTagCategory().getCategoryName());
        }
        
        if (entity.getTagDefinition() != null) {
            dto.setTagDefinitionId(entity.getTagDefinition().getRecCode());
            dto.setTagValue(entity.getTagDefinition().getTagValue());
            dto.setDisplayName(entity.getTagDefinition().getTagDisplayName());
            dto.setColorCode(entity.getTagDefinition().getColorCode());
            dto.setIconName(entity.getTagDefinition().getIconName());
        }
        
        dto.setFreeFormTagValue(entity.getFreeFormTagValue());
        dto.setTaggedById(entity.getTaggedBy().getRecCode());
        dto.setTaggedByName(entity.getTaggedBy().getShortName());
        dto.setTaggedDate(entity.getTaggedDate());
        dto.setTagNotes(entity.getTagNotes());
        dto.setActiveFlag(entity.getActiveFlag());
        dto.setInsertDate(entity.getInsertDate());
        dto.setUpdateDate(entity.getUpdateDate());
        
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
}