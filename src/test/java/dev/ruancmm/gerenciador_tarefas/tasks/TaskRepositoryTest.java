package dev.ruancmm.gerenciador_tarefas.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import dev.ruancmm.gerenciador_tarefas.config.FixedTimeConfig;
import dev.ruancmm.gerenciador_tarefas.config.PostgresContainerConfig;
import dev.ruancmm.gerenciador_tarefas.core.config.JpaAuditingConfig;
import dev.ruancmm.gerenciador_tarefas.support.MutableClock;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskFilterRequest;
import dev.ruancmm.gerenciador_tarefas.users.User;
import dev.ruancmm.gerenciador_tarefas.users.UserRepository;
import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresContainerConfig.class, JpaAuditingConfig.class, FixedTimeConfig.class})
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MutableClock clock;

    private User user;
    private User anotherUser;

    @BeforeEach
    void setUp() {
        user = userRepository.save(
            new User("Test", "test@test.com", "testtest")
        );

        anotherUser = userRepository.save(
            new User("Another", "another@gmail", "anotherPassword")
        );
    }

    @Test
    void shouldFindDeletedTaskById() {
        Task task = new Task(user, "Study", "Spring Data");
        task.setDeletedAt(LocalDateTime.now(clock));
        repository.save(task);
        em.flush();
        em.clear();

        Optional<Task> result = repository.findDeletedByIdAndUserId(task.getId(), user.getId());

        assertTrue(result.isPresent());
        assertEquals("Study", result.get().getTitle());
        assertEquals("Spring Data", result.get().getDescription());
        assertNotNull(result.get().getDeletedAt());
    }

    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {
        Optional<Task> result = repository.findDeletedByIdAndUserId(123L, 1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenTaskBelongsToAnotherUser() {
        Task task = new Task(user, null, null);
        task.setDeletedAt(LocalDateTime.now(clock));

        repository.save(task);

        Optional<Task> result = repository.findDeletedByIdAndUserId(
            task.getId(), anotherUser.getId()
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteAllDeletedTasksByUserId() {
        Task task = new Task(user, null, null);
        task.setDeletedAt(LocalDateTime.now(clock));

        repository.save(task);

        repository.deleteAllDeletedByUserId(user.getId());

        Optional<Task> result = repository.findDeletedByIdAndUserId(task.getId(), user.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotDeleteDeletedTasksFromAnotherUser() {
        Task task = new Task(anotherUser, null, null);
        task.setDeletedAt(LocalDateTime.now(clock));

        repository.save(task);

        repository.deleteAllDeletedByUserId(user.getId());

        Optional<Task> result = repository.findDeletedByIdAndUserId(
            task.getId(), anotherUser.getId()
        );

        assertTrue(result.isPresent());
    }

    @Test
    void shouldNotDeleteActiveTasks() {
        Task task = repository.save(new Task(user, "Active", null));
        em.flush();

        repository.deleteAllDeletedByUserId(user.getId());
        em.clear();

        assertTrue(repository.findById(task.getId()).isPresent());
    }

    @Test
    void shouldSoftDeleteInsteadOfRemovingTheRow() {
        Task task = repository.save(new Task(user, "To delete", null));
        em.flush();

        repository.delete(task);
        em.flush();
        em.clear();

        assertTrue(repository.findById(task.getId()).isEmpty());
        assertTrue(repository.findDeletedByIdAndUserId(task.getId(), user.getId()).isPresent());
    }

    @Test
    void shouldFindOnlyCurrentUserTasksWhenFilterIsEmpty() {
        Task userTask = new Task(user, "User task", null);
        Task anotherUserTask = new Task(anotherUser, "Another task", null);

        repository.saveAll(List.of(userTask, anotherUserTask));

        TaskFilterRequest filter = new TaskFilterRequest(null, null, null);

        List<Task> result = repository.findAll(TaskSpecification.withFilter(filter, user.getId()));

        assertEquals(1, result.size());
        assertEquals(user.getId(), result.get(0).getUser().getId());
    }

    @Test
    void shouldFilterTasksByTitle() {
        Task task1 = new Task(user, "Study Java", null);
        Task task2 = new Task(user, "Watch Anime", null);

        repository.saveAll(List.of(task1, task2));

        TaskFilterRequest filter = new TaskFilterRequest("Jav", null, null);

        List<Task> result = repository.findAll(TaskSpecification.withFilter(filter, user.getId()));

        assertEquals(1, result.size());
        assertEquals(task1.getTitle(), result.get(0).getTitle());
    }

    @Test
    void shouldFilterTasksByDescription() {
        Task task1 = new Task(user, null, "watch a video about the Korean war");
        Task task2 = new Task(user, null, "to go vote in the election");

        repository.saveAll(List.of(task1, task2));

        TaskFilterRequest filter = new TaskFilterRequest(null, "Korea", null);

        List<Task> result = repository.findAll(TaskSpecification.withFilter(filter, user.getId()));

        assertEquals(1, result.size());
        assertEquals(task1.getDescription(), result.get(0).getDescription());
    }

    @Test
    void shouldFilterTasksByStatus() {
        Task task1 = new Task(user, null, null);
        Task task2 = new Task(user, null, null);

        task2.setStatus(TaskStatus.DONE);

        repository.saveAll(List.of(task1, task2));

        TaskFilterRequest filter = new TaskFilterRequest(null, null, TaskStatus.DONE);

        List<Task> result = repository.findAll(TaskSpecification.withFilter(filter, user.getId()));

        assertEquals(1, result.size());
        assertEquals(task2.getStatus(), result.get(0).getStatus());
    }

    @Test
    void shouldNotReturnDeletedTasksInFilteredSearch() {
        Task active = new Task(user, "Active", null);
        Task deleted = new Task(user, "Deleted", null);
        deleted.setDeletedAt(LocalDateTime.now(clock));
        repository.saveAll(List.of(active, deleted));
        em.flush();
        em.clear();

        List<Task> result = repository.findAll(
            TaskSpecification.withFilter(new TaskFilterRequest(null, null, null), user.getId()));

        assertEquals(1, result.size());
        assertEquals("Active", result.get(0).getTitle());
    }

    @Test 
    void shouldReturnOnlyDeletedTasks() {
        Task task1 = new Task(user, "Domestic task", "clean the house");
        Task task2 = new Task(user, "Book", "read Romeo and Juliet");

        task2.setDeletedAt(LocalDateTime.now(clock));

        repository.saveAll(List.of(task1, task2));

        Pageable pageable = PageRequest.of(0, 10);

        Page<Task> result = repository.findAllDeletedByUserId(user.getId(), pageable);

        assertEquals(1, result.getNumberOfElements());

        Task found = result.getContent().get(0);

        assertEquals(task2.getId(), found.getId());
        assertEquals(task2.getDeletedAt(), found.getDeletedAt());
    }

    @Test
    void shouldPurgeOnlyTasksTrashedBeforeLimit() {
        Task task1 = new Task(user, "Test", null);
        Task task2 = new Task(user, "5 days", null);
        Task task3 = new Task(user, "40 days", null);

        task2.setDeletedAt(LocalDateTime.now(clock).minusDays(5));
        task3.setDeletedAt(LocalDateTime.now(clock).minusDays(40));

        repository.saveAll(List.of(task1, task2, task3));

        int removed = repository.purgeTrash(LocalDateTime.now(clock).minusDays(30));
        em.flush();
        em.clear();

        assertEquals(1, removed);
        assertEquals(1, repository.findAll().size());
        assertEquals(1, count());
    }

    private long count() {
        return ((Number) em.createNativeQuery(
            "SELECT COUNT(*) FROM tasks WHERE deleted_at IS NOT NULL")
                .getSingleResult()).longValue(); 
    }
}
