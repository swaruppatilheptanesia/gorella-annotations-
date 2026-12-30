package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.PdfPinNote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PdfPinNoteRepository extends JpaRepository<PdfPinNote, String> {
    
    // Basic queries by pin
    List<PdfPinNote> findByPinRecCodeAndActiveFlagOrderByNoteOrder(
            String pinId, Boolean activeFlag);
    
    Page<PdfPinNote> findByPinRecCodeAndActiveFlagOrderByNoteOrder(
            String pinId, Boolean activeFlag, Pageable pageable);
    
    // Find by user
    Page<PdfPinNote> findByInsertUserAndActiveFlagOrderByInsertDateDesc(
            String userId, Boolean activeFlag, Pageable pageable);
    
    // Find editable notes
    List<PdfPinNote> findByPinRecCodeAndIsEditableAndActiveFlagOrderByNoteOrder(
            String pinId, Boolean isEditable, Boolean activeFlag);
    
    // Count notes for a pin
    @Query("SELECT COUNT(n) FROM PdfPinNote n WHERE n.pin.recCode = :pinId AND n.activeFlag = :activeFlag")
    Integer countByPinId(@Param("pinId") String pinId, @Param("activeFlag") Boolean activeFlag);
    
    // Get max note order for pin
    @Query("SELECT COALESCE(MAX(n.noteOrder), 0) FROM PdfPinNote n " +
           "WHERE n.pin.recCode = :pinId AND n.activeFlag = :activeFlag")
    Integer getMaxNoteOrderForPin(@Param("pinId") String pinId, @Param("activeFlag") Boolean activeFlag);
    
    // Check if user can edit note (is creator and note is editable)
    @Query("SELECT CASE WHEN COUNT(n) > 0 THEN true ELSE false END FROM PdfPinNote n " +
           "WHERE n.recCode = :noteId AND n.insertUser = :userId " +
           "AND n.isEditable = true AND n.activeFlag = :activeFlag")
    Boolean canUserEditNote(@Param("noteId") String noteId, 
                           @Param("userId") String userId, 
                           @Param("activeFlag") Boolean activeFlag);
    
    // Find the first note of a pin (original note)
    @Query("SELECT n FROM PdfPinNote n WHERE n.pin.recCode = :pinId " +
           "AND n.activeFlag = :activeFlag ORDER BY n.noteOrder ASC")
    Optional<PdfPinNote> findFirstNoteByPin(@Param("pinId") String pinId, 
                                           @Param("activeFlag") Boolean activeFlag);
    
    // Find latest note for a pin
    @Query("SELECT n FROM PdfPinNote n WHERE n.pin.recCode = :pinId " +
           "AND n.activeFlag = :activeFlag ORDER BY n.noteOrder DESC")
    Optional<PdfPinNote> findLatestNoteByPin(@Param("pinId") String pinId, 
                                            @Param("activeFlag") Boolean activeFlag);
    
    // Mark previous notes as non-editable when new note is added
    @Modifying
    @Query("UPDATE PdfPinNote n SET n.isEditable = false " +
           "WHERE n.pin.recCode = :pinId AND n.activeFlag = :activeFlag")
    void markPreviousNotesAsNonEditable(@Param("pinId") String pinId, 
                                       @Param("activeFlag") Boolean activeFlag);
    
    // Search notes by text content
    @Query("SELECT n FROM PdfPinNote n WHERE n.pin.recCode = :pinId " +
           "AND LOWER(n.noteText) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND n.activeFlag = :activeFlag ORDER BY n.noteOrder ASC")
    List<PdfPinNote> searchNotesByText(@Param("pinId") String pinId,
                                      @Param("searchTerm") String searchTerm,
                                      @Param("activeFlag") Boolean activeFlag);
    
    // Find notes in date range
    @Query("SELECT n FROM PdfPinNote n WHERE n.pin.recCode = :pinId " +
           "AND (:dateFrom IS NULL OR n.insertDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR n.insertDate <= :dateTo) " +
           "AND n.activeFlag = :activeFlag ORDER BY n.noteOrder ASC")
    List<PdfPinNote> findNotesInDateRange(@Param("pinId") String pinId,
                                         @Param("dateFrom") LocalDateTime dateFrom,
                                         @Param("dateTo") LocalDateTime dateTo,
                                         @Param("activeFlag") Boolean activeFlag);
    
    // Find notes by multiple pins
    @Query("SELECT n FROM PdfPinNote n WHERE n.pin.recCode IN :pinIds " +
           "AND n.activeFlag = :activeFlag ORDER BY n.insertDate DESC")
    List<PdfPinNote> findNotesByPins(@Param("pinIds") List<String> pinIds,
                                    @Param("activeFlag") Boolean activeFlag);
    
    // Get note statistics for user
    @Query("SELECT DATE(n.insertDate), COUNT(n) FROM PdfPinNote n " +
           "WHERE n.insertUser = :userId " +
           "AND (:dateFrom IS NULL OR n.insertDate >= :dateFrom) " +
           "AND (:dateTo IS NULL OR n.insertDate <= :dateTo) " +
           "AND n.activeFlag = :activeFlag " +
           "GROUP BY DATE(n.insertDate) ORDER BY DATE(n.insertDate)")
    List<Object[]> getNoteStatisticsByUser(@Param("userId") String userId,
                                          @Param("dateFrom") LocalDateTime dateFrom,
                                          @Param("dateTo") LocalDateTime dateTo,
                                          @Param("activeFlag") Boolean activeFlag);
    
    // Find recent notes across all pins
    @Query("SELECT n FROM PdfPinNote n " +
           "WHERE n.activeFlag = :activeFlag " +
           "ORDER BY n.insertDate DESC")
    List<PdfPinNote> findRecentNotes(@Param("activeFlag") Boolean activeFlag, Pageable pageable);
    
    // Find notes for pins in specific node gallery
    @Query("SELECT n FROM PdfPinNote n " +
           "JOIN n.pin p " +
           "WHERE p.nodeGallery.recCode = :nodeGalleryId " +
           "AND n.activeFlag = :activeFlag " +
           "ORDER BY n.insertDate DESC")
    List<PdfPinNote> findNotesByNodeGallery(@Param("nodeGalleryId") String nodeGalleryId,
                                           @Param("activeFlag") Boolean activeFlag);
    
    // Get notes summary for a pin (first and last note)
    @Query("SELECT MIN(n.noteOrder), MAX(n.noteOrder), COUNT(n) FROM PdfPinNote n " +
           "WHERE n.pin.recCode = :pinId AND n.activeFlag = :activeFlag")
    Object[] getNoteSummaryForPin(@Param("pinId") String pinId, @Param("activeFlag") Boolean activeFlag);
}