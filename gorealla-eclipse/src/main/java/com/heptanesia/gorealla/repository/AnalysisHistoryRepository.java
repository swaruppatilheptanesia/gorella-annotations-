package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.AnalysisHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisHistoryRepository extends JpaRepository<AnalysisHistory, String> {
    List<AnalysisHistory> findByEventLeadIdAndActiveFlagOrderByChangeTimestampDesc(
            String eventLeadId, Boolean activeFlag);
}