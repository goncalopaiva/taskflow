package com.app.taskflow.service;

import com.app.taskflow.model.Comment;
import com.app.taskflow.model.Task;
import com.app.taskflow.model.User;
import com.app.taskflow.repository.CommentRepository;
import com.app.taskflow.repository.TaskRepository;
import com.app.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    // RF-21
    public Comment createComment(String content, Long taskId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task não encontrada"));

        Comment comment = new Comment();
        comment.setAuthor(user);
        comment.setTask(task);
        comment.setContent(content);

        return commentRepository.save(comment);
    }

    // RF-22
    public List<Comment> listTaskComments(Long taskId) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task não encontrada"));

        return commentRepository.findByTask(task);
    }

    // RF-23
    public Comment editComment() {
        return null;
        // TODO
    }

    // RF-24
    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id).orElseThrow(() -> new RuntimeException("Comentário não encontrado"));
        commentRepository.delete(comment);
    }

}
