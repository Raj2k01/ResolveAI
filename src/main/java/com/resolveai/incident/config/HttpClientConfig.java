package com.resolveai.incident.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.context.annotation.*;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class HttpClientConfig {

    @Bean
    RestClient mlRestClient(
            RestClient.Builder builder,
            @Value("${application.ml-service.base-url}")
            String baseUrl
    ) {
        ClientHttpRequestFactory requestFactory =
                ClientHttpRequestFactoryBuilder
                        .detect()
                        .build();

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}