package dev.ruancmm.gerenciador_tarefas.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponse(
    @Schema(description = "Short-lived JWT used in Authorization header", example = "eyJhbGciOi...")
    String accessToken,

    @Schema(description = "Single-use token to obtain a new pair of tokens", example = "k3Jd9...")
    String refreshToken
) {
}
