package com.resolveai.incident.dto.classification;

public record ClassificationResponse(
        Long incidentId,
        String category,
        String suggestedPriority,
        String assignedTeam,
        double confidence,
        String modelVersion,
        String processingStatus,
        String message
) {

    public static ClassificationResponse pending(
            Long incidentId,
            String message
    ) {
        return new ClassificationResponse(
                incidentId,
                "UNKNOWN",
                "UNKNOWN",
                null,
                0.0,
                "unavailable",
                "PENDING",
                message
        );
    }
}