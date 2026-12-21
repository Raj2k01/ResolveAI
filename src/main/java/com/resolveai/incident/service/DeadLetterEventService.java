package com.resolveai.incident.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolveai.incident.entity
        .DeadLetterEvent;
import com.resolveai.incident.event
        .EventEnvelope;
import com.resolveai.incident.repository
        .DeadLetterEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation
        .Transactional;

@Service
public class DeadLetterEventService {

    private final DeadLetterEventRepository repository;
    private final ObjectMapper objectMapper;

    public DeadLetterEventService(
            DeadLetterEventRepository repository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void save(
            String sourceTopic,
            String message,
            String failureReason
    ) {
        DeadLetterEvent event =
                new DeadLetterEvent();

        event.setSourceTopic(sourceTopic);
        event.setEventPayload(message);
        event.setFailureReason(failureReason);
        event.setResolved(false);

        try {
            EventEnvelope envelope =
                    objectMapper.readValue(
                            message,
                            EventEnvelope.class
                    );

            event.setEventId(envelope.eventId());
            event.setEventType(
                    envelope.eventType()
            );

        } catch (Exception ignored) {
            event.setEventType("UNKNOWN");
        }

        repository.save(event);
    }
}