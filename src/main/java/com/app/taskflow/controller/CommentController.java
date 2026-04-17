package com.app.taskflow.controller;

import com.app.taskflow.dto.request.CommentRequest;
import com.app.taskflow.model.Comment;
import com.app.taskflow.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // RF-21
    @PostMapping("/task/{taskId}")
    public ResponseEntity<Comment> createComment(@PathVariable Long taskId, @RequestBody CommentRequest request) {
        String email = "admin@taskflow.pt";

        Comment comment = commentService.createComment(request.getText(), taskId, email);
        return ResponseEntity.ok(comment);
    }

}
