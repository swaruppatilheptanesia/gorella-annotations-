package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadAnalysisRepository extends JpaRepository<LeadAnalysis, String> {
    
    Optional<LeadAnalysis> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
    // Find all analyses for a lead (versioned)
    @Query("SELECT la FROM LeadAnalysis la WHERE " +
           "la.eventLeadId = :eventLeadId " +
           "AND la.activeFlag = :activeFlag " +
           "ORDER BY la.analysisVersion DESC")
    List<LeadAnalysis> findByEventLeadId(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find latest analysis
    @Query("SELECT la FROM LeadAnalysis la WHERE " +
           "la.eventLeadId = :eventLeadId " +
           "AND la.activeFlag = :activeFlag " +
           "ORDER BY la.analysisVersion DESC")
    Optional<LeadAnalysis> findLatestAnalysis(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
    
    // Find by version
    Optional<LeadAnalysis> findByEventLeadIdAndAnalysisVersionAndActiveFlag(
            String eventLeadId,
            Integer analysisVersion,
            Boolean activeFlag);
    
    // Find by buying intent
    List<LeadAnalysis> findByBuyingIntentAndActiveFlag(String buyingIntent, Boolean activeFlag);
    
    // Statistics
    @Query("SELECT " +
           "COUNT(la) as totalAnalyses, " +
           "AVG(la.currentTemperatureScore) as avgScore, " +
           "AVG(la.aiConfidenceLevel) as avgConfidence " +
           "FROM LeadAnalysis la WHERE " +
           "la.eventLeadId = :eventLeadId " +
           "AND la.activeFlag = :activeFlag")
    Object[] getAnalysisSummary(
            @Param("eventLeadId") String eventLeadId,
            @Param("activeFlag") Boolean activeFlag);
}