package com.resolveai.incident.event;

public record IncidentClassificationRequestedEvent(
        Long incidentId,
        String incidentNumber,
        String title,
        String description,
        String currentPriority
) {

}
