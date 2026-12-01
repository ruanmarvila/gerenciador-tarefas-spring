package dev.ruancmm.gerenciador_tarefas.core.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
        .title("Task Manager API")
        .version("1.0.0")
        .description(
            """
            REST API for task management with JWT authentication, 
            refresh token rotation, soft delete and trash
            """
        )
        .license(new License()
            .name("MIT")
            .url("https://opensource.org/licenses/MIT")));
    }

    @Bean
    public OpenApiCustomizer unauthorizedResponseCustomizer() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
            pathItem.readOperations().forEach(operation -> {
                boolean isProtected = operation.getSecurity() != null
                        && !operation.getSecurity().isEmpty();
                if (isProtected) {
                    operation.getResponses().addApiResponse("401",
                        new io.swagger.v3.oas.models.responses.ApiResponse()
                            .description("Unauthorized: missing, invalid or expired token")
                            .content(new io.swagger.v3.oas.models.media.Content()
                                .addMediaType("application/json",
                                    new io.swagger.v3.oas.models.media.MediaType()
                                        .schema(new io.swagger.v3.oas.models.media.Schema<>()
                                            .$ref("#/components/schemas/ErrorResponse")))));
                }
            }));
    }
}
