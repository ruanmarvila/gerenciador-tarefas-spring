package dev.ruancmm.gerenciador_tarefas.tasks.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import dev.ruancmm.gerenciador_tarefas.tasks.Task;
import dev.ruancmm.gerenciador_tarefas.tasks.TaskStatus;

public record TaskResponse(
    @Schema(description = "Task ID", example = "1")
    Long id,

    @Schema(description = "Task title", example = "Study Spring Security")
    String title,

    @Schema(description = "Task description", example = "Review the refresh token flow")
    String description,

    @Schema(description = "Current status of the task", example = "TODO")
    TaskStatus status
) {

    public static TaskResponse fromEntity(Task task) {
        return new TaskResponse(
            task.getId(), task.getTitle(), task.getDescription(), task.getStatus()
        );
    }
}
