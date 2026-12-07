package com.resolveai.incident.service;

import com.resolveai.incident.client
        .MlClassificationClient;
import com.resolveai.incident.dto.classification.*;
import com.resolveai.incident.entity.Incident;
import com.resolveai.incident.exception
        .ResourceNotFoundException;
import com.resolveai.incident.repository
        .IncidentRepository;
import com.resolveai.incident.security
        .CurrentUserService;
import org.springframework.security.access
        .AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation
        .Transactional;

@Service
public class IncidentClassificationService {

    private final IncidentRepository incidentRepository;
    private final CurrentUserService currentUserService;
    private final AiRateLimitService rateLimitService;
    private final MlClassificationClient mlClient;

    public IncidentClassificationService(
            IncidentRepository incidentRepository,
            CurrentUserService currentUserService,
            AiRateLimitService rateLimitService,
            MlClassificationClient mlClient
    ) {
        this.incidentRepository = incidentRepository;
        this.currentUserService = currentUserService;
        this.rateLimitService = rateLimitService;
        this.mlClient = mlClient;
    }

    @Transactional(readOnly = true)
    public ClassificationResponse classify(
            Long incidentId
    ) {
        Incident incident = incidentRepository
                .findById(incidentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Incident not found with ID: " +
                                        incidentId
                        )
                );

        var currentUser =
                currentUserService.getCurrentUser();

        boolean owner =
                incident.getReporter()
                        .getId()
                        .equals(currentUser.getId());

        if (!owner &&
                !currentUserService.canViewAllIncidents()) {

            throw new AccessDeniedException(
                    "You are not allowed to classify " +
                            "this incident"
            );
        }

        rateLimitService.checkAllowed(
                currentUser.getId()
        );

        ClassificationRequest request =
                new ClassificationRequest(
                        incident.getId(),
                        incident.getTitle(),
                        incident.getDescription()
                );

        return mlClient.classify(request);
    }
}