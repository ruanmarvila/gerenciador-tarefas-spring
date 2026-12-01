package dev.ruancmm.gerenciador_tarefas.tasks;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.gerenciador_tarefas.core.audit.Audited;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskCreateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskFilterRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.response.TaskResponse;
import dev.ruancmm.gerenciador_tarefas.tasks.exception.InvalidSortException;
import dev.ruancmm.gerenciador_tarefas.tasks.exception.TaskNotFoundException;
import dev.ruancmm.gerenciador_tarefas.users.User;

@Service
public class TaskService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("createdAt", "updatedAt", "title");
    private final TaskRepository repository;
    private final Clock clock;

    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public TaskResponse create(TaskCreateRequest request, User currentUser) {
        Task task = new Task(currentUser, request.title(), request.description());
        return TaskResponse.fromEntity(repository.save(task));
    }

    public Page<TaskResponse> list(TaskFilterRequest filter, Pageable pageable, Long userId) {
        validateSort(pageable);
        return repository.findAll(TaskSpecification.withFilter(filter, userId), pageable)
            .map(TaskResponse::fromEntity);
    }

    public Page<TaskResponse> listDeleted(Pageable pageable, Long userId) {
        validateSort(pageable);
        return repository.findAllDeletedByUserId(userId, pageable)
            .map(TaskResponse::fromEntity);
    }

    public TaskResponse getById(Long id, User currentUser) {
        return repository.findByIdAndUserId(id, currentUser.getId())
            .map(TaskResponse::fromEntity)
            .orElseThrow(TaskNotFoundException::new);
    }

    public TaskResponse update(TaskUpdateRequest request, Long id, User currentUser) {
        Task task = repository.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(TaskNotFoundException::new);

        if (request.title() != null && !request.title().isBlank()) {
            task.setTitle(request.title());
        }

        if (request.description() != null && !request.description().isBlank()) {
            task.setDescription(request.description());
        }

        if (request.status() != null) {
            task.setStatus(request.status());
        }

        return TaskResponse.fromEntity(repository.save(task));
    }

    @Transactional
    public TaskResponse restore(Long id, User currentUser) {
        Task task = repository.findDeletedByIdAndUserId(id, currentUser.getId())
            .orElseThrow(TaskNotFoundException::new);

        task.setDeletedAt(null);
        return TaskResponse.fromEntity(task);
    }

    public void delete(Long id, User currentUser) {
        Task task = repository.findByIdAndUserId(id, currentUser.getId())
            .orElseThrow(TaskNotFoundException::new);

        repository.delete(task);
    }

    @Audited(action = "TRASH_EMPTY")
    @Transactional
    public void emptyTrash(Long userId) {
        repository.deleteAllDeletedByUserId(userId);
    }

    @Transactional
    public int purgeExpiredTrash() {
        LocalDateTime limit = LocalDateTime.now(clock).minusDays(30);
        return repository.purgeTrash(limit);
    }

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty());
            }
        }
    }

}
