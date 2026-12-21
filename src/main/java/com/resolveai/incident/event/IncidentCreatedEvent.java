package com.resolveai.incident.event;

public record IncidentCreatedEvent (
        Long incidentId,
        String incidentNumber,
        String title,
        String description,
        String priority,
        Long reporterId,
        String reporterEmail
){
}
