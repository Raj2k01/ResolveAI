package com.resolveai.incident.dto;

import com.resolveai.incident.enums.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateIncidentStatusRequest(
        @NotNull(message = "Status is required")
        IncidentStatus status,

        @Size(max = 5000, message = "Resolution summary cannot exceed 5000 characters")
        String resolutionSummary
) {

}
