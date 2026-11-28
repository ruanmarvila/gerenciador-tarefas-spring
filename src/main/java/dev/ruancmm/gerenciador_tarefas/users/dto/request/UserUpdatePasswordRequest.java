package dev.ruancmm.gerenciador_tarefas.users.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserUpdatePasswordRequest(
    @Schema(description = "Current password")
    @NotBlank(message = "Password must not be blank")
    @Size(min = 5, max = 255, message = "Password must contain at least 5 characters")
    String password,

    @Schema(description = "New password (min 5 characters)")
    @NotBlank(message = "New password must not be blank")
    @Size(min = 5, max = 255, message = "New password must contain at least 5 characters")
    String newPassword
) {
}
