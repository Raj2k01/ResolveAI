package com.resolveai.incident.dto;

import com.resolveai.incident.enums.IncidentCategory;
import com.resolveai.incident.enums.IncidentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateIncidentRequest (
        @NotBlank(message = "Title is required")
        @Size(min = 5, max = 150)
        String title,

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 5000)
        String description,

        @NotNull(message = "Category is required")
        IncidentCategory category,

        @NotNull(message = "Priority is required")
        IncidentPriority priority,

        @Size(max = 100, message = "Assigned team cannot exceed 100 characters")
        String assignedTeam
){
}
