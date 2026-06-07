package com.wasac.billing.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "WASAC Utility Billing System API",
                version = "1.0.0",
                description = """
                        REST API for the WASAC / Rwanda Energy Group utility billing platform.

                        **Modules:** Authentication, Customers, Meters, Meter Readings, Tariffs, \
                        Billing Configuration, Bills, Payments, Dashboard, Notifications, Users, Profile.

                        **Roles:** ADMIN (full access), OPERATOR (operations), FINANCE (bill/payment approval), CUSTOMER (portal).

                        **How to authorize:** Call `POST /api/v1/auth/login`, copy `data.token` from the response, \
                        click **Authorize** above, and enter: `Bearer <your-token>`
                        """,
                contact = @Contact(name = "WASAC Support", email = "support@wasac.rw"),
                license = @License(name = "Internal use", url = "https://www.wasac.rw")
        )
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT Bearer token from POST /api/v1/auth/login",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI wasacOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local development"),
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local (default port)")
                ));
    }

    @Bean
    public GroupedOpenApi wasacApiGroup() {
        return GroupedOpenApi.builder()
                .group("wasac-billing")
                .displayName("WASAC Billing API v1")
                .pathsToMatch("/api/v1/**")
                .build();
    }
}
