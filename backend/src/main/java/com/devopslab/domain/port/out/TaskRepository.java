package com.devopslab.domain.port.out;

import com.devopslab.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port sortant — ce dont le domaine a besoin de l'infrastructure.
 * Le domaine définit le contrat, l'infrastructure l'implémente.
 * Inversion de dépendance : le domaine ne dépend PAS de JPA.
 */
public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findAll();

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
