package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.LeadActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadActivityLogRepository extends JpaRepository<LeadActivityLog, String> {
    List<LeadActivityLog> findByEventLeadIdAndActiveFlagOrderByActivityTimestampDesc(
            String eventLeadId, Boolean activeFlag);
    
    
    Optional<LeadActivityLog> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
    
      
    List<LeadActivityLog> findByEventLeadIdAndActiveFlag(String eventLeadId, Boolean activeFlag);
}