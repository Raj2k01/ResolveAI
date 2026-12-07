package com.resolveai.incident.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolveai.incident.dto.IncidentResponse;
import com.resolveai.incident.util.CacheNames;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.*;
import org.springframework.data.redis.cache.*;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.*;

import java.time.Duration;
import java.util.Map;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper
    ) {
        RedisSerializationContext.SerializationPair<String>
                keySerializer =
                RedisSerializationContext
                        .SerializationPair
                        .fromSerializer(
                                new StringRedisSerializer()
                        );

        Jackson2JsonRedisSerializer<IncidentResponse>
                incidentSerializer =
                new Jackson2JsonRedisSerializer<>(
                        objectMapper,
                        IncidentResponse.class
                );

        RedisCacheConfiguration defaults =
                RedisCacheConfiguration
                        .defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(5))
                        .disableCachingNullValues()
                        .prefixCacheNameWith(
                                "resolveai:"
                        )
                        .serializeKeysWith(keySerializer);

        RedisCacheConfiguration incidentCache =
                defaults
                        .entryTtl(Duration.ofMinutes(10))
                        .serializeValuesWith(
                                RedisSerializationContext
                                        .SerializationPair
                                        .fromSerializer(
                                                incidentSerializer
                                        )
                        );

        return RedisCacheManager
                .builder(connectionFactory)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(
                        Map.of(
                                CacheNames.INCIDENT_BY_ID,
                                incidentCache
                        )
                )
                .transactionAware()
                .build();
    }
}