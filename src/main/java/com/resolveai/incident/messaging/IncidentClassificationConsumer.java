package com.resolveai.incident.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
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
public class IncidentClassificationConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(
                    IncidentClassificationConsumer.class
            );

    private static final String CONSUMER_NAME =
            "classification-requested-consumer";

    private final ObjectMapper objectMapper;
    private final EventIdempotencyService
            idempotencyService;
    private final DeadLetterEventService
            deadLetterEventService;

    public IncidentClassificationConsumer(
            ObjectMapper objectMapper,
            EventIdempotencyService
                    idempotencyService,
            DeadLetterEventService
                    deadLetterEventService
    ) {
        this.objectMapper = objectMapper;
        this.idempotencyService =
                idempotencyService;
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
            topics =
                    KafkaTopics
                            .INCIDENT_CLASSIFICATION_REQUESTED,
            groupId =
                    "resolveai-classification-group"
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
                    "Skipping duplicate classification " +
                            "request. eventId={}",
                    envelope.eventId()
            );

            return;
        }

        IncidentClassificationRequestedEvent
                payload =
                objectMapper.treeToValue(
                        envelope.payload(),
                        IncidentClassificationRequestedEvent
                                .class
                );

        /*
         * Phase 6 will call the FastAPI
         * classification service here.
         */

        log.info(
                "Classification requested. " +
                        "incidentId={}, title={}",
                payload.incidentId(),
                payload.title()
        );

        idempotencyService.markProcessed(
                envelope.eventId(),
                CONSUMER_NAME,
                envelope.eventType()
        );
    }

    @DltHandler
    public void processDlt(String message) {
        deadLetterEventService.save(
                KafkaTopics
                        .INCIDENT_CLASSIFICATION_REQUESTED,
                message,
                "Classification request exhausted retries"
        );
    }
}