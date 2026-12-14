package com.crm.gym.web.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Gym CRM API", version = "v1",
        description = "REST API to manage trainees, trainers and their trainings"))
@SecurityScheme(name = OpenApiConfig.BEARER_AUTH, type = SecuritySchemeType.HTTP, scheme = "bearer",
        bearerFormat = "JWT", description = "JWT returned by the login or by the profile registration")
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenApiCustomizer logoutEndpointCustomizer() {
        return openApi -> openApi.path(SecurityConfig.LOGOUT_PATH, new PathItem().post(new Operation()
                .tags(List.of("Authentication"))
                .summary("Logout")
                .description("Revokes the bearer token: it cannot be used again")
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Logged out"))
                        .addApiResponse("401", new ApiResponse().description("Missing, invalid or expired token")))));
    }
}
