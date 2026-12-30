package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeTags;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodeTagsRepository extends JpaRepository<NodeTags, String> {
	// In NodeTagsRepository
	Page<NodeTags> findByTagCategoryRecCodeAndActiveFlag(String categoryId, Boolean activeFlag, Pageable pageable);

	@Query("SELECT nt FROM NodeTags nt WHERE nt.activeFlag = :activeFlag AND " +
	       "(LOWER(nt.tagDefinition.tagName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
	       "LOWER(nt.tagDefinition.tagValue) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
	       "LOWER(nt.freeFormTagValue) LIKE LOWER(CONCAT('%', :query, '%')))")
	Page<NodeTags> searchNodeTags(@Param("query") String query, 
	                              @Param("activeFlag") Boolean activeFlag, 
	                              Pageable pageable);
    
    // Find by node
    List<NodeTags> findByNodeRecCodeAndActiveFlag(String nodeId, Boolean activeFlag);
    
    // Find by node and tag type
    List<NodeTags> findByNodeRecCodeAndTagTypeAndActiveFlag(String nodeId, String tagType, Boolean activeFlag);
    
    // Find structured tag assignment
    Optional<NodeTags> findByNodeRecCodeAndTagDefinitionRecCodeAndActiveFlag(String nodeId, String tagDefinitionId, Boolean activeFlag);
    
    // Find free-form tag assignment
    Optional<NodeTags> findByNodeRecCodeAndFreeFormTagValueAndActiveFlag(String nodeId, String freeFormTagValue, Boolean activeFlag);
    
    // Find nodes by tag definition
    Page<NodeTags> findByTagDefinitionRecCodeAndActiveFlag(String tagDefinitionId, Boolean activeFlag, Pageable pageable);
    
    // Find nodes by free-form tag
    Page<NodeTags> findByFreeFormTagValueAndActiveFlag(String freeFormTagValue, Boolean activeFlag, Pageable pageable);
    
    // Find by tagger
    Page<NodeTags> findByTaggedByRecCodeAndActiveFlag(String taggedById, Boolean activeFlag, Pageable pageable);
    
    // Search free-form tags
    @Query("SELECT DISTINCT nt.freeFormTagValue FROM NodeTags nt " +
           "WHERE nt.tagType = 'FreeForm' " +
           "AND LOWER(nt.freeFormTagValue) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND nt.activeFlag = :activeFlag")
    List<String> searchFreeFormTags(@Param("searchTerm") String searchTerm,
                                   @Param("activeFlag") Boolean activeFlag);
    
    // Find nodes with specific tags (AND condition)
    @Query("SELECT nt.node.recCode FROM NodeTags nt " +
           "WHERE nt.tagDefinition.recCode IN :tagIds " +
           "AND nt.activeFlag = true " +
           "GROUP BY nt.node.recCode " +
           "HAVING COUNT(DISTINCT nt.tagDefinition.recCode) = :tagCount")
    List<String> findNodesWithAllTags(@Param("tagIds") List<String> tagIds,
                                     @Param("tagCount") long tagCount);
    
    // Find nodes with any tags (OR condition)
    @Query("SELECT DISTINCT nt.node.recCode FROM NodeTags nt " +
           "WHERE nt.tagDefinition.recCode IN :tagIds " +
           "AND nt.activeFlag = true")
    List<String> findNodesWithAnyTags(@Param("tagIds") List<String> tagIds);
    
    // Get tag cloud data
    @Query("SELECT nt.freeFormTagValue, COUNT(nt) FROM NodeTags nt " +
           "WHERE nt.tagType = 'FreeForm' AND nt.activeFlag = true " +
           "GROUP BY nt.freeFormTagValue " +
           "ORDER BY COUNT(nt) DESC")
    List<Object[]> getFreeFormTagCloud(Pageable pageable);
    
    // Delete all tags for a node
    void deleteByNodeRecCodeAndActiveFlag(String nodeId, Boolean activeFlag);
}