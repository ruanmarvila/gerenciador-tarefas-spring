package dev.ruancmm.gerenciador_tarefas.users.dto.request;

import dev.ruancmm.gerenciador_tarefas.core.validation.AtLeastOneField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

@AtLeastOneField(fields = {"name", "email"})
public record UserUpdateRequest(
    @Size(max = 100)
    String name,

    @Email(message = "Invalid e-mail")
    @Size(max = 255)
    String email
) {
}
