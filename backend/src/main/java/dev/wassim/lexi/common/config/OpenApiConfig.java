package dev.wassim.lexi.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Lexi API",
                version = "V1",
                description = "REST API documentation for Lexi",
                contact = @Contact(
                        name = "Lexi Development Team"
                )
        )
)
public class OpenApiConfig {
}
