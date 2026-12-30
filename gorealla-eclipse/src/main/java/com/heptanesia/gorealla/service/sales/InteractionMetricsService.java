package com.heptanesia.gorealla.service.sales;

import com.heptanesia.gorealla.dto.sales.InteractionMetricsDTO;

public interface InteractionMetricsService {
    
    // Basic CRUD operations
    InteractionMetricsDTO createInteractionMetrics(InteractionMetricsDTO interactionMetricsDTO);
    InteractionMetricsDTO updateInteractionMetrics(String recCode, InteractionMetricsDTO interactionMetricsDTO);
    InteractionMetricsDTO getInteractionMetricsById(String recCode);
    InteractionMetricsDTO getInteractionMetricsByInteraction(String interactionId);
    void deleteInteractionMetrics(String recCode, String userId);
}
