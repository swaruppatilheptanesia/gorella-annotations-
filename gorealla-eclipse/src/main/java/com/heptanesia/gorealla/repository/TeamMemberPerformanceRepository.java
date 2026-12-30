package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.TeamMemberPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberPerformanceRepository extends JpaRepository<TeamMemberPerformance, String> {
	
	Optional<TeamMemberPerformance> findByRecCodeAndActiveFlag(String recCode, Boolean activeFlag);
	
	
    List<TeamMemberPerformance> findByEventIdAndPeriodTypeAndActiveFlag(
            String eventId, String periodType, Boolean activeFlag);
}
