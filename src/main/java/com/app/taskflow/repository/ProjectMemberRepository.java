package com.app.taskflow.repository;

import com.app.taskflow.model.Project;
import com.app.taskflow.model.ProjectMember;
import com.app.taskflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    Optional<ProjectMember> findByUserAndProject(User user, Project project);

    Optional<List<ProjectMember>> findByUser(User user);

    Optional<List<ProjectMember>> findByProject(Project project);

    Optional<Object> findByProjectIdAndUserEmail(Long projectId, String email);
}
