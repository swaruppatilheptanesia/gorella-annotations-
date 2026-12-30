package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadMedia;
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
public interface LeadMediaRepository extends JpaRepository<LeadMedia, String> {
    
    Optional<LeadMedia> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    Page<LeadMedia> findByActiveFlag(boolean activeFLag,Pageable pageable);
    
    // Find all media for a lead
    @Query("SELECT lm FROM LeadMedia lm WHERE " +
           "lm.eventLeadId = :eventLeadId " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.uploadedTimestamp DESC")
    List<LeadMedia> findByEventLeadId(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    Page<LeadMedia> findByEventLeadIdAndActiveFlag(
            String eventLeadId,
            Boolean activeFlag,
            Pageable pageable);
    
    // Find by media type
    List<LeadMedia> findByEventLeadIdAndMediaTypeAndActiveFlag(
            String eventLeadId,
            String mediaType,
            Boolean activeFlag);
    
    // Find by category
    List<LeadMedia> findByEventLeadIdAndMediaCategoryAndActiveFlag(
            String eventLeadId,
            String mediaCategory,
            Boolean activeFlag);
    
    // OCR-SPECIFIC QUERIES (IMPORTANT)
    // Find contact cards
    @Query("SELECT lm FROM LeadMedia lm WHERE " +
           "lm.eventLeadId = :eventLeadId " +
           "AND lm.mediaCategory = 'ContactCard' " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.uploadedTimestamp DESC")
    List<LeadMedia> findContactCards(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find media pending OCR processing
    @Query("SELECT lm FROM LeadMedia lm WHERE " +
           "lm.isOCRProcessed = false " +
           "AND lm.mediaCategory = 'ContactCard' " +
           "AND lm.ocrStatus IN ('Pending', 'Failed') " +
           "AND lm.activeFlag = :activeFlag " +
           "ORDER BY lm.uploadedTimestamp ASC")
    List<LeadMedia> findPendingOCRProcessing(@Param("activeFlag") Boolean activeFlag);
    
    // Find by OCR status
    List<LeadMedia> findByOcrStatusAndActiveFlag(String ocrStatus, Boolean activeFlag);
    
    // Find successfully OCR processed
    @Query("SELECT lm FROM LeadMedia lm WHERE " +
           "lm.eventLeadId = :eventLeadId " +
           "AND lm.isOCRProcessed = true " +
           "AND lm.ocrStatus = 'Completed' " +
           "AND lm.activeFlag = :activeFlag")
    List<LeadMedia> findOCRProcessed(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find manually verified media
    @Query("SELECT lm FROM LeadMedia lm WHERE " +
           "lm.eventLeadId = :eventLeadId " +
           "AND lm.isManuallyVerified = true " +
           "AND lm.activeFlag = :activeFlag")
    List<LeadMedia> findManuallyVerified(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Update OCR status
    @Modifying
    @Query("UPDATE LeadMedia lm SET " +
           "lm.isOCRProcessed = true, " +
           "lm.ocrStatus = 'Completed', " +
           "lm.ocrProcessedDate = CURRENT_TIMESTAMP, " +
           "lm.updateDate = CURRENT_TIMESTAMP " +
           "WHERE lm.recCode = :mediaId")
    void markOCRCompleted(@Param("mediaId") String mediaId);
    
    @Modifying
    @Query("UPDATE LeadMedia lm SET " +
           "lm.activeFlag = false, " +
           "lm.updateDate = CURRENT_TIMESTAMP, " +
           "lm.updateUser = :userId " +
           "WHERE lm.recCode = :mediaId")
    void softDelete(@Param("mediaId") String mediaId, @Param("userId") String userId);
}