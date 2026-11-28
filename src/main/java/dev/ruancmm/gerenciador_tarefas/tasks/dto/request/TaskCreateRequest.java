package dev.ruancmm.gerenciador_tarefas.tasks.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record TaskCreateRequest(
    @Schema(description = "Task title", defaultValue = "title" ,example = "Study Spring Security")
    @Size(max = 255)
    String title,

    @Schema(description = "Task description", defaultValue = "description", example = "Review the refresh token flow")
    String description
) {
}
