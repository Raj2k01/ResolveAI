package com.resolveai.incident.dto;

import com.resolveai.incident.enums.IncidentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(

        @NotBlank(message = "Title is required")
        @Size(
                min = 5,
                max = 150,
                message = "Title must contain between 5 and 150 characters"
        )
        String title,

        @NotBlank(message = "Description is required")
        @Size(
                min = 10,
                max = 5000,
                message = "Description must contain between 10 and 5000 characters"
        )
        String description,

        @NotNull(message = "Priority is required")
        IncidentPriority priority
) {
}