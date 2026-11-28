package dev.ruancmm.gerenciador_tarefas.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
    @Schema(description = "Email address, used to log in", example = "ana@gmail.com")
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Invalid email")
    @Size(max = 255)
    String email,

    @Schema(description = "Password (min 5 characters)", example = "my-secret-password")
    @NotBlank(message = "Password must not be blank")
    @Size(min = 5, max = 255, message = "Password must contain at least 5 characters")
    String password
) {
}
