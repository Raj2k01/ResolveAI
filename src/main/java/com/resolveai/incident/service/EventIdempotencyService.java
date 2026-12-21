package com.resolveai.incident.service;

import com.resolveai.incident.entity.ProcessedEvent;
import com.resolveai.incident.repository
        .ProcessedEventRepository;
import org.springframework.dao
        .DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EventIdempotencyService {

    private final ProcessedEventRepository repository;

    public EventIdempotencyService(
            ProcessedEventRepository repository
    ) {
        this.repository = repository;
    }

    public boolean isProcessed(UUID eventId) {
        return repository.existsById(eventId);
    }

    public void markProcessed(
            UUID eventId,
            String consumerName,
            String eventType
    ) {
        repository.saveAndFlush(
                new ProcessedEvent(
                        eventId,
                        consumerName,
                        eventType
                )
        );
    }
}