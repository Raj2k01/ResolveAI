package com.resolveai.incident.messaging;

import com.fasterxml.jackson.databind.*;
import com.resolveai.incident.enums.EventType;
import com.resolveai.incident.event.*;
import com.resolveai.incident.service.*;
import com.resolveai.incident.util.KafkaTopics;
import org.slf4j.*;
import org.springframework.kafka.annotation.*;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation
        .Transactional;

@Component
public class IncidentCreatedConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(
                    IncidentCreatedConsumer.class
            );

    private static final String CONSUMER_NAME =
            "incident-created-consumer";

    private final ObjectMapper objectMapper;
    private final EventIdempotencyService
            idempotencyService;
    private final OutboxService outboxService;
    private final DeadLetterEventService
            deadLetterEventService;

    public IncidentCreatedConsumer(
            ObjectMapper objectMapper,
            EventIdempotencyService
                    idempotencyService,
            OutboxService outboxService,
            DeadLetterEventService
                    deadLetterEventService
    ) {
        this.objectMapper = objectMapper;
        this.idempotencyService =
                idempotencyService;
        this.outboxService = outboxService;
        this.deadLetterEventService =
                deadLetterEventService;
    }

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(
                    delay = 1000,
                    multiplier = 2.0,
                    maxDelay = 10000
            ),
            dltStrategy =
                    DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(
            topics = KafkaTopics.INCIDENT_CREATED,
            groupId =
                    "resolveai-incident-created-group"
    )
    @Transactional
    public void consume(String message)
            throws Exception {

        EventEnvelope envelope =
                objectMapper.readValue(
                        message,
                        EventEnvelope.class
                );

        if (idempotencyService.isProcessed(
                envelope.eventId()
        )) {
            log.info(
                    "Skipping duplicate event. eventId={}",
                    envelope.eventId()
            );

            return;
        }

        IncidentCreatedEvent payload =
                objectMapper.treeToValue(
                        envelope.payload(),
                        IncidentCreatedEvent.class
                );

        IncidentClassificationRequestedEvent
                classificationEvent =
                new IncidentClassificationRequestedEvent(
                        payload.incidentId(),
                        payload.incidentNumber(),
                        payload.title(),
                        payload.description(),
                        payload.priority()
                );

        outboxService.createEvent(
                EventType
                        .INCIDENT_CLASSIFICATION_REQUESTED
                        .name(),

                KafkaTopics
                        .INCIDENT_CLASSIFICATION_REQUESTED,

                "INCIDENT",
                payload.incidentId().toString(),
                envelope.correlationId(),
                classificationEvent
        );

        idempotencyService.markProcessed(
                envelope.eventId(),
                CONSUMER_NAME,
                envelope.eventType()
        );

        log.info(
                "Processed incident-created event. " +
                        "eventId={}, incidentId={}",
                envelope.eventId(),
                payload.incidentId()
        );
    }

    @DltHandler
    public void processDlt(String message) {
        deadLetterEventService.save(
                KafkaTopics.INCIDENT_CREATED,
                message,
                "Incident-created event exhausted retries"
        );
    }
}