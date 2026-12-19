package com.devopslab.infrastructure.web.controller;

import com.devopslab.domain.model.Task;
import com.devopslab.domain.port.in.TaskUseCase;
import com.devopslab.infrastructure.web.dto.TaskDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Adaptateur entrant REST — traduit HTTP en appels use case.
 * Ne contient aucune logique métier.
 */
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")  // sera affiné en prod via Nginx
@Tag(name = "Tasks", description = "Gestion des tâches")
public class TaskController {

    private final TaskUseCase taskUseCase;

    public TaskController(TaskUseCase taskUseCase) {
        this.taskUseCase = taskUseCase;
    }

    @GetMapping
    @Operation(summary = "Liste toutes les tâches")
    public List<TaskDto.Response> getAll() {
        return taskUseCase.getAllTasks().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère une tâche par ID")
    public TaskDto.Response getOne(@PathVariable UUID id) {
        return toResponse(taskUseCase.getTask(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crée une nouvelle tâche")
    public TaskDto.Response create(@Valid @RequestBody TaskDto.CreateRequest request) {
        Task task = taskUseCase.createTask(
                request.title(),
                request.description(),
                request.priority()
        );
        return toResponse(task);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Met à jour une tâche")
    public TaskDto.Response update(
            @PathVariable UUID id,
            @Valid @RequestBody TaskDto.CreateRequest request) {
        Task task = taskUseCase.updateTask(
                id,
                request.title(),
                request.description(),
                request.priority()
        );
        return toResponse(task);
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Démarre une tâche (TODO → IN_PROGRESS)")
    public TaskDto.Response start(@PathVariable UUID id) {
        return toResponse(taskUseCase.startTask(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Complète une tâche (IN_PROGRESS → DONE)")
    public TaskDto.Response complete(@PathVariable UUID id) {
        return toResponse(taskUseCase.completeTask(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprime une tâche")
    public void delete(@PathVariable UUID id) {
        taskUseCase.deleteTask(id);
    }

    // ── Mapping domaine → DTO ────────────────────────────────

    private TaskDto.Response toResponse(Task task) {
        return new TaskDto.Response(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
