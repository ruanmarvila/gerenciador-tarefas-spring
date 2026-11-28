package dev.ruancmm.gerenciador_tarefas.tasks.dto.request;

import dev.ruancmm.gerenciador_tarefas.tasks.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;

public record TaskFilterRequest(
    @Schema(description = "Filter by title (partial, case-insensitive match)", example = "spring")
    String title,

    @Schema(description = "Filter by description (partial, case-insensitive match)")
    String description,

    @Schema(description = "Filter by status")
    TaskStatus status
) {
}
