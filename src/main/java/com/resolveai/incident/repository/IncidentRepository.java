package com.resolveai.incident.repository;

import com.resolveai.incident.entity.Incident;
import com.resolveai.incident.enums.IncidentPriority;
import com.resolveai.incident.enums.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    boolean existsByIncidentNumber(String incidentNumber);

    Page<Incident> findByStatus(
            IncidentStatus status,
            Pageable pageable
    );

    Page<Incident> findByPriority(
            IncidentPriority priority,
            Pageable pageable
    );

    Page<Incident> findByStatusAndPriority(
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    );

    Page<Incident> findByReporterId(
            Long reporterId,
            Pageable pageable
    );

    Page<Incident> findByReporterIdAndStatus(
            Long reporterId,
            IncidentStatus status,
            Pageable pageable
    );

    Page<Incident> findByReporterIdAndPriority(
            Long reporterId,
            IncidentPriority priority,
            Pageable pageable
    );

    Page<Incident> findByReporterIdAndStatusAndPriority(
            Long reporterId,
            IncidentStatus status,
            IncidentPriority priority,
            Pageable pageable
    );
}
