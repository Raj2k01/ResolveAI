package com.resolveai.incident.controller;

import com.resolveai.incident.dto.CreateIncidentRequest;
import com.resolveai.incident.dto.IncidentResponse;
import com.resolveai.incident.dto.UpdateIncidentRequest;
import com.resolveai.incident.dto.UpdateIncidentStatusRequest;
import com.resolveai.incident.enums.IncidentPriority;
import com.resolveai.incident.enums.IncidentStatus;
import com.resolveai.incident.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService){
        this.incidentService=incidentService;
    }


    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(@Valid @RequestBody CreateIncidentRequest request){
        IncidentResponse response= incidentService.createIncident(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/{incidentId}")
     public ResponseEntity<IncidentResponse> getIncident(@PathVariable Long incidentId){
        return ResponseEntity.ok(incidentService.getIncidentById(incidentId));
     }

    @GetMapping
    public ResponseEntity<Page<IncidentResponse>> getIncidents(
            @RequestParam(required = false)
            IncidentStatus status,

            @RequestParam(required = false)
            IncidentPriority priority,

            @PageableDefault(
                    size = 10,
                    sort = "createdAt"
            )
            Pageable pageable
    ) {
        Page<IncidentResponse> response =
                incidentService.getIncidents(
                        status,
                        priority,
                        pageable
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{incidentId}")
    @PreAuthorize("""
        hasAnyRole(
            'SUPPORT_ENGINEER',
            'TEAM_LEAD',
            'ADMIN'
        )
        """)
    public ResponseEntity<IncidentResponse> updateIncident(
            @PathVariable Long incidentId,
            @Valid @RequestBody UpdateIncidentRequest request
    ) {
        return ResponseEntity.ok(
                incidentService.updateIncident(
                        incidentId,
                        request
                )
        );
    }

    @PatchMapping("/{incidentId}/status")
    @PreAuthorize("""
        hasAnyRole(
            'SUPPORT_ENGINEER',
            'TEAM_LEAD',
            'ADMIN'
        )
        """)
    public ResponseEntity<IncidentResponse> updateStatus(
            @PathVariable Long incidentId,
            @Valid @RequestBody
            UpdateIncidentStatusRequest request
    ) {
        return ResponseEntity.ok(
                incidentService.updateStatus(
                        incidentId,
                        request
                )
        );
    }

    @DeleteMapping("/{incidentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteIncident(
            @PathVariable Long incidentId
    ) {
        incidentService.deleteIncident(incidentId);

        return ResponseEntity.noContent().build();
    }



}
