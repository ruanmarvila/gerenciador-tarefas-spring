package dev.ruancmm.gerenciador_tarefas.users;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.gerenciador_tarefas.auth.RefreshTokenService;
import dev.ruancmm.gerenciador_tarefas.core.audit.Audited;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserCreateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.request.UserUpdatePasswordRequest;
import dev.ruancmm.gerenciador_tarefas.users.dto.response.UserResponse;
import dev.ruancmm.gerenciador_tarefas.users.exception.EmailAlreadyExistsException;
import dev.ruancmm.gerenciador_tarefas.users.exception.IncorrectPasswordException;
import dev.ruancmm.gerenciador_tarefas.users.exception.PasswordReuseException;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshService;
    private final Clock clock;

    public UserService(
        UserRepository repository, 
        PasswordEncoder passwordEncoder, 
        RefreshTokenService refreshService,
        Clock clock
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.refreshService = refreshService;
        this.clock = clock;
    }

    public UserResponse create(UserCreateRequest request) {
        if (repository.existsByEmailIncludingDeleted(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        User user = new User(request.name(), request.email(), hashedPassword);
        return UserResponse.fromEntity(repository.save(user));
    }

    public UserResponse update(UserUpdateRequest request, User currentUser) {
        if (request.name() != null && !request.name().isBlank()) {
            currentUser.setName(request.name());
        }

        if (request.email() != null && !repository.existsByEmailIncludingDeleted(request.email())) {
            currentUser.setEmail(request.email());
        }

        return UserResponse.fromEntity(repository.save(currentUser));
    }

    @Audited(action = "PASSWORD_CHANGE")
    @Transactional
    public void updatePassword(UserUpdatePasswordRequest request, User currentUser) {
        if (request.password().equals(request.newPassword())) {
            throw new PasswordReuseException();
        }

        if (!passwordEncoder.matches(request.password(), currentUser.getPassword())) {
            throw new IncorrectPasswordException();
        }

        String newHashedPassword = passwordEncoder.encode(request.newPassword());
        currentUser.setPassword(newHashedPassword);
        repository.save(currentUser);

        refreshService.revokeAllForUser(currentUser.getId());
    }

    @Audited(action = "ACCOUNT_DELETE")
    @Transactional
    public void delete(User currentUser) {
        repository.delete(currentUser);
        refreshService.revokeAllForUser(currentUser.getId());
    }

    @Transactional
    int purgeExpiredAccounts() {
        LocalDateTime limit = LocalDateTime.now(clock).minusDays(30);
        return repository.deleteExpired(limit);
    }
}
