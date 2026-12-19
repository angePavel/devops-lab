package com.devopslab.domain.port.in;

import com.devopslab.domain.model.Task;
import com.devopslab.domain.model.TaskPriority;

import java.util.List;
import java.util.UUID;

/**
 * Port entrant — ce que le monde extérieur peut demander au domaine.
 * Le contrôleur REST dépend de cette interface, jamais de l'implémentation.
 */
public interface TaskUseCase {

    Task createTask(String title, String description, TaskPriority priority);

    Task getTask(UUID id);

    List<Task> getAllTasks();

    Task updateTask(UUID id, String title, String description, TaskPriority priority);

    Task startTask(UUID id);

    Task completeTask(UUID id);

    void deleteTask(UUID id);
}
