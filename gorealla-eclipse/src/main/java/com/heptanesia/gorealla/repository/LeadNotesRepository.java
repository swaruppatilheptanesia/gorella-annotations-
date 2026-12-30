package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadNotes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadNotesRepository extends JpaRepository<LeadNotes, String> {
    
    Optional<LeadNotes> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Page<LeadNotes> findByActiveFlag(Boolean activeFlag,Pageable pageable);
    
    // Find all notes for a lead
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.noteTimestamp DESC")
    List<LeadNotes> findByEventLeadId(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    Page<LeadNotes> findByEventLeadIdAndActiveFlag(
            String eventLeadId,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find by note type
    List<LeadNotes> findByEventLeadIdAndNoteTypeAndActiveFlag(
            String eventLeadId,
            String noteType,
            Boolean activeFlag);
    
    // Find by category
    List<LeadNotes> findByEventLeadIdAndNoteCategoryAndActiveFlag(
            String eventLeadId,
            String noteCategory,
            Boolean activeFlag);
    
    // Find audio notes
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.noteType = 'Audio' " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.noteTimestamp DESC")
    List<LeadNotes> findAudioNotes(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find text notes
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.noteType = 'Text' " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.noteTimestamp DESC")
    List<LeadNotes> findTextNotes(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find important notes
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.isImportant = true " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.noteTimestamp DESC")
    List<LeadNotes> findImportantNotes(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // AI ANALYSIS QUERIES (IMPORTANT)
    // Find notes requiring AI analysis
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.isAnalyzedByAI = false " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.noteTimestamp ASC")
    List<LeadNotes> findUnanalyzedNotes(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find notes with sentiment
    @Query("SELECT ln FROM LeadNotes ln WHERE " +
           "ln.eventLeadId = :eventLeadId " +
           "AND ln.aiSentimentScore IS NOT NULL " +
           "AND ln.activeFlag = :activeFlag " +
           "ORDER BY ln.aiSentimentScore DESC")
    List<LeadNotes> findNotesWithSentiment(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Search notes
    @Query(value = "SELECT * FROM LeadNotes ln WHERE " +
           "ln.EventLeadId = :eventLeadId " +
           "AND MATCH(ln.NoteText, ln.AudioTranscription) AGAINST(:searchTerm IN NATURAL LANGUAGE MODE) " +
           "AND ln.ActiveFlag = :activeFlag",
           nativeQuery = true)
    List<LeadNotes> searchNotes(
            @Param("eventLeadId") String eventLeadId,
            @Param("searchTerm") String searchTerm,
            @Param("activeFlag") Boolean activeFlag);
    
    @Modifying
    @Query("UPDATE LeadNotes ln SET " +
           "ln.activeFlag = false, " +
           "ln.updateDate = CURRENT_TIMESTAMP, " +
           "ln.updateUser = :userId " +
           "WHERE ln.recCode = :noteId")
    void softDelete(@Param("noteId") String noteId, @Param("userId") String userId);
}