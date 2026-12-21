package com.resolveai.incident.repository;

import com.resolveai.incident.entity.DeadLetterEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeadLetterEventRepository
        extends JpaRepository<DeadLetterEvent, Long> {
}