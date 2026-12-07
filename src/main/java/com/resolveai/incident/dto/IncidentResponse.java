package com.resolveai.incident.dto;

import com.resolveai.incident.enums.IncidentCategory;
import com.resolveai.incident.enums.IncidentPriority;
import com.resolveai.incident.enums.IncidentStatus;

import java.time.LocalDateTime;

public record IncidentResponse(
        Long id,
        String incidentNumber,
        String title,
        String description,
        IncidentCategory category,
        IncidentPriority priority,
        IncidentStatus status,
        String reporterEmail,
        String assignedTeam,
        String resolutionSummary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt
) {
}
