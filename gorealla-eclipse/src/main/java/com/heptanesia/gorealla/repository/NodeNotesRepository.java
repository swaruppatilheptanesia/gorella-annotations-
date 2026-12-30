package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeNotes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NodeNotesRepository extends JpaRepository<NodeNotes, String> {
	
	// ============================================
	// Gallery-specific queries
	// ============================================

	// Find notes by gallery with privacy filter
	@Query("SELECT nn FROM NodeNotes nn WHERE nn.nodeGalleryId = :nodeGalleryId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag " +
	       "ORDER BY nn.insertDate DESC")
	Page<NodeNotes> findByNodeGalleryIdWithPrivacyFilter(@Param("nodeGalleryId") String nodeGalleryId,
	                                                      @Param("currentUserId") String currentUserId,
	                                                      @Param("activeFlag") Boolean activeFlag,
	                                                      Pageable pageable);

	// Find notes by gallery with privacy filter - List version
	@Query("SELECT nn FROM NodeNotes nn WHERE nn.nodeGalleryId = :nodeGalleryId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag " +
	       "ORDER BY nn.insertDate DESC")
	List<NodeNotes> findByNodeGalleryIdWithPrivacyFilterList(@Param("nodeGalleryId") String nodeGalleryId,
	                                                          @Param("currentUserId") String currentUserId,
	                                                          @Param("activeFlag") Boolean activeFlag);

	// ============================================
	// Flag-specific queries
	// ============================================

	// Find notes by flag with privacy filter
	@Query("SELECT nn FROM NodeNotes nn WHERE nn.flagId = :flagId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag " +
	       "ORDER BY nn.insertDate DESC")
	Page<NodeNotes> findByFlagIdWithPrivacyFilter(@Param("flagId") String flagId,
	                                               @Param("currentUserId") String currentUserId,
	                                               @Param("activeFlag") Boolean activeFlag,
	                                               Pageable pageable);

	// Find notes by flag with privacy filter - List version
	@Query("SELECT nn FROM NodeNotes nn WHERE nn.flagId = :flagId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag " +
	       "ORDER BY nn.insertDate DESC")
	List<NodeNotes> findByFlagIdWithPrivacyFilterList(@Param("flagId") String flagId,
	                                                   @Param("currentUserId") String currentUserId,
	                                                   @Param("activeFlag") Boolean activeFlag);

	// ============================================
	// Count methods
	// ============================================

	// Count notes by NodeId with privacy filter
	@Query("SELECT COUNT(nn) FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag")
	long countByNodeIdWithPrivacyFilter(@Param("nodeId") String nodeId,
	                                     @Param("currentUserId") String currentUserId,
	                                     @Param("activeFlag") Boolean activeFlag);

	// Count notes by NodeGalleryId with privacy filter
	@Query("SELECT COUNT(nn) FROM NodeNotes nn WHERE nn.nodeGalleryId = :nodeGalleryId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag")
	long countByNodeGalleryIdWithPrivacyFilter(@Param("nodeGalleryId") String nodeGalleryId,
	                                            @Param("currentUserId") String currentUserId,
	                                            @Param("activeFlag") Boolean activeFlag);

	// Count notes by FlagId with privacy filter
	@Query("SELECT COUNT(nn) FROM NodeNotes nn WHERE nn.flagId = :flagId " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag")
	long countByFlagIdWithPrivacyFilter(@Param("flagId") String flagId,
	                                     @Param("currentUserId") String currentUserId,
	                                     @Param("activeFlag") Boolean activeFlag);

	// Count notes by NoteType with privacy filter
	@Query("SELECT COUNT(nn) FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
	       "AND nn.noteType = :noteType " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag")
	long countByNodeIdAndNoteTypeWithPrivacyFilter(@Param("nodeId") String nodeId,
	                                                @Param("noteType") String noteType,
	                                                @Param("currentUserId") String currentUserId,
	                                                @Param("activeFlag") Boolean activeFlag);

	// Count important notes with privacy filter
	@Query("SELECT COUNT(nn) FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
	       "AND nn.isImportant = true " +
	       "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
	       "AND nn.activeFlag = :activeFlag")
	long countImportantNotesByNodeIdWithPrivacyFilter(@Param("nodeId") String nodeId,
	                                                   @Param("currentUserId") String currentUserId,
	                                                   @Param("activeFlag") Boolean activeFlag);
    
    // Find by node
    Page<NodeNotes> findByNodeRecCodeAndActiveFlagOrderByInsertDateDesc(String nodeId, Boolean activeFlag, Pageable pageable);
    
    // Find by node with privacy filter
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> findByNodeIdWithPrivacyFilter(@Param("nodeId") String nodeId,
                                                  @Param("currentUserId") String currentUserId,
                                                  @Param("activeFlag") Boolean activeFlag,
                                                  Pageable pageable);
    
    // Find by node and note type
    Page<NodeNotes> findByNodeRecCodeAndNoteTypeAndActiveFlagOrderByInsertDateDesc(String nodeId, String noteType, Boolean activeFlag, Pageable pageable);
    
    // Find by node and note type with privacy filter
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND nn.noteType = :noteType " +
           "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> findByNodeIdAndNoteTypeWithPrivacyFilter(@Param("nodeId") String nodeId,
                                                            @Param("noteType") String noteType,
                                                            @Param("currentUserId") String currentUserId,
                                                            @Param("activeFlag") Boolean activeFlag,
                                                            Pageable pageable);
    
    // Find important notes
    List<NodeNotes> findByNodeRecCodeAndIsImportantAndActiveFlag(String nodeId, Boolean isImportant, Boolean activeFlag);
    
    // Find public notes only
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND nn.isPrivate = false AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> findPublicNotes(@Param("nodeId") String nodeId,
                                   @Param("activeFlag") Boolean activeFlag,
                                   Pageable pageable);
    
    // Find thread replies
    List<NodeNotes> findByParentNoteRecCodeAndActiveFlagOrderByInsertDateAsc(String parentNoteId, Boolean activeFlag);
    
    // Find notes by user
    Page<NodeNotes> findByInsertUserAndActiveFlagOrderByInsertDateDesc(String insertUser, Boolean activeFlag, Pageable pageable);
    
    // Search notes
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND (LOWER(nn.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(nn.noteContent) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> searchNodeNotes(@Param("nodeId") String nodeId,
                                   @Param("searchTerm") String searchTerm,
                                   @Param("activeFlag") Boolean activeFlag,
                                   Pageable pageable);
    
    // Search notes with privacy filter
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND (LOWER(nn.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(nn.noteContent) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> searchNodeNotesWithPrivacyFilter(@Param("nodeId") String nodeId,
                                                    @Param("searchTerm") String searchTerm,
                                                    @Param("currentUserId") String currentUserId,
                                                    @Param("activeFlag") Boolean activeFlag,
                                                    Pageable pageable);
    
    // Find notes in date range with privacy filter
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND nn.insertDate >= :startDateTime AND nn.insertDate <= :endDateTime " +
           "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> findByNodeIdAndDateRangeWithPrivacyFilter(@Param("nodeId") String nodeId,
                                                             @Param("startDateTime") LocalDateTime startDateTime,
                                                             @Param("endDateTime") LocalDateTime endDateTime,
                                                             @Param("currentUserId") String currentUserId,
                                                             @Param("activeFlag") Boolean activeFlag,
                                                             Pageable pageable);
    
    // Find notes by specific user for a node with privacy filter
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode = :nodeId " +
           "AND nn.insertUser = :userId " +
           "AND (nn.isPrivate = false OR nn.insertUser = :currentUserId) " +
           "AND nn.activeFlag = :activeFlag " +
           "ORDER BY nn.insertDate DESC")
    Page<NodeNotes> findByNodeIdAndUserWithPrivacyFilter(@Param("nodeId") String nodeId,
                                                        @Param("userId") String userId,
                                                        @Param("currentUserId") String currentUserId,
                                                        @Param("activeFlag") Boolean activeFlag,
                                                        Pageable pageable);
    
    // Count replies
    long countByParentNoteRecCodeAndActiveFlag(String parentNoteId, Boolean activeFlag);
    
    // Get notes with user details - Removed as insertUserEntity doesn't exist
    // This method would need to be reimplemented based on actual entity structure
    
    // Find recent notes for multiple nodes
    @Query("SELECT nn FROM NodeNotes nn WHERE nn.node.recCode IN :nodeIds " +
           "AND nn.activeFlag = true " +
           "ORDER BY nn.insertDate DESC")
    List<NodeNotes> findRecentNotesForNodes(@Param("nodeIds") List<String> nodeIds,
                                           Pageable pageable);
}