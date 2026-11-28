package dev.ruancmm.gerenciador_tarefas.core.exception;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error body returned for every failed request")
public record ErrorResponse(
    @Schema(description = "When the error occurred")
    LocalDateTime timestamp,

    @Schema(description = "HTTP status code", example = "404")
    Integer status,

    @Schema(description = "Human-readable explanation", example = "Task not found")
    String message
) {
}
