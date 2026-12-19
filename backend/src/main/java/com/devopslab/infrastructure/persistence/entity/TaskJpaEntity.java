package com.devopslab.infrastructure.persistence.entity;

import com.devopslab.domain.model.TaskPriority;
import com.devopslab.domain.model.TaskStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité JPA — uniquement dans la couche infrastructure.
 * Le domaine ne connaît pas cette classe.
 */
@Entity
@Table(name = "tasks")
@Getter @Setter @NoArgsConstructor
public class TaskJpaEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority priority;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;
}
