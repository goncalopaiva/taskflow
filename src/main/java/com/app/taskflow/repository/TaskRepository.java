package com.app.taskflow.repository;

import com.app.taskflow.model.Project;
import com.app.taskflow.model.Task;
import com.app.taskflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    public List<Task> findAll();

    public List<Task> findByProject(Project project);

    public List<Task> findByAssignee(User assignee);

}
