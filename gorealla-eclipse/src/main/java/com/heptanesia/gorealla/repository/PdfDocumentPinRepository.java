package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.enums.PinColor;
import com.heptanesia.gorealla.enums.PinStatus;
import com.heptanesia.gorealla.enums.PinType;
import com.heptanesia.gorealla.model.PdfDocumentPin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PdfDocumentPinRepository extends JpaRepository<PdfDocumentPin, String> {
    
    // Basic queries by node gallery and page
    Page<PdfDocumentPin> findByNodeGalleryRecCodeAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, Boolean activeFlag, Pageable pageable);
    
    Page<PdfDocumentPin> findByNodeGalleryRecCodeAndPageNumberAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, Integer pageNumber, Boolean activeFlag, Pageable pageable);
    
    List<PdfDocumentPin> findByNodeGalleryRecCodeAndPageNumberAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, Integer pageNumber, Boolean activeFlag);
    
    // Find by pin properties
    Page<PdfDocumentPin> findByNodeGalleryRecCodeAndPinColorAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, PinColor pinColor, Boolean activeFlag, Pageable pageable);
    
    Page<PdfDocumentPin> findByNodeGalleryRecCodeAndPinStatusAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, PinStatus pinStatus, Boolean activeFlag, Pageable pageable);
    
    Page<PdfDocumentPin> findByNodeGalleryRecCodeAndPinTypeAndActiveFlagOrderByDisplayOrder(
            String nodeGalleryId, PinType pinType, Boolean activeFlag, Pageable pageable);
    
    // Find by user
    Page<PdfDocumentPin> findByInsertUserAndActiveFlagOrderByInsertDateDesc(
            String userId, Boolean activeFlag, Pageable pageable);
    
    // Find by affected node
    Page<PdfDocumentPin> findByAffectedNodeRecCodeAndActiveFlagOrderByInsertDateDesc(
            String affectedNodeId, Boolean activeFlag, Pageable pageable);
    
    // Find pins that update node status
    List<PdfDocumentPin> findByUpdateNodeStatusAndActiveFlagOrderByInsertDateDesc(
            Boolean updateNodeStatus, Boolean activeFlag);
    
    // Count pins for display order management
    @Query("SELECT COUNT(p) FROM PdfDocumentPin p WHERE p.nodeGallery.recCode = :nodeGalleryId " +
           "AND p.pageNumber = :pageNumber AND p.activeFlag = :activeFlag")
    Integer countByNodeGalleryAndPage(@Param("nodeGalleryId") String nodeGalleryId, 
                                     @Param("pageNumber") Integer pageNumber, 
                                     @Param("activeFlag") Boolean activeFlag);
    
    // Get max display order for page
    @Query("SELECT COALESCE(MAX(p.displayOrder), 0) FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.pageNumber = :pageNumber " +
           "AND p.activeFlag = :activeFlag")
    Integer getMaxDisplayOrderForPage(@Param("nodeGalleryId") String nodeGalleryId, 
                                     @Param("pageNumber") Integer pageNumber, 
                                     @Param("activeFlag") Boolean activeFlag);
    
    // Update display orders after deletion (renumbering)
    @Modifying
    @Query("UPDATE PdfDocumentPin p SET p.displayOrder = p.displayOrder - 1 " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.pageNumber = :pageNumber " +
           "AND p.displayOrder > :deletedOrder AND p.activeFlag = :activeFlag")
    void renumberDisplayOrdersAfterDeletion(@Param("nodeGalleryId") String nodeGalleryId,
                                           @Param("pageNumber") Integer pageNumber,
                                           @Param("deletedOrder") Integer deletedOrder,
                                           @Param("activeFlag") Boolean activeFlag);
    
    // Complex filtering query
    @Query("SELECT p FROM PdfDocumentPin p " +
           "WHERE (:nodeGalleryId IS NULL OR p.nodeGallery.recCode = :nodeGalleryId) " +
           "AND (:pageNumber IS NULL OR p.pageNumber = :pageNumber) " +
           "AND (:pinColors IS NULL OR p.pinColor IN :pinColors) " +
           "AND (:pinStatuses IS NULL OR p.pinStatus IN :pinStatuses) " +
           "AND (:pinTypes IS NULL OR p.pinType IN :pinTypes) " +
           "AND (:userIds IS NULL OR p.insertUser IN :userIds) " +
           "AND (:dateFrom IS NULL OR p.insertDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR p.insertDate <= :dateTo) " +
           "AND (:affectedNodeId IS NULL OR p.affectedNode.recCode = :affectedNodeId) " +
           "AND (:updateNodeStatus IS NULL OR p.updateNodeStatus = :updateNodeStatus) " +
           "AND p.activeFlag = :activeFlag " +
           "ORDER BY p.pageNumber ASC, p.displayOrder ASC")
    Page<PdfDocumentPin> findPinsWithFilters(
            @Param("nodeGalleryId") String nodeGalleryId,
            @Param("pageNumber") Integer pageNumber,
            @Param("pinColors") List<PinColor> pinColors,
            @Param("pinStatuses") List<PinStatus> pinStatuses,
            @Param("pinTypes") List<PinType> pinTypes,
            @Param("userIds") List<String> userIds,
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            @Param("affectedNodeId") String affectedNodeId,
            @Param("updateNodeStatus") Boolean updateNodeStatus,
            @Param("activeFlag") Boolean activeFlag,
            Pageable pageable);
    
    // Statistics queries
    @Query("SELECT p.pinColor, COUNT(p) FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.activeFlag = :activeFlag " +
           "GROUP BY p.pinColor")
    List<Object[]> countByColorForNodeGallery(@Param("nodeGalleryId") String nodeGalleryId, 
                                             @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT p.pinType, COUNT(p) FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.activeFlag = :activeFlag " +
           "GROUP BY p.pinType")
    List<Object[]> countByTypeForNodeGallery(@Param("nodeGalleryId") String nodeGalleryId, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT p.pinStatus, COUNT(p) FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.activeFlag = :activeFlag " +
           "GROUP BY p.pinStatus")
    List<Object[]> countByStatusForNodeGallery(@Param("nodeGalleryId") String nodeGalleryId, 
                                              @Param("activeFlag") Boolean activeFlag);
    
    @Query("SELECT p.pageNumber, COUNT(p) FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId AND p.activeFlag = :activeFlag " +
           "GROUP BY p.pageNumber ORDER BY p.pageNumber")
    List<Object[]> countByPageForNodeGallery(@Param("nodeGalleryId") String nodeGalleryId, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    // Find pins with notes count
    @Query("SELECT p, COUNT(n) as noteCount FROM PdfDocumentPin p " +
           "LEFT JOIN p.notes n ON n.activeFlag = true " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId " +
           "AND (:pageNumber IS NULL OR p.pageNumber = :pageNumber) " +
           "AND p.activeFlag = :activeFlag " +
           "GROUP BY p " +
           "ORDER BY p.pageNumber ASC, p.displayOrder ASC")
    List<Object[]> findPinsWithNoteCount(@Param("nodeGalleryId") String nodeGalleryId,
                                        @Param("pageNumber") Integer pageNumber,
                                        @Param("activeFlag") Boolean activeFlag);
    
    // Check if user can edit pin (is creator)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM PdfDocumentPin p " +
           "WHERE p.recCode = :pinId AND p.insertUser = :userId AND p.activeFlag = :activeFlag")
    Boolean isUserPinCreator(@Param("pinId") String pinId, 
                            @Param("userId") String userId, 
                            @Param("activeFlag") Boolean activeFlag);
    
    // Find recent pins for multiple galleries
    @Query("SELECT p FROM PdfDocumentPin p " +
           "WHERE p.nodeGallery.recCode IN :nodeGalleryIds " +
           "AND p.activeFlag = :activeFlag " +
           "ORDER BY p.insertDate DESC")
    List<PdfDocumentPin> findRecentPinsForGalleries(@Param("nodeGalleryIds") List<String> nodeGalleryIds,
                                                    @Param("activeFlag") Boolean activeFlag,
                                                    Pageable pageable);
    
    // Find pins by node hierarchy (for gallery associated with node and its children)
    @Query("SELECT p FROM PdfDocumentPin p " +
           "JOIN p.nodeGallery ng " +
           "JOIN ng.node n " +
           "WHERE (n.recCode = :nodeId OR n.treePath LIKE CONCAT('%/', :nodeId, '/%')) " +
           "AND p.activeFlag = :activeFlag " +
           "ORDER BY p.insertDate DESC")
    Page<PdfDocumentPin> findPinsByNodeHierarchy(@Param("nodeId") String nodeId,
                                                 @Param("activeFlag") Boolean activeFlag,
                                                 Pageable pageable);
}