package com.app.taskflow.repository;

import com.app.taskflow.model.Comment;
import com.app.taskflow.model.Task;
import com.app.taskflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CommentRepository extends JpaRepository<Comment, Long>{

    public List<Comment> findAll();

    public List<Comment> findByAuthor(User author);

    public List<Comment> findByTask(Task task);

}

