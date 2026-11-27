package dev.ruancmm.gerenciador_tarefas.core.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer unauthorizedResponseCustomizer() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
            pathItem.readOperations().forEach(operation -> {
                boolean isProtected = operation.getSecurity() != null
                        && !operation.getSecurity().isEmpty();
                if (isProtected) {
                    operation.getResponses().addApiResponse("401",
                        new io.swagger.v3.oas.models.responses.ApiResponse()
                            .description("Unauthorized: invalid or expired token"));
                }
            }));
    }
}
