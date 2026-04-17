package com.app.taskflow.controller;

import com.app.taskflow.model.Task;
import com.app.taskflow.model.enums.TaskStatus;
import com.app.taskflow.service.ProjectMemberService;
import com.app.taskflow.service.TaskService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Data
class TaskRequestDTO {
    private String title;
    private String description;
    private String assigneeEmail;
    private LocalDate dueDate;
}

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final ProjectMemberService projectMemberService;

    // RF-14: Criar Tarefa
    @PostMapping("/project/{projectId}")
    public ResponseEntity<Task> createTask(@PathVariable Long projectId, @RequestBody TaskRequestDTO dto, Principal principal) {
        String creatorEmail = "admin@taskflow.pt"; // principal.getName();

        if (!projectMemberService.isUserMemberOfProject(projectId, creatorEmail)) {
            return ResponseEntity.status(403).build();
        }

        Task task = taskService.createTask(
                dto.getTitle(),
                dto.getDescription(),
                projectId,
                creatorEmail,
                dto.getAssigneeEmail(),
                dto.getDueDate()
        );
        return ResponseEntity.ok(task);
    }

    // RF-15
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }

    // RF-16
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTask(id));
    }

    // RF-18
    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(@PathVariable Long id, @RequestParam TaskStatus status) {
        return ResponseEntity.ok(taskService.updateStatus(id, status));
    }

    // RF-19
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    // RF-20
    @GetMapping("/my-tasks")
    public ResponseEntity<List<Task>> getMyTasks(Principal principal) {
        String email = "admin@taskflow.pt"; // principal.getName();
        return ResponseEntity.ok(taskService.getTasksByUser(email));
    }
}
