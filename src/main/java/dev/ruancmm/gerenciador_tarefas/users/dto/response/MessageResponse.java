package dev.ruancmm.gerenciador_tarefas.users.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record MessageResponse(
    @Schema(description = "Confirmation message", example = "Password updated")
    String message
) {
}
