package com.resolveai.incident.publisher;

import com.resolveai.incident.entity.OutboxEvent;
import com.resolveai.incident.enums.OutboxStatus;
import com.resolveai.incident.repository
        .OutboxEventRepository;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation
        .Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation
        .Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(
                    OutboxPublisher.class
            );

    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String>
            kafkaTemplate;
    private final int batchSize;
    private final int maximumRetries;

    public OutboxPublisher(
            OutboxEventRepository repository,
            KafkaTemplate<String, String>
                    kafkaTemplate,

            @Value("${application.outbox.batch-size:50}")
            int batchSize,

            @Value("${application.outbox.maximum-retries:10}")
            int maximumRetries
    ) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.batchSize = batchSize;
        this.maximumRetries = maximumRetries;
    }

    @Scheduled(
            fixedDelayString =
                    "${application.outbox.fixed-delay-ms:2000}"
    )
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> events =
                repository.findEventsForPublishing(
                        List.of(
                                OutboxStatus.PENDING
                        ),
                        LocalDateTime.now(),
                        PageRequest.of(0, batchSize)
                );

        for (OutboxEvent event : events) {
            publish(event);
        }
    }

    private void publish(OutboxEvent event) {
        try {
            event.setStatus(
                    OutboxStatus.PUBLISHING
            );

            kafkaTemplate.send(
                    event.getTopicName(),
                    event.getPartitionKey(),
                    event.getEventPayload()
            ).get(10, TimeUnit.SECONDS);

            event.setStatus(
                    OutboxStatus.PUBLISHED
            );

            event.setPublishedAt(
                    LocalDateTime.now()
            );

            event.setLastError(null);

            log.info(
                    "Published outbox event. " +
                            "eventId={}, type={}, topic={}",
                    event.getId(),
                    event.getEventType(),
                    event.getTopicName()
            );

        } catch (Exception exception) {
            int retries =
                    event.getRetryCount() + 1;

            event.setRetryCount(retries);

            event.setLastError(
                    truncate(exception.getMessage())
            );

            if (retries >= maximumRetries) {
                event.setStatus(
                        OutboxStatus.FAILED
                );
            } else {
                event.setStatus(
                        OutboxStatus.PENDING
                );

                event.setNextAttemptAt(
                        calculateNextAttempt(retries)
                );
            }

            log.error(
                    "Failed to publish outbox event. " +
                            "eventId={}, retryCount={}",
                    event.getId(),
                    retries,
                    exception
            );
        }
    }

    private LocalDateTime calculateNextAttempt(
            int retryCount
    ) {
        long delaySeconds = Math.min(
                300,
                (long) Math.pow(2, retryCount)
        );

        return LocalDateTime.now()
                .plusSeconds(delaySeconds);
    }

    private String truncate(String value) {
        if (value == null) {
            return "Unknown Kafka publishing error";
        }

        return value.length() <= 2000
                ? value
                : value.substring(0, 2000);
    }
}