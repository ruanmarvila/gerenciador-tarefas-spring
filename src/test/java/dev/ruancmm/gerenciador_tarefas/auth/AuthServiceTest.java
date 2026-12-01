package dev.ruancmm.gerenciador_tarefas.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import dev.ruancmm.gerenciador_tarefas.auth.RotationResult.Rejected.Reason;
import dev.ruancmm.gerenciador_tarefas.auth.dto.request.RefreshTokenRequest;
import dev.ruancmm.gerenciador_tarefas.auth.dto.response.TokenResponse;
import dev.ruancmm.gerenciador_tarefas.auth.exception.AccountAlreadyActivateException;
import dev.ruancmm.gerenciador_tarefas.auth.exception.AccountDisabledException;
import dev.ruancmm.gerenciador_tarefas.auth.exception.InvalidTokenException;
import dev.ruancmm.gerenciador_tarefas.core.exception.AuthenticationException;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserCreateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import dev.ruancmm.gerenciador_tarefas.users.User;
import dev.ruancmm.gerenciador_tarefas.users.UserRepository;
import dev.ruancmm.gerenciador_tarefas.users.UserService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private Authentication authentication;

    @Mock 
    private UserRepository userRepository;

    @Mock 
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RefreshTokenService refreshTokenService;

    Clock clock = Clock.fixed(Instant.parse("2026-11-04T12:00:00Z"), ZoneOffset.UTC);

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(
            authenticationManager, 
            userRepository, 
            userService, 
            passwordEncoder, 
            jwtUtil, 
            refreshTokenService, 
            clock
        );
    }

    @Test
    void shouldDelegateRegisterToUserService() {
        UserCreateRequest request = new UserCreateRequest("Bob", "bob@gmail.com", "44444");
        UserResponse response = new UserResponse(1L, "Bob", "bob@gmail.com");

        when(userService.create(request))
            .thenReturn(response);

        UserResponse result = service.register(request);

        assertEquals(response, result);
        verify(userService).create(request);
    }

    @Test
    void shouldLoginWithValidCredentials() {
        User user = new User("Ana", "ana@gmail.com", "12345");
        user.setId(1L);

        when(authenticationManager.authenticate(any()))
            .thenReturn(authentication);
        
        when(authentication.getPrincipal())
            .thenReturn(user);

        when(jwtUtil.generateAccessToken(user.getId()))
            .thenReturn("access");

        when(refreshTokenService.issueForNewSession(user.getId()))
            .thenReturn("refresh");

        TokenResponse result = service.login("ana@gmail.com", "12345");

        verify(authenticationManager).authenticate(any());
        assertEquals("access", result.accessToken());
        assertEquals("refresh", result.refreshToken());

        verify(jwtUtil).generateAccessToken(user.getId());
        verify(refreshTokenService).issueForNewSession(user.getId());
    }

    @Test
    void shouldRejectInvalidCredentials() {
        String email = "test@test.com";
        String password = "teste";

        when(authenticationManager.authenticate(any()))
            .thenThrow(new BadCredentialsException("Bad Credentials"));
        
        assertThrows(
            AuthenticationException.class,
            () -> service.login(email, password)
        );
    }

    @Test
    void shouldRejectWhenUserNotFound() {
        String email = "test@test.com";
        String password = "teste";

        when(authenticationManager.authenticate(any()))
            .thenThrow(new UsernameNotFoundException("user not found"));
        
        assertThrows(
            AuthenticationException.class,
            () -> service.login(email, password)
        );
    }

    @Test
    void shouldRejectWhenAccountIsPendingRestore() {
        String email = "julia@gmail.com";
        String password = "99999";
        User user = new User("Julia", email, password);

        when(authenticationManager.authenticate(any()))
            .thenThrow(new UsernameNotFoundException("user not found"));
        
        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));
        
        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(true);

        user.setDeletedAt(LocalDateTime.now(clock).minusDays(10));

        assertThrows(
            AccountDisabledException.class,
            () -> service.login(email, password)
        );
    }

    @Test
    void shouldRejectWhenAccountRestoreWindowHasExpired() {
        String email = "joao@gmail.com";
        String password = "99999";
        User user = new User("João", email, password);

        when(authenticationManager.authenticate(any()))
            .thenThrow(new UsernameNotFoundException("user not found"));
        
        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));
        
        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(true);

        user.setDeletedAt(LocalDateTime.now(clock).minusDays(31));

        assertThrows(
            AuthenticationException.class,
            () -> service.login(email, password)
        );
    }

    @Test
    void shouldRefreshTokens() {
        Long userId = 1L;
        RefreshTokenRequest request = new RefreshTokenRequest("refreshToken");

        when(refreshTokenService.rotate(any(String.class)))
            .thenReturn(new RotationResult.Rotated(userId, "refresh"));

        when(jwtUtil.generateAccessToken(userId))
            .thenReturn("access");

        TokenResponse result = service.refresh(request);

        assertEquals("access", result.accessToken());
        assertEquals("refresh", result.refreshToken());
    }

    @Test
    void shouldRejectRefreshWhenReusedToken() {
        RefreshTokenRequest request = new RefreshTokenRequest("refreshToken");

        when(refreshTokenService.rotate(any(String.class)))
            .thenReturn(new RotationResult.Rejected(Reason.REUSE_DETECTED));

        assertThrows(
            InvalidTokenException.class,
            () -> service.refresh(request)
        );
    }

    @Test
    void shouldRestoreAccountAndLogin() {
        String email = "helena@hotmail.com";
        String password = "12345678";
        User user = new User("Helena", email, password);

        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));
        
        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(true);
        
        user.setDeletedAt(LocalDateTime.now(clock).minusDays(21));
        user.setId(1L);

        when(jwtUtil.generateAccessToken(user.getId()))
            .thenReturn("access");

        when(refreshTokenService.issueForNewSession(user.getId()))
            .thenReturn("refresh");
        
        TokenResponse result = service.restoreAndLogin(email, password);

        assertNull(user.getDeletedAt());
        assertEquals("access", result.accessToken());
        assertEquals("refresh", result.refreshToken());
    }

    @Test
    void shouldRejectRestoreWhenUserNotFound() {
        String email = "test@test.com";
        String password = "testtest";

        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.empty());
        
        assertThrows(
            AuthenticationException.class,
            () -> service.restoreAndLogin(email, password)
        );
    }

    @Test
    void shouldRejectRestoreWhenPasswordIsInvalid() {
        String email = "test@test.com";
        String password = "testtest";
        User user = new User("Test", email, "password");

        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(false);
        
        assertThrows(
            AuthenticationException.class,
            () -> service.restoreAndLogin(email, password)
        );
    }

    @Test
    void shouldRejectRestoreWhenAccountAlreadyActivated() {
        String email = "test@test.com";
        String password = "testtest";
        User user = new User("Test", email, password);

        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));
        
        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(true);
        
        assertThrows(
            AccountAlreadyActivateException.class,
            () -> service.restoreAndLogin(email, password)
        );
    }

    @Test
    void shouldRejectRestoreWhenWindowRestoreHasExpired() {
        String email = "test@test.com";
        String password = "testtest";
        User user = new User("Test", email, password);

        when(userRepository.findByEmailIncludingDeleted(email))
            .thenReturn(Optional.of(user));
        
        when(passwordEncoder.matches(password, user.getPassword()))
            .thenReturn(true);
        
        user.setDeletedAt(LocalDateTime.now(clock).minusDays(31));
        user.setId(1L);

        assertThrows(
            AuthenticationException.class,
            () -> service.restoreAndLogin(email, password)
        );
    }

    @Test
    void shouldDelegateLogoutToRefreshTokenService() {
        RefreshTokenRequest request = new RefreshTokenRequest("refreshToken");

        service.logout(request);

        verify(refreshTokenService).revoke(request.refreshToken());
    }
 }
