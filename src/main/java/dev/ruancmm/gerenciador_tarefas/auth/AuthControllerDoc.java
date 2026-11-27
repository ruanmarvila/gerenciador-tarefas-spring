package dev.ruancmm.gerenciador_tarefas.auth;

import org.springframework.http.ResponseEntity;

import dev.ruancmm.gerenciador_tarefas.auth.dto.request.LoginRequest;
import dev.ruancmm.gerenciador_tarefas.auth.dto.request.RefreshTokenRequest;
import dev.ruancmm.gerenciador_tarefas.auth.dto.response.TokenResponse;
import dev.ruancmm.gerenciador_tarefas.core.exception.ErrorResponse;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserCreateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Authentication", 
    description = "Endpoints for user registration, login, token refresh, account restoration, and logout"
)
public interface AuthControllerDoc {

    @Operation(summary = "Register a new user")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User created"),
        @ApiResponse(
            responseCode = "409", 
            description = "Email already in use",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "Invalid data",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<UserResponse> register(
        UserCreateRequest request
    );

    @Operation(summary = "Authenticate user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authenticated, tokens issued"),
        @ApiResponse(
            responseCode = "401", 
            description = "Invalid email or password",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Account disabled",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "Invalid data",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<TokenResponse> login(
        LoginRequest request
    );

    @Operation(summary = "Refresh tokens")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Tokens refreshed. The previous refresh token is revoked"
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Invalid, expired or already used (all tokens from that login are revoked)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "Refresh token must not be blank",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ) 
    })
    ResponseEntity<TokenResponse> refresh(
        RefreshTokenRequest request
    );

    @Operation(summary = "Restore account and authenticate user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Account restored, tokens issued"),
        @ApiResponse(
            responseCode = "401", 
            description = "Invalid email or password",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Account is already active",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "Invalid data",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<TokenResponse> restore(
        LoginRequest request
    );

    @Operation(summary = "Revoke refresh token")
    @ApiResponses({
        @ApiResponse(
            responseCode = "204", 
            description = "Refresh token revoked (also returned if the token does not exist)"
        ),
        @ApiResponse(
            responseCode = "422", 
            description = "Refresh token must not be blank",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<Void> logout(
        RefreshTokenRequest request
    );
}
