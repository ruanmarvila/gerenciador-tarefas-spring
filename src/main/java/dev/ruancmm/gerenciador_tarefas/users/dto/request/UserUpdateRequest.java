package dev.ruancmm.gerenciador_tarefas.users.dto.request;

import dev.ruancmm.gerenciador_tarefas.core.validation.AtLeastOneField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@AtLeastOneField(fields = {"name", "email"})
@Schema(description = "Fields to update. At least one of name or email must be provided")
public record UserUpdateRequest(
    @Schema(description = "New display name", example = "Bob")
    @Size(max = 100)
    String name,

    @Schema(description = "New email address", example = "bob@gmail.com")
    @Email(message = "Invalid e-mail")
    @Size(max = 255)
    String email
) {
}
