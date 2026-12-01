package dev.ruancmm.gerenciador_tarefas.tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.mockito.ArgumentMatchers;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskCreateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskFilterRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.response.TaskResponse;
import dev.ruancmm.gerenciador_tarefas.tasks.exception.TaskNotFoundException;
import dev.ruancmm.gerenciador_tarefas.users.User;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    Clock clock = Clock.fixed(Instant.parse("2026-11-04T12:00:00Z"), ZoneOffset.UTC);

    private TaskService service;

    private User currentUser;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository, clock);
        currentUser = new User("Test", "test@test.com", "testtest");
        currentUser.setId(1L);
    }

    @Test
    void shouldCreateTask() {
        TaskCreateRequest request = new TaskCreateRequest("Test", "Testing");
        TaskResponse response = new TaskResponse(1L, "Test", "Testing", TaskStatus.TODO);

        Task task = new Task(currentUser, "Test", "Testing");
        task.setId(1L);

        when(repository.save(any(Task.class)))
            .thenReturn(task);

        TaskResponse result = service.create(request, currentUser);

        assertEquals(response, result);

        verify(repository).save(any(Task.class));
    }

    @Test
    void shouldListTasksWithFilterAndMapToResponse() {
        TaskFilterRequest filter = new TaskFilterRequest("Spring", null, null);
        Pageable pageable = PageRequest.of(0, 10);

        Task task = new Task(currentUser, "Study Spring", "Finish tests");
        Page<Task> taskPage = new PageImpl<>(List.of(task));

        when(repository.findAll(ArgumentMatchers.<Specification<Task>>any(), eq(pageable)))
            .thenReturn(taskPage);

        Page<TaskResponse> result = service.list(filter, pageable, currentUser.getId());

        assertEquals(1, result.getTotalElements());
        assertEquals("Study Spring", result.getContent().get(0).title());

        verify(repository).findAll(ArgumentMatchers.<Specification<Task>>any(), eq(pageable));
    }

    @Test
    void shouldListDeletedTasks() {
        Pageable pageable = PageRequest.of(0, 10);

        Task task = new Task(currentUser, "Deleted Task", null);
        task.setDeletedAt(LocalDateTime.now());

        Page<Task> taskPage = new PageImpl<>(List.of(task));

        when(repository.findAllDeletedByUserId(any(), eq(pageable)))
            .thenReturn(taskPage);

        Page<TaskResponse> result = service.listDeleted(pageable, currentUser.getId());

        assertEquals(1, result.getTotalElements());
        assertEquals("Deleted Task", result.getContent().get(0).title());

        verify(repository).findAllDeletedByUserId(any(), eq(pageable));
    }

    @Test
    void shouldGetTask() {
        Task task = new Task(currentUser, "Test Task", "...");
        task.setId(1L);
        TaskResponse response = new TaskResponse(1L, "Test Task", "...", TaskStatus.TODO);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));
        
        TaskResponse result = service.getById(1L, currentUser);

        assertEquals(response, result);

        verify(repository).findByIdAndUserId(any(), any());
    }

    @Test
    void shouldRejectWhenTaskNotFound() {
        when(repository.findByIdAndUserId(any(), any()))
            .thenThrow(new TaskNotFoundException());
        
        assertThrows(
            TaskNotFoundException.class,
            () -> service.getById(1L, currentUser)
        );
    }

    @Test
    void shouldUpdateTask() {
        TaskUpdateRequest request = new TaskUpdateRequest(
            "New title", "New description", TaskStatus.DONE
        );
        TaskResponse response = new TaskResponse(1L, "New title", "New description", TaskStatus.DONE);

        Task task = new Task(currentUser, "Old title", "Old description");
        task.setId(1L);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
            .thenReturn(task);
        
        TaskResponse result = service.update(request, 1L, currentUser);

        assertEquals(response, result);

        verify(repository).save(argThat(savedTask -> 
            savedTask.getTitle().equals(request.title()) &&
            savedTask.getDescription().equals(request.description()) &&
            savedTask.getStatus() == request.status()
        ));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldKeepTitleWhenTitleIsNull(String title) {
        TaskUpdateRequest request = new TaskUpdateRequest(title, "New description", TaskStatus.DONE);
        TaskResponse response = new TaskResponse(1L, "Old title", "New description", TaskStatus.DONE);

        Task task = new Task(currentUser, "Old title", "Old description");
        task.setId(1L);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
            .thenReturn(task);
        
        TaskResponse result = service.update(request, 1L, currentUser);

        assertEquals(response, result);
        assertEquals("Old title", task.getTitle());
        assertEquals("New description", task.getDescription());
        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldKeepDescriptionWhenDescriptionIsNull(String description) {
        TaskUpdateRequest request = new TaskUpdateRequest("New title", description, TaskStatus.DONE);
        TaskResponse response = new TaskResponse(1L, "New title", "Old description", TaskStatus.DONE);

        Task task = new Task(currentUser, "Old title", "Old description");
        task.setId(1L);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
            .thenReturn(task);
        
        TaskResponse result = service.update(request, 1L, currentUser);

        assertEquals(response, result);
        assertEquals("New title", task.getTitle());
        assertEquals("Old description", task.getDescription());
        assertEquals(TaskStatus.DONE, task.getStatus());
    }

    @Test
    void shouldKeepStatusWhenStatusIsNull() {
        TaskUpdateRequest request = new TaskUpdateRequest("New title", "New description", null);
        TaskResponse response = new TaskResponse(1L, "New title", "New description", TaskStatus.TODO);

        Task task = new Task(currentUser, "Old title", "Old description");
        task.setId(1L);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));

        when(repository.save(any(Task.class)))
            .thenReturn(task);
        
        TaskResponse result = service.update(request, 1L, currentUser);

        assertEquals(response, result);
        assertEquals("New title", task.getTitle());
        assertEquals("New description", task.getDescription());
        assertEquals(TaskStatus.TODO, task.getStatus());
    }

    @Test
    void shouldRejectUpdateWhenTaskNotFound() {
        TaskUpdateRequest request = new TaskUpdateRequest("Title", "Description", TaskStatus.DONE);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.empty());
        
        assertThrows(
            TaskNotFoundException.class,
            () -> service.update(request, 1L, currentUser)
        );
    }

    @Test
    void shouldRestoreTask() {
        Task task = new Task(currentUser, "Restored", null);
        task.setId(1L);
        task.setDeletedAt(LocalDateTime.now());
        TaskResponse response = new TaskResponse(1L, "Restored", "description", TaskStatus.TODO);

        when(repository.findDeletedByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));

        TaskResponse result = service.restore(1L, currentUser);

        assertNull(task.getDeletedAt());
        assertEquals(response, result);
    }

    @Test
    void shouldRejectRestoreWhenTaskNotFound() {

        when(repository.findDeletedByIdAndUserId(any(), any()))
            .thenReturn(Optional.empty());
        
        assertThrows(
            TaskNotFoundException.class,
            () -> service.restore(1L, currentUser)
        );
    }

    @Test 
    void shouldDeleteTask() {
        Task task = new Task(currentUser, null, null);

        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.of(task));
        
        service.delete(1L, currentUser);

        verify(repository).delete(task);
    }

    @Test
    void shouldRejectDeleteWhenTaskNotFound() {
        when(repository.findByIdAndUserId(any(), any()))
            .thenReturn(Optional.empty());
        
        assertThrows(
            TaskNotFoundException.class,
            () -> service.delete(1L, currentUser)
        );
    }

    @Test
    void shouldDeleteAllDeletedTasks() {
        service.emptyTrash(currentUser.getId());

        verify(repository).deleteAllDeletedByUserId(currentUser.getId());
    }
}
