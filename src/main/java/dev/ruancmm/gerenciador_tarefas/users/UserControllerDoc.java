package dev.ruancmm.gerenciador_tarefas.users;

import org.springframework.http.ResponseEntity;

import dev.ruancmm.gerenciador_tarefas.core.exception.ErrorResponse;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdatePasswordRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.MessageResponse;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Users", description = "User account management")
@SecurityRequirement(name = "bearerAuth")
public interface UserControllerDoc {

    @Operation(summary = "Retrieve the user's information")
    @ApiResponse(responseCode = "200", description = "User data")
    ResponseEntity<UserResponse> me(@Parameter(hidden = true) User currentUser);

    @Operation(
        summary = "Update the user's name and/or email",
        description = "Partial update: send only the fields that change. At least one field is required."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User updated"),
        @ApiResponse(
            responseCode = "409", 
            description = "Email already in use",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "No field provided or invalid values",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<UserResponse> update(
        UserUpdateRequest request, 
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Update the user's password")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Password updated"),
        @ApiResponse(
            responseCode = "400", 
            description = "New password cannot be the same as the current password",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
    })
    ResponseEntity<MessageResponse> updatePassword(
        UserUpdatePasswordRequest request,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Soft delete the user account")
    @ApiResponse(responseCode = "200", description = "Account deactivated")
    ResponseEntity<MessageResponse> delete(@Parameter(hidden = true) User currentUser);
}
