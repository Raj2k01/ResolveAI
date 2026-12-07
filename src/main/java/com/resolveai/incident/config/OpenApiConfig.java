package com.resolveai.incident.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI resolveAiOpenApi() {
        String schemeName = "bearerAuth";

        SecurityScheme securityScheme =
                new SecurityScheme()
                        .name(schemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT");

        return new OpenAPI()
                .info(
                        new Info()
                                .title("ResolveAI Incident API")
                                .version("1.0")
                                .description(
                                        "AI-assisted incident management API"
                                )
                )
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        schemeName,
                                        securityScheme
                                )
                )
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(schemeName)
                );
    }
}