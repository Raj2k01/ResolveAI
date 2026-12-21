package com.resolveai.incident.service;

import com.resolveai.incident.dto.CreateIncidentRequest;
import com.resolveai.incident.dto.IncidentResponse;
import com.resolveai.incident.dto.UpdateIncidentRequest;
import com.resolveai.incident.dto.UpdateIncidentStatusRequest;
import com.resolveai.incident.entity.Incident;
import com.resolveai.incident.enums.IncidentCategory;
import com.resolveai.incident.enums.IncidentPriority;
import com.resolveai.incident.enums.IncidentStatus;
import com.resolveai.incident.exception.ResourceNotFoundException;
import com.resolveai.incident.mapper.IncidentMapper;
import com.resolveai.incident.repository.IncidentRepository;
import com.resolveai.incident.security.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.resolveai.incident.entity.AppUser;
import com.resolveai.incident.enums.Role;
import com.resolveai.incident.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import com.resolveai.incident.util.CacheNames;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import com.resolveai.incident.event.IncidentCreatedEvent;
import com.resolveai.incident.enums.EventType;
import com.resolveai.incident.util.KafkaTopics;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;


@Service
@Transactional
public class IncidentServiceImpl implements IncidentService{


    private final IncidentMapper incidentMapper;
    private final IncidentRepository incidentRepository;
    private final CurrentUserService currentUserService;
    private final OutboxService outboxService;

    public IncidentServiceImpl(
            IncidentRepository incidentRepository,
            IncidentMapper incidentMapper,
            CurrentUserService currentUserService, OutboxService outboxService
    ) {
        this.incidentRepository = incidentRepository;
        this.incidentMapper = incidentMapper;
        this.currentUserService = currentUserService;
        this.outboxService = outboxService;
    }



    @Override
    public IncidentResponse createIncident(
            CreateIncidentRequest request
    ) {
        AppUser currentUser =
                currentUserService.getCurrentUser();

        Incident incident = new Incident();

        incident.setIncidentNumber(
                generateIncidentNumber()
        );

        incident.setTitle(request.title().trim());

        incident.setDescription(
                request.description().trim()
        );

        incident.setPriority(request.priority());
        incident.setReporter(currentUser);
        incident.setReporterEmail(
                currentUser.getEmail()
        );

        incident.setCategory(
                IncidentCategory.UNKNOWN
        );

        incident.setStatus(
                IncidentStatus.CLASSIFICATION_PENDING
        );

        Incident savedIncident =
                incidentRepository.save(incident);

        IncidentCreatedEvent event =
                new IncidentCreatedEvent(
                        savedIncident.getId(),
                        savedIncident.getIncidentNumber(),
                        savedIncident.getTitle(),
                        savedIncident.getDescription(),
                        savedIncident.getPriority().name(),
                        currentUser.getId(),
                        currentUser.getEmail()
                );

        outboxService.createEvent(
                EventType.INCIDENT_CREATED.name(),
                KafkaTopics.INCIDENT_CREATED,
                "INCIDENT",
                savedIncident.getId().toString(),
                UUID.randomUUID().toString(),
                event
        );

        return incidentMapper.toResponse(
                savedIncident
        );
    }



    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheNames.INCIDENT_BY_ID,
            key = "@currentUserService.getCurrentUserId()" +
                    " + ':' + #incidentId",
            unless = "#result == null"
    )
    public IncidentResponse getIncidentById(
            Long incidentId
    ) {
        Incident incident = findIncident(incidentId);

        verifyViewPermission(incident);

        return incidentMapper.toResponse(incident);
    }



    @Override
    @Transactional(readOnly = true)
    public Page<IncidentResponse> getIncidents(
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    ) {
        AppUser currentUser =
                currentUserService.getCurrentUser();

        Page<Incident> incidentPage;

        if (currentUserService.canViewAllIncidents()) {
            incidentPage = findAllAuthorizedIncidents(
                    status,
                    priority,
                    pageable
            );
        } else {
            incidentPage = findEmployeeIncidents(
                    currentUser.getId(),
                    status,
                    priority,
                    pageable
            );
        }

        return incidentPage.map(
                incidentMapper::toResponse
        );
    }


    @Override
    @CacheEvict(cacheNames = CacheNames.INCIDENT_BY_ID, allEntries = true)
    public IncidentResponse updateIncident( Long incidentId, UpdateIncidentRequest request
    ) {
        Incident incident = findIncident(incidentId);

        incident.setTitle(request.title().trim());
        incident.setDescription(
                request.description().trim()
        );
        incident.setCategory(request.category());
        incident.setPriority(request.priority());

        if (request.assignedTeam() != null &&
                !request.assignedTeam().isBlank()) {

            incident.setAssignedTeam(
                    request.assignedTeam().trim()
            );
        } else {
            incident.setAssignedTeam(null);
        }

        Incident updated = incidentRepository.save(incident);

        return incidentMapper.toResponse(updated);
    }




    @Override
    @CacheEvict(cacheNames = CacheNames.INCIDENT_BY_ID, allEntries = true)
    public IncidentResponse updateStatus(Long incidentId, UpdateIncidentStatusRequest request) {

        Incident incident = findIncident(incidentId);

        validateStatusUpdate(request);

        incident.setStatus(request.status());

        if (request.status() == IncidentStatus.RESOLVED ||
                request.status() == IncidentStatus.CLOSED) {

            incident.setResolutionSummary(
                    request.resolutionSummary().trim()
            );

            if (incident.getResolvedAt() == null) {
                incident.setResolvedAt(
                        LocalDateTime.now()
                );
            }
        } else {
            incident.setResolvedAt(null);

            if (request.resolutionSummary() != null) {
                incident.setResolutionSummary(
                        request.resolutionSummary().trim()
                );
            }
        }

        Incident updated = incidentRepository.save(incident);

        return incidentMapper.toResponse(updated);
    }


    @Override
    @CacheEvict(cacheNames = CacheNames.INCIDENT_BY_ID, allEntries = true)
    public void deleteIncident(Long incidentId) {
        Incident incident = findIncident(incidentId);
        incidentRepository.delete(incident);
    }

    private Incident findIncident(Long incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Incident not found with ID: " + incidentId
                        )
                );
    }

    private void validateStatusUpdate(
            UpdateIncidentStatusRequest request
    ) {
        boolean resolutionRequired =
                request.status() == IncidentStatus.RESOLVED ||
                        request.status() == IncidentStatus.CLOSED;

        boolean resolutionMissing =
                request.resolutionSummary() == null ||
                        request.resolutionSummary().isBlank();

        if (resolutionRequired && resolutionMissing) {
            throw new IllegalArgumentException(
                    "Resolution summary is required when an incident " +
                            "is resolved or closed"
            );
        }
    }

    private String generateIncidentNumber() {
        String datePart = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String randomPart = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        return "INC-" + datePart + "-" + randomPart;
    }

    private Page<Incident> findAllAuthorizedIncidents(
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    ) {
        if (status != null && priority != null) {
            return incidentRepository
                    .findByStatusAndPriority(
                            status,
                            priority,
                            pageable
                    );
        }

        if (status != null) {
            return incidentRepository
                    .findByStatus(status, pageable);
        }

        if (priority != null) {
            return incidentRepository
                    .findByPriority(priority, pageable);
        }

        return incidentRepository.findAll(pageable);
    }

    private Page<Incident> findEmployeeIncidents(
            Long reporterId,
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    ) {
        if (status != null && priority != null) {
            return incidentRepository
                    .findByReporterIdAndStatusAndPriority(
                            reporterId,
                            status,
                            priority,
                            pageable
                    );
        }

        if (status != null) {
            return incidentRepository
                    .findByReporterIdAndStatus(
                            reporterId,
                            status,
                            pageable
                    );
        }

        if (priority != null) {
            return incidentRepository
                    .findByReporterIdAndPriority(
                            reporterId,
                            priority,
                            pageable
                    );
        }

        return incidentRepository
                .findByReporterId(
                        reporterId,
                        pageable
                );
    }

    private void verifyViewPermission(Incident incident) {
        AppUser currentUser =
                currentUserService.getCurrentUser();

        boolean owner =
                incident.getReporter()
                        .getId()
                        .equals(currentUser.getId());

        if (!owner &&
                !currentUserService.canViewAllIncidents()) {

            throw new AccessDeniedException(
                    "You are not allowed to view this incident"
            );
        }
    }
}
