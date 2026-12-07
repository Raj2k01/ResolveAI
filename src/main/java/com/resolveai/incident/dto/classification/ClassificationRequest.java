package com.resolveai.incident.dto.classification;

public record ClassificationRequest(
        Long incidentId,
        String title,
        String description
) {
}