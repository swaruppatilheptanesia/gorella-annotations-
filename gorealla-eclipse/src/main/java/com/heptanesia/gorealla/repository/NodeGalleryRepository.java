package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeGallery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public interface NodeGalleryRepository extends JpaRepository<NodeGallery, String> {
    
    // Find by node
    Page<NodeGallery> findByNodeRecCodeAndActiveFlagOrderBySortOrder(String nodeId, Boolean activeFlag, Pageable pageable);
    
    // Find by node and media type
    Page<NodeGallery> findByNodeRecCodeAndMediaTypeAndActiveFlagOrderBySortOrder(String nodeId, String mediaType, Boolean activeFlag, Pageable pageable);
    
    // Find by node and media category
    Page<NodeGallery> findByNodeRecCodeAndMediaCategoryAndActiveFlagOrderBySortOrder(String nodeId, String mediaCategory, Boolean activeFlag, Pageable pageable);
    
    // Find public media
    Page<NodeGallery> findByNodeRecCodeAndIsPublicAndActiveFlagOrderBySortOrder(String nodeId, Boolean isPublic, Boolean activeFlag, Pageable pageable);
    
    // Find by uploader
    Page<NodeGallery> findByInsertUserAndActiveFlagOrderByUploadedDateDesc(String insertUser, Boolean activeFlag, Pageable pageable);
    
    // Count by media type
    @Query("SELECT ng.mediaType, COUNT(ng) FROM NodeGallery ng " +
           "WHERE ng.node.recCode = :nodeId AND ng.activeFlag = true " +
           "GROUP BY ng.mediaType")
    List<Object[]> countByMediaTypeForNode(@Param("nodeId") String nodeId);
    
    // Count by media category
    @Query("SELECT ng.mediaCategory, COUNT(ng) FROM NodeGallery ng " +
           "WHERE ng.node.recCode = :nodeId AND ng.activeFlag = true " +
           "GROUP BY ng.mediaCategory")
    List<Object[]> countByMediaCategoryForNode(@Param("nodeId") String nodeId);
    
    // Get total file size for node
    @Query("SELECT SUM(ng.fileSize) FROM NodeGallery ng " +
           "WHERE ng.node.recCode = :nodeId AND ng.activeFlag = true")
    Long getTotalFileSizeForNode(@Param("nodeId") String nodeId);
    
    // Find recent uploads
    @Query("SELECT ng FROM NodeGallery ng " +
           "WHERE ng.node.recCode IN :nodeIds AND ng.activeFlag = true " +
           "ORDER BY ng.uploadedDate DESC")
    List<NodeGallery> findRecentUploadsForNodes(@Param("nodeIds") List<String> nodeIds, Pageable pageable);
    
    // Search media by caption
    @Query("SELECT ng FROM NodeGallery ng WHERE ng.node.recCode = :nodeId " +
           "AND LOWER(ng.caption) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND ng.activeFlag = :activeFlag")
    Page<NodeGallery> searchByCaption(@Param("nodeId") String nodeId,
                                     @Param("searchTerm") String searchTerm,
                                     @Param("activeFlag") Boolean activeFlag,
                                     Pageable pageable);
    
    // Get thumbnails for category
    @Query("SELECT ng FROM NodeGallery ng WHERE ng.node.recCode = :nodeId " +
           "AND ng.mediaCategory = :category " +
           "AND ng.mediaType = 'Image' " +
           "AND ng.activeFlag = true " +
           "ORDER BY ng.sortOrder")
    List<NodeGallery> getThumbnailsForCategory(@Param("nodeId") String nodeId,
                                              @Param("category") String category,
                                              Pageable pageable);
    
 // Find gallery media by node and its descendants with depth control
    @Query(value = "SELECT ng.* FROM NodeGallery ng " +
           "JOIN TreeNodes pn ON ng.NodeId = pn.RecCode " +
           "WHERE ng.ActiveFlag = true AND pn.ActiveFlag = true " +
           "AND (" +
           "  (:depth = 0 AND pn.RecCode = :nodeId) " +
           "  OR (:depth = -1 AND (pn.RecCode = :nodeId OR JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL)) " +
           "  OR (:depth > 0 AND (" +
           "    pn.RecCode = :nodeId " +
           "    OR (JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL " +
           "        AND (JSON_LENGTH(pn.TreePath) - " +
           "             CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode'), '[', -1), ']', 1) AS UNSIGNED) - 1) <= :depth)" +
           "  ))" +
           ")" +
           "AND (:mediaType IS NULL OR ng.MediaType = :mediaType) " +
           "AND (:mediaCategory IS NULL OR ng.MediaCategory = :mediaCategory) " +
           "ORDER BY ng.UpdateDate DESC", 
           nativeQuery = true)
    Page<NodeGallery> findGalleryByNodeAndDescendants(
        @Param("nodeId") String nodeId,
        @Param("depth") Integer depth,
        @Param("mediaType") String mediaType,
        @Param("mediaCategory") String mediaCategory,
        Pageable pageable);

    // Alternative method with date range filtering
    @Query(value = "SELECT ng.* FROM NodeGallery ng " +
           "JOIN TreeNodes pn ON ng.NodeId = pn.RecCode " +
           "WHERE ng.ActiveFlag = true AND pn.ActiveFlag = true " +
           "AND (" +
           "  (:depth = 0 AND pn.RecCode = :nodeId) " +
           "  OR (:depth = -1 AND (pn.RecCode = :nodeId OR JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL)) " +
           "  OR (:depth > 0 AND (" +
           "    pn.RecCode = :nodeId " +
           "    OR (JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL " +
           "        AND (JSON_LENGTH(pn.TreePath) - " +
           "             CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode'), '[', -1), ']', 1) AS UNSIGNED) - 1) <= :depth)" +
           "  ))" +
           ")" +
           "AND (:mediaType IS NULL OR ng.MediaType = :mediaType) " +
           "AND (:mediaCategory IS NULL OR ng.MediaCategory = :mediaCategory) " +
           "AND (:startDate IS NULL OR ng.UpdateDate >= :startDate) " +
           "AND (:endDate IS NULL OR ng.UpdateDate <= :endDate) " +
           "ORDER BY ng.UpdateDate DESC", 
           nativeQuery = true)
    Page<NodeGallery> findGalleryByNodeAndDescendantsWithDateRange(
        @Param("nodeId") String nodeId,
        @Param("depth") Integer depth,
        @Param("mediaType") String mediaType,
        @Param("mediaCategory") String mediaCategory,
        @Param("startDate") Timestamp startDate,
        @Param("endDate") Timestamp endDate,
        Pageable pageable);

    // Get node hierarchy information for the gallery results (helper method)
    @Query(value = "SELECT pn.RecCode as nodeId, pn.NodeName as nodeName, " +
           "pn.TreePath as treePath, pn.TreeLevel as treeLevel, " +
           "COUNT(ng.RecCode) as mediaCount " +
           "FROM TreeNodes pn " +
           "LEFT JOIN NodeGallery ng ON pn.RecCode = ng.NodeId AND ng.ActiveFlag = true " +
           "WHERE pn.ActiveFlag = true " +
           "AND (" +
           "  (:depth = 0 AND pn.RecCode = :nodeId) " +
           "  OR (:depth = -1 AND (pn.RecCode = :nodeId OR JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL)) " +
           "  OR (:depth > 0 AND (" +
           "    pn.RecCode = :nodeId " +
           "    OR (JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode') IS NOT NULL " +
           "        AND (JSON_LENGTH(pn.TreePath) - " +
           "             CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(JSON_SEARCH(pn.TreePath, 'one', :nodeId, NULL, '$[*].recCode'), '[', -1), ']', 1) AS UNSIGNED) - 1) <= :depth)" +
           "  ))" +
           ")" +
           "AND (:mediaType IS NULL OR ng.MediaType = :mediaType OR ng.MediaType IS NULL) " +
           "AND (:mediaCategory IS NULL OR ng.MediaCategory = :mediaCategory OR ng.MediaCategory IS NULL) " +
           "GROUP BY pn.RecCode, pn.NodeName, pn.TreePath, pn.TreeLevel " +
           "ORDER BY pn.TreeLevel, pn.NodeOrder", 
           nativeQuery = true)
    List<Object[]> getNodeHierarchyWithMediaCount(
        @Param("nodeId") String nodeId,
        @Param("depth") Integer depth,
        @Param("mediaType") String mediaType,
        @Param("mediaCategory") String mediaCategory);
}