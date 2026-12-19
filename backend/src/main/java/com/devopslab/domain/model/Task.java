package com.devopslab.domain.model;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité de domaine pure — aucune dépendance Spring/JPA ici.
 * C'est le cœur de l'architecture hexagonale.
 */
@Getter
public class Task {

    private final UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private final Instant createdAt;
    private Instant updatedAt;

    // Constructeur de création (nouvelle tâche)
    public Task(String title, String description, TaskPriority priority) {
        this.id          = UUID.randomUUID();
        this.title       = title;
        this.description = description;
        this.status      = TaskStatus.TODO;
        this.priority    = priority;
        this.createdAt   = Instant.now();
        this.updatedAt   = Instant.now();
    }

    // Constructeur de reconstitution (depuis la BDD)
    public Task(UUID id, String title, String description,
                TaskStatus status, TaskPriority priority,
                Instant createdAt, Instant updatedAt) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.status      = status;
        this.priority    = priority;
        this.createdAt   = createdAt;
        this.updatedAt   = updatedAt;
    }

    // ── Comportements métier ────────────────────────────────

    public void start() {
        if (this.status != TaskStatus.TODO) {
            throw new IllegalStateException("Seule une tâche TODO peut être démarrée");
        }
        this.status    = TaskStatus.IN_PROGRESS;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (this.status != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Seule une tâche IN_PROGRESS peut être complétée");
        }
        this.status    = TaskStatus.DONE;
        this.updatedAt = Instant.now();
    }

    public void updateDetails(String title, String description, TaskPriority priority) {
        if (this.status == TaskStatus.DONE) {
            throw new IllegalStateException("Impossible de modifier une tâche terminée");
        }
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.updatedAt   = Instant.now();
    }
}
