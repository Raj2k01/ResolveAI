package com.resolveai.incident.config;

import com.resolveai.incident.util.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.*;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic incidentCreatedTopic() {
        return TopicBuilder
                .name(KafkaTopics.INCIDENT_CREATED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic classificationRequestedTopic() {
        return TopicBuilder
                .name(
                        KafkaTopics
                                .INCIDENT_CLASSIFICATION_REQUESTED
                )
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic incidentClassifiedTopic() {
        return TopicBuilder
                .name(KafkaTopics.INCIDENT_CLASSIFIED)
                .partitions(3)
                .replicas(1)
                .build();
    }
}