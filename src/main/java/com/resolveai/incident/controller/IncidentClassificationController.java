package com.resolveai.incident.controller;

import com.resolveai.incident.dto.classification
        .ClassificationResponse;
import com.resolveai.incident.service
        .IncidentClassificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost
        .PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        "/api/v1/incidents/{incidentId}/classification"
)
public class IncidentClassificationController {

    private final IncidentClassificationService
            classificationService;

    public IncidentClassificationController(
            IncidentClassificationService
                    classificationService
    ) {
        this.classificationService =
                classificationService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ClassificationResponse>
    classify(
            @PathVariable Long incidentId
    ) {
        return ResponseEntity.ok(
                classificationService.classify(
                        incidentId
                )
        );
    }
}