package com.coworkhub.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CoWorkHub API")
                        .version("1.0.0")
                        .description("""
                                REST API para la gestión de espacios de coworking.

                                Permite administrar sedes, salas, equipamientos,
                                miembros, planes, reservas y servicios adicionales.

                                Autenticación mediante JWT.
                                """)
                )
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(
                        new SecurityRequirement().addList("bearerAuth")
                );
    }
    @Bean
public GroupedOpenApi catalogosApi() {
    return GroupedOpenApi.builder()
            .group("Catalogos")
            .pathsToMatch(
                    "/api/locations/**",
                    "/api/rooms/**",
                    "/api/equipment/**",
                    "/api/additional-services/**",
                    "/api/membership-plans/**"
            )
            .build();
}

@Bean
public GroupedOpenApi operacionesApi() {
    return GroupedOpenApi.builder()
            .group("Operaciones")
            .pathsToMatch(
                    "/api/bookings/**",
                    "/api/disponibilidad/**",
                    "/api/members/**"
            )
            .build();
}

@Bean
public GroupedOpenApi autenticacionApi() {
    return GroupedOpenApi.builder()
            .group("Autenticacion")
            .pathsToMatch(
                    "/api/auth/**",
                    "/api/user-accounts/**"
            )
            .build();
}
}