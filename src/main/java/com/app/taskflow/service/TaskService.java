package com.app.taskflow.service;

import com.app.taskflow.model.Project;
import com.app.taskflow.model.Task;
import com.app.taskflow.model.User;
import com.app.taskflow.model.enums.TaskStatus;
import com.app.taskflow.repository.ProjectRepository;
import com.app.taskflow.repository.TaskRepository;
import com.app.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public List<Task> listTasks() {
        return taskRepository.findAll();
    }

    // RF-14
    public Task createTask(String title, String description, Long projectId, String creatorEmail, String assigneeEmail, LocalDate dueDate) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projeto não existe."));

        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new RuntimeException("Utilizador criador da task não existe."));

        User assignee = userRepository.findByEmail(assigneeEmail)
                .orElseThrow(() -> new RuntimeException("Utilizador assignado não existe."));

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setCreator(creator);
        task.setAssignee(assignee);
        task.setProject(project);
        task.setDueDate(dueDate);

        return taskRepository.save(task);
    }

    // RF-15
    public List<Task> getTasksByProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projeto não existe."));

        return taskRepository.findByProject(project);
    }

    // RF-16
    public Task getTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));
    }

    // RF-17
    // TODO

    // RF-18
    public Task updateStatus(Long id, TaskStatus status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));

        task.setStatus(status);
        return taskRepository.save(task);
    }

    // RF-19
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
        // TODO - Apagar comentários associados
    }

    // RF-20
    public List<Task> getTasksByUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilizador não existe."));

        return taskRepository.findByAssignee(user);
    }

}
