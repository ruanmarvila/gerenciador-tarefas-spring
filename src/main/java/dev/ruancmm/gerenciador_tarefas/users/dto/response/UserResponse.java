package dev.ruancmm.gerenciador_tarefas.users.dto.response;

import dev.ruancmm.gerenciador_tarefas.users.User;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponse(
    @Schema(description = "User ID", example = "1")
    Long id,

    @Schema(description = "User name", example = "Ana")
    String name,
    
    @Schema(description = "User email", example = "ana@gmail.com")
    String email
) {

    public static UserResponse fromEntity(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
