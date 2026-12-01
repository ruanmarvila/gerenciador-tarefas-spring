package dev.ruancmm.gerenciador_tarefas.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import dev.ruancmm.gerenciador_tarefas.config.FixedTimeConfig;
import dev.ruancmm.gerenciador_tarefas.config.PostgresContainerConfig;
import dev.ruancmm.gerenciador_tarefas.core.config.JpaAuditingConfig;
import dev.ruancmm.gerenciador_tarefas.support.MutableClock;
import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresContainerConfig.class, JpaAuditingConfig.class, FixedTimeConfig.class})
public class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MutableClock clock;

    @Test
    void shouldReturnTrueWhenEmailExists() {
        saveUser("exist@test.com", null);
        saveUser("deleted@test.com", LocalDateTime.now(clock));
        em.flush();
        em.clear();

        boolean exist = repository.existsByEmailIncludingDeleted("exist@test.com");
        boolean deleted = repository.existsByEmailIncludingDeleted("deleted@test.com");

        assertTrue(exist == true);
        assertTrue(deleted == true);
    }

    @Test
    void shouldFindUserIncludingDeleted() {
        saveUser("test@test.com", LocalDateTime.now(clock));
        em.flush();
        em.clear();

        Optional<User> result = repository.findByEmailIncludingDeleted("test@test.com");

        assertTrue(result.isPresent());
        assertEquals("test@test.com", result.get().getEmail());
        assertNotNull(result.get().getDeletedAt());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        Optional<User> result = repository.findByEmailIncludingDeleted("not@exists.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteOnlyAccountsPastTheRecoveryWindow() {
        saveUser("expired@test.com", LocalDateTime.now(clock).minusDays(31));
        saveUser("recent@test.com", LocalDateTime.now(clock).minusDays(5));
        saveUser("active@test.com", null);
        em.flush();
        em.clear();

        int result = repository.deleteExpired(LocalDateTime.now(clock).minusDays(30));

        assertEquals(1, result);
        assertEquals(0, countByEmail("expired@test.com"));
        assertEquals(1, countByEmail("recent@test.com"));
        assertEquals(1, countByEmail("active@test.com"));
    }

    private void saveUser(String email, LocalDateTime deletedAt) {
        User user = new User("Test", email, "testtest");
        user.setDeletedAt(deletedAt);
        repository.save(user);
    }

    private long countByEmail(String email) {
        return ((Number) em.createNativeQuery("SELECT COUNT(*) FROM users WHERE email = :email")
                .setParameter("email", email)
                .getSingleResult()).longValue();
    }
}
