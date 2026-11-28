package dev.ruancmm.gerenciador_tarefas.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

public record RefreshTokenRequest(
    @Schema(description = "Refresh token issued at login or on the last refresh")
    @NotBlank(message = "Refresh token must not be blank")
    String refreshToken
) {
}
