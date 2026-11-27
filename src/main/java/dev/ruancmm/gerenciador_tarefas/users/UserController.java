package dev.ruancmm.gerenciador_tarefas.users;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdatePasswordRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.MessageResponse;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController implements UserControllerDoc {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(UserResponse.fromEntity(currentUser));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> update(
        @RequestBody @Valid UserUpdateRequest request, 
        @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(service.update(request, currentUser));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<MessageResponse> updatePassword(
        @RequestBody @Valid UserUpdatePasswordRequest request, 
        @AuthenticationPrincipal User currentUser
    ) {
        service.updatePassword(request, currentUser);
        return ResponseEntity.ok(new MessageResponse("password successfully updated"));
    }

    @DeleteMapping("/me")
    public ResponseEntity<MessageResponse> delete(@AuthenticationPrincipal User currentUser) {
        service.delete(currentUser);
        return ResponseEntity.ok(new MessageResponse(
            "Account deletion started. You have 30 days to cancel the deletion"
        ));
    } 
}
