package com.devopslab.application.usecase;

import com.devopslab.domain.model.Task;
import com.devopslab.domain.model.TaskPriority;
import com.devopslab.domain.port.in.TaskUseCase;
import com.devopslab.domain.port.out.TaskRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Couche application — orchestre le domaine, parle aux ports.
 * Aucune logique HTTP ici, aucune logique SQL ici.
 */
@Service
@Transactional
public class TaskService implements TaskUseCase {

    @Resource
    private TaskService service;

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task createTask(String title, String description, TaskPriority priority) {
        Task task = new Task(title, description, priority);
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Tâche introuvable : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public Task updateTask(UUID id, String title, String description, TaskPriority priority) {
        Task task = service.getTask(id);
        task.updateDetails(title, description, priority);
        return taskRepository.save(task);
    }

    @Override
    public Task startTask(UUID id) {
        Task task = service.getTask(id);
        task.start();
        return taskRepository.save(task);
    }

    @Override
    public Task completeTask(UUID id) {
        Task task = service.getTask(id);
        task.complete();
        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw new NoSuchElementException("Tâche introuvable : " + id);
        }
        taskRepository.deleteById(id);
    }
}
