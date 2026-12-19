package com.devopslab.infrastructure.web.dto;

import com.devopslab.domain.model.TaskPriority;
import com.devopslab.domain.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public class TaskDto {

    // ── Requête : création / mise à jour ────────────────────

    public record CreateRequest(
            @NotBlank(message = "Le titre est obligatoire")
            @Size(max = 255, message = "Le titre ne peut pas dépasser 255 caractères")
            String title,

            String description,

            @NotNull(message = "La priorité est obligatoire")
            TaskPriority priority
    ) {}

    // ── Réponse ─────────────────────────────────────────────

    public record Response(
            UUID id,
            String title,
            String description,
            TaskStatus status,
            TaskPriority priority,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
