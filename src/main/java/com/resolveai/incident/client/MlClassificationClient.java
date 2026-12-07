package com.resolveai.incident.client;

import com.resolveai.incident.dto.classification.*;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MlClassificationClient {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MlClassificationClient.class
            );

    private final RestClient mlRestClient;

    public MlClassificationClient(
            RestClient mlRestClient
    ) {
        this.mlRestClient = mlRestClient;
    }

    @Retry(name = "mlService")
    @CircuitBreaker(
            name = "mlService",
            fallbackMethod = "classificationFallback"
    )
    @Bulkhead(
            name = "mlService",
            type = Bulkhead.Type.SEMAPHORE
    )
    public ClassificationResponse classify(
            ClassificationRequest request
    ) {
        ClassificationResponse response =
                mlRestClient
                        .post()
                        .uri("/api/v1/classify")
                        .body(request)
                        .retrieve()
                        .body(
                                ClassificationResponse.class
                        );

        if (response == null) {
            throw new IllegalStateException(
                    "ML service returned an empty response"
            );
        }

        return response;
    }

    private ClassificationResponse
    classificationFallback(
            ClassificationRequest request,
            Throwable throwable
    ) {
        log.warn(
                "ML classification unavailable. " +
                        "incidentId={}, error={}",
                request.incidentId(),
                throwable.getMessage()
        );

        return ClassificationResponse.pending(
                request.incidentId(),
                "Classification service is temporarily " +
                        "unavailable. The incident remains queued."
        );
    }
}