package com.resolveai.incident.service;

import com.fasterxml.jackson.core
        .JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.resolveai.incident.entity.OutboxEvent;
import com.resolveai.incident.enums.OutboxStatus;
import com.resolveai.incident.event.EventEnvelope;
import com.resolveai.incident.repository
        .OutboxEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class OutboxService {

    private final OutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxService(
            OutboxEventRepository repository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public UUID createEvent(
            String eventType,
            String topic,
            String aggregateType,
            String aggregateId,
            String correlationId,
            Object payload
    ) {
        UUID eventId = UUID.randomUUID();

        JsonNode payloadNode =
                objectMapper.valueToTree(payload);

        EventEnvelope envelope =
                new EventEnvelope(
                        eventId,
                        eventType,
                        1,
                        aggregateType,
                        aggregateId,
                        Instant.now(),
                        correlationId,
                        payloadNode
                );

        OutboxEvent outboxEvent =
                new OutboxEvent();

        outboxEvent.setId(eventId);
        outboxEvent.setEventType(eventType);
        outboxEvent.setTopicName(topic);
        outboxEvent.setAggregateType(
                aggregateType
        );
        outboxEvent.setAggregateId(aggregateId);
        outboxEvent.setPartitionKey(aggregateId);
        outboxEvent.setStatus(
                OutboxStatus.PENDING
        );
        outboxEvent.setRetryCount(0);

        try {
            outboxEvent.setEventPayload(
                    objectMapper
                            .writeValueAsString(envelope)
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to serialize outbox event",
                    exception
            );
        }

        repository.save(outboxEvent);

        return eventId;
    }
}