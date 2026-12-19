package com.devopslab.application.usecase;

import com.devopslab.domain.model.Task;
import com.devopslab.domain.model.TaskPriority;
import com.devopslab.domain.model.TaskStatus;
import com.devopslab.domain.port.out.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService — tests unitaires")
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = new Task("Dockeriser l'app", "Créer un Dockerfile", TaskPriority.HIGH);
    }

    @Test
    @DisplayName("Créer une tâche — doit retourner une tâche avec statut TODO")
    void createTask_shouldReturnTaskWithTodoStatus() {
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        Task result = taskService.createTask("Dockeriser l'app", "Créer un Dockerfile", TaskPriority.HIGH);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(result.getTitle()).isEqualTo("Dockeriser l'app");
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Démarrer une tâche — doit passer de TODO à IN_PROGRESS")
    void startTask_shouldTransitionToInProgress() {
        when(taskRepository.findById(sampleTask.getId())).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = taskService.startTask(sampleTask.getId());

        assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Compléter une tâche — doit passer de IN_PROGRESS à DONE")
    void completeTask_shouldTransitionToDone() {
        sampleTask.start();
        when(taskRepository.findById(sampleTask.getId())).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = taskService.completeTask(sampleTask.getId());

        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    @DisplayName("Récupérer une tâche inexistante — doit lever NoSuchElementException")
    void getTask_withUnknownId_shouldThrow() {
        UUID unknownId = UUID.randomUUID();
        when(taskRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(unknownId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining(unknownId.toString());
    }

    @Test
    @DisplayName("Lister les tâches — doit retourner toutes les tâches")
    void getAllTasks_shouldReturnAllTasks() {
        Task task2 = new Task("CI/CD Pipeline", "GitHub Actions", TaskPriority.MEDIUM);
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask, task2));

        List<Task> result = taskService.getAllTasks();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Compléter une tâche TODO — doit lever IllegalStateException")
    void completeTask_fromTodo_shouldThrow() {
        when(taskRepository.findById(sampleTask.getId())).thenReturn(Optional.of(sampleTask));
        UUID randomUUID = UUID.randomUUID();
        assertThatThrownBy(() -> taskService.completeTask(randomUUID))
                .isInstanceOf(IllegalStateException.class);
    }
}
