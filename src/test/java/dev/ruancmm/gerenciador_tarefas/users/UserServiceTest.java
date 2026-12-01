package dev.ruancmm.gerenciador_tarefas.users;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import dev.ruancmm.gerenciador_tarefas.auth.RefreshTokenService;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserCreateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdatePasswordRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import dev.ruancmm.gerenciador_tarefas.users.exception.EmailAlreadyExistsException;
import dev.ruancmm.gerenciador_tarefas.users.exception.IncorrectPasswordException;
import dev.ruancmm.gerenciador_tarefas.users.exception.PasswordReuseException;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshService;

    Clock clock = Clock.fixed(Instant.parse("2026-11-04T12:00:00Z"), ZoneOffset.UTC);

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(repository, passwordEncoder, refreshService, clock);
    }

    @Test
    void shouldCreateUser() {
        UserCreateRequest request = new UserCreateRequest("Test", "test@test.com", "password");
        UserResponse response = new UserResponse(1l, "Test", "test@test.com");

        User user = new User(request.name(), request.email(), "hashedPassword");
        user.setId(1l);

        when(repository.existsByEmailIncludingDeleted(request.email()))
            .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
            .thenReturn("hashedPassword");
        
        when(repository.save(any(User.class)))
            .thenReturn(user);
        
        UserResponse result = service.create(request);

        assertEquals(response, result);
        
        verify(passwordEncoder).encode(request.password());

        verify(repository).save(argThat(savedUser ->
            savedUser.getName().equals(request.name()) &&
            savedUser.getEmail().equals(request.email()) &&
            savedUser.getPassword().equals("hashedPassword")
        ));
    }

    @Test
    void shouldRejectCreateWhenEmailAlreadyExists() {
        UserCreateRequest request = new UserCreateRequest("Test", "test@test.com", "password");

        when(repository.existsByEmailIncludingDeleted(request.email()))
            .thenReturn(true);

        assertThrows(
            EmailAlreadyExistsException.class,
            () -> service.create(request)
        );
    }

    @Test
    void shouldUpdateUser() {
        UserUpdateRequest request = new UserUpdateRequest("newName", "new@gmail.com");
        User currentUser = new User("Test", "test@test.com", "password");
        currentUser.setId(1L);

        UserResponse response = new UserResponse(1L, "newName", "new@gmail.com");

        when(repository.existsByEmailIncludingDeleted(request.email()))
            .thenReturn(false);
        
        when(repository.save(any(User.class)))
            .thenReturn(currentUser);

        UserResponse result = service.update(request, currentUser);

        assertEquals(response, result);

        verify(repository).save(argThat(savedUser -> 
            savedUser.getName().equals(request.name()) &&
            savedUser.getEmail().equals(request.email())
        ));
    }

    @Test 
    void shouldUpdateOnlyEmailWhenNameIsNull() {
        UserUpdateRequest request = new UserUpdateRequest(null, "new@gmail.com");
        User currentUser = new User("Test", "test@test.com", "password");
        currentUser.setId(1L);

        UserResponse response = new UserResponse(1L, "Test", "new@gmail.com");

        when(repository.existsByEmailIncludingDeleted(request.email()))
            .thenReturn(false);
        
        when(repository.save(any(User.class)))
            .thenReturn(currentUser);

        UserResponse result = service.update(request, currentUser);

        assertEquals(response, result);

        verify(repository).save(argThat(savedUser -> 
            savedUser.getName().equals(response.name()) &&
            savedUser.getEmail().equals(request.email())
        ));
    }

    @Test
    void shouldUpdateOnlyNameWhenEmailIsNull() {
        UserUpdateRequest request = new UserUpdateRequest("newName", null);
        User currentUser = new User("Test", "test@test.com", "password");
        currentUser.setId(1L);

        UserResponse response = new UserResponse(1L, "newName", "test@test.com");
        
        when(repository.save(any(User.class)))
            .thenReturn(currentUser);

        UserResponse result = service.update(request, currentUser);

        assertEquals(response, result);

        verify(repository).save(argThat(savedUser -> 
            savedUser.getName().equals(request.name()) &&
            savedUser.getEmail().equals(response.email())
        ));
    }

    @Test 
    void shouldUpdateOnlyNameWhenEmailAlreadyExists() {
        UserUpdateRequest request = new UserUpdateRequest("newName", "exists@email.com");
        User currentUser = new User("Test", "test@test.com", "password");
        currentUser.setId(1L);

        UserResponse response = new UserResponse(1L, "newName", "test@test.com");

        when(repository.existsByEmailIncludingDeleted(request.email()))
            .thenReturn(true);
        
        when(repository.save(any(User.class)))
            .thenReturn(currentUser);

        UserResponse result = service.update(request, currentUser);

        assertEquals(response, result);

        verify(repository).save(argThat(savedUser -> 
            savedUser.getName().equals(request.name()) &&
            savedUser.getEmail().equals(response.email())
        ));
    }

    @Test
    void shouldUpdatePassword() {
        UserUpdatePasswordRequest request = new UserUpdatePasswordRequest("12345", "54321");
        User currentUser = new User("Test", "test@tess.com", "12345");

        when(passwordEncoder.matches(request.password(), currentUser.getPassword()))
            .thenReturn(true);
        
        when(passwordEncoder.encode(request.newPassword()))
            .thenReturn("hashed-54321");
        
        service.updatePassword(request, currentUser);
        
        assertEquals("hashed-54321", currentUser.getPassword());
        verify(repository).save(currentUser);
        verify(refreshService).revokeAllForUser(currentUser.getId());
    }

    @Test
    void shouldRejectWhenPasswordIsEqualsNewPassword() {
        UserUpdatePasswordRequest request = new UserUpdatePasswordRequest("12345", "12345");
        
        assertThrows(
            PasswordReuseException.class,
            () -> service.updatePassword(request, new User())
        );
    }

    @Test
    void shouldRejectWhenPasswordNotIsCurrentPassword() {
        UserUpdatePasswordRequest request = new UserUpdatePasswordRequest("12345", "54321");
        User currentUser = new User("Test", "test@tess.com", "testtest");

        when(passwordEncoder.matches(request.password(), currentUser.getPassword()))
            .thenReturn(false);
        
        assertThrows(
            IncorrectPasswordException.class,
            () -> service.updatePassword(request, currentUser)
        );
    }

    @Test
    void shouldSoftDeleteUser() {
        User currentUser = new User("Test", "test@tess.com", "testtest");

        service.delete(currentUser);

        verify(repository).delete(currentUser);
        verify(refreshService).revokeAllForUser(currentUser.getId());
    }

    @Test
    void shouldPurgeExpiredAccounts() {
        int response = 1;

        when(repository.deleteExpired(any(LocalDateTime.class)))
            .thenReturn(response);

        int result = service.purgeExpiredAccounts();

        assertEquals(response, result);

        verify(repository).deleteExpired(any(LocalDateTime.class));
    }
}
