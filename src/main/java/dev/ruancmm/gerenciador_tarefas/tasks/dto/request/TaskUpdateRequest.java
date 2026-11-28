package dev.ruancmm.gerenciador_tarefas.tasks.dto.request;

import dev.ruancmm.gerenciador_tarefas.core.validation.AtLeastOneField;
import dev.ruancmm.gerenciador_tarefas.tasks.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@AtLeastOneField(fields = {"title", "description", "status"})
@Schema(description = "Fields to update. At least one of title, description or status must be provided")
public record TaskUpdateRequest(
    @Schema(description = "New title",example = "Study Docker")
    @Size(max = 255)
    String title,

    @Schema(description = "New description", example = "Review the basic commands")
    String description,

    @Schema(description = "New status", example = "IN_PROGRESS")
    TaskStatus status
) {
}
