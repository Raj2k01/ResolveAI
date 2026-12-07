package com.resolveai.incident.service;

import com.resolveai.incident.exception
        .RateLimitExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AiRateLimitService {

    private static final DefaultRedisScript<Long>
            RATE_LIMIT_SCRIPT;

    static {
        RATE_LIMIT_SCRIPT =
                new DefaultRedisScript<>();

        RATE_LIMIT_SCRIPT.setResultType(Long.class);

        RATE_LIMIT_SCRIPT.setScriptText("""
                local current =
                    redis.call('INCR', KEYS[1])

                if current == 1 then
                    redis.call(
                        'EXPIRE',
                        KEYS[1],
                        ARGV[1]
                    )
                end

                return current
                """);
    }

    private final StringRedisTemplate redisTemplate;
    private final long limit;

    public AiRateLimitService(
            StringRedisTemplate redisTemplate,
            @Value("${application.ai-rate-limit.requests-per-minute:5}")
            long limit
    ) {
        this.redisTemplate = redisTemplate;
        this.limit = limit;
    }

    public void checkAllowed(Long userId) {
        long minuteBucket =
                Instant.now().getEpochSecond() / 60;

        String key =
                "resolveai:rate-limit:classification:" +
                        userId + ":" + minuteBucket;

        Long count = redisTemplate.execute(
                RATE_LIMIT_SCRIPT,
                List.of(key),
                "60"
        );

        if (count > limit) {
            throw new RateLimitExceededException(
                    "Classification request limit exceeded. " +
                            "Maximum allowed: " +
                            limit +
                            " requests per minute."
            );
        }
    }
}