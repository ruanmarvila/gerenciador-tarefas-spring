package dev.ruancmm.gerenciador_tarefas.tasks;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskCreateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskFilterRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.response.TaskResponse;
import dev.ruancmm.gerenciador_tarefas.users.User;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/tasks", produces = MediaType.APPLICATION_JSON_VALUE)
public class TaskController implements TaskControllerDoc {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(
        @RequestBody TaskCreateRequest request, 
        @AuthenticationPrincipal User currentUser
    ) {
        TaskResponse task = service.create(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }

    @GetMapping
    public PagedModel<TaskResponse> list(
        @ParameterObject TaskFilterRequest filter, 
        @ParameterObject Pageable pageable, 
        @AuthenticationPrincipal User currentUser
    ) {
        return new PagedModel<>(service.list(filter, pageable, currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(
        @PathVariable Long id,
        @AuthenticationPrincipal User currentUser
    ) {
        TaskResponse task = service.getById(id, currentUser);
        return ResponseEntity.ok(task);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
        @PathVariable Long id, 
        @RequestBody @Valid TaskUpdateRequest request, 
        @AuthenticationPrincipal User currentUser
    ) {
        TaskResponse task = service.update(request, id, currentUser);
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable Long id, 
        @AuthenticationPrincipal User currentUser
    ) {
        service.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/trash")
    public PagedModel<TaskResponse> trash(
        @ParameterObject Pageable pageable, 
        @AuthenticationPrincipal User currentUser
    ) {
        return new PagedModel<>(service.listDeleted(pageable, currentUser.getId()));
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<TaskResponse> restore(
        @PathVariable Long id, 
        @AuthenticationPrincipal User currentUser
    ) {
        TaskResponse task = service.restore(id, currentUser);
        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/trash")
    public ResponseEntity<Void> emptyTrash(@AuthenticationPrincipal User currentUser) {
        service.emptyTrash(currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
