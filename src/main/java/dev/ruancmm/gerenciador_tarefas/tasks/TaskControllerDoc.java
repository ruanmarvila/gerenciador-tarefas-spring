package dev.ruancmm.gerenciador_tarefas.tasks;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;

import dev.ruancmm.gerenciador_tarefas.core.exception.ErrorResponse;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskCreateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskFilterRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.request.TaskUpdateRequest;
import dev.ruancmm.gerenciador_tarefas.tasks.dto.response.TaskResponse;
import dev.ruancmm.gerenciador_tarefas.users.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
    name = "Tasks", 
    description = "Endpoints for managing authenticated user tasks with soft delete and trash support"
)
@SecurityRequirement(name = "bearerAuth")
public interface TaskControllerDoc {

    @Operation(summary = "Create a task")
    @ApiResponse(responseCode = "201", description = "Task created")
    ResponseEntity<TaskResponse> create(
        TaskCreateRequest request, 
        @Parameter(hidden = true) User currentUser
    );

    @Operation(
        summary = "List tasks",
        description = "Paginated list of the user's tasks, with optional filters. Maximun page size is 50."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of tasks"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid sort property",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))   
        ),
    })
        
    PagedModel<TaskResponse> list(
        TaskFilterRequest filter,
        Pageable pageable,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Get task by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Task found"),
        @ApiResponse(
            responseCode = "404", 
            description = "Task not found or does not belong to the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))    
        )
    })
    ResponseEntity<TaskResponse> get(
        @Parameter(description = "Task ID", required = true) Long id,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(
        summary = "Update task", 
        description = "Partial update: send only the fields that change. At least one field is required."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated task"),
        @ApiResponse(
            responseCode = "404", 
            description = "Task not found or does not belong to the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "422",
            description = "No valid fields provided in title, description or status",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<TaskResponse> update(
        @Parameter(description = "Task ID", required = true) Long id,
        TaskUpdateRequest request,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Move task to the trash (soft delete)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Task moved to trash"),
        @ApiResponse(
            responseCode = "404", 
            description = "Task not found or does not belong to the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<Void> delete(
        @Parameter(description = "Task ID", required = true) Long id,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "List tasks in trash")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Paginated list of trashed tasks"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid sort property",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))   
        )
    })
    PagedModel<TaskResponse> trash(
        Pageable pageable,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Restore task from trash")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Restored task"),
        @ApiResponse(
            responseCode = "404", 
            description = "Task not found or does not belong to the authenticated user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    ResponseEntity<TaskResponse> restore(
        @Parameter(description = "Task ID", required = true) Long id,
        @Parameter(hidden = true) User currentUser
    );

    @Operation(summary = "Empty user trash")
    @ApiResponse(responseCode = "204", description = "Trash emptied")
    ResponseEntity<Void> emptyTrash(
        @Parameter(hidden = true) User currentUser
    );
}
