package dev.ruancmm.gerenciador_tarefas.users.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
    @NotBlank(message = "Name must not be blank")
    @Size(max = 100, message = "Name must be at most 100 characters")
    String name,

    @NotBlank(message = "E-mail must not be blank")
    @Email(message = "Invalid e-mail")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Password must not be blank")
    @Size(min = 5, max = 255, message = "Password must contain at least 5 characters")
    String password
) {
}
