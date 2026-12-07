package com.resolveai.incident.service;

import com.resolveai.incident.dto.CreateIncidentRequest;
import com.resolveai.incident.dto.IncidentResponse;
import com.resolveai.incident.dto.UpdateIncidentRequest;
import com.resolveai.incident.dto.UpdateIncidentStatusRequest;
import com.resolveai.incident.enums.IncidentPriority;
import com.resolveai.incident.enums.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface IncidentService {

    IncidentResponse createIncident(CreateIncidentRequest request);
    IncidentResponse getIncidentById(Long incidentId);

    Page<IncidentResponse> getIncidents(
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    );

    IncidentResponse updateIncident(
            Long incidentId,
            UpdateIncidentRequest request
    );

    IncidentResponse updateStatus(
            Long incidentId,
            UpdateIncidentStatusRequest request
    );

    void deleteIncident(Long incidentId);
}
