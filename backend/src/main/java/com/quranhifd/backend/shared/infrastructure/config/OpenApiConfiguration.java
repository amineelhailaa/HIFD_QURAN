package com.quranhifd.backend.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI hifdQuranOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Hifd Quran API")
                .version("1.0.0")
                .description("REST API for Quran data, identity management, and memorization tracking.")
                .contact(new Contact().name("Hifd Quran Team"))
                .license(new License().name("MIT")))
            .externalDocs(new ExternalDocumentation()
                .description("Project Repository")
                .url("https://github.com/ISTIFANO/Elearning-9or2an"))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth",
                    new SecurityScheme()
                        .name("bearerAuth")
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Enter a valid Keycloak JWT access token")));
    }
}