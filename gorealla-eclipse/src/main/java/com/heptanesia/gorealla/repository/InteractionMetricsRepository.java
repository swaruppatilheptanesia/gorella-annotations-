package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.sales.InteractionMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InteractionMetricsRepository extends JpaRepository<InteractionMetrics, String> {
    Optional<InteractionMetrics> findByInteractionIdAndActiveFlag(
            String interactionId, Boolean activeFlag);
}