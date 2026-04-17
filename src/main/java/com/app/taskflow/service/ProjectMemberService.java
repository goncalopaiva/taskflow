package com.app.taskflow.service;

import com.app.taskflow.model.Project;
import com.app.taskflow.model.ProjectMember;
import com.app.taskflow.model.User;
import com.app.taskflow.model.enums.ProjectMemberRole;
import com.app.taskflow.repository.ProjectMemberRepository;
import com.app.taskflow.repository.ProjectRepository;
import com.app.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectMemberService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public Optional<ProjectMember> getProjectMember(Long id) {
        return projectMemberRepository.findById(id);
    }

    public Optional<ProjectMember> getProjectMemberByUserAndProject(User user, Project project) {
        return projectMemberRepository.findByUserAndProject(user, project);
    }

    public long countManagersInProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado."));

        List<ProjectMember> projectMemberList = projectMemberRepository.findByProject(project)
                .orElseThrow(() -> new RuntimeException("Nao existem relações projeto/utilizador para este projeto"));

        long count = 0;

        for (ProjectMember projectMember : projectMemberList) {
            if (projectMember.getRole() == ProjectMemberRole.MANAGER) {
                count++;
            }
        }

        return count;
    }

    public boolean isUserMemberOfProject(Long projectId, String email) {
        // findByUserAndProject deve devolver um Optional<ProjectMember>
        return projectMemberRepository.findByProjectIdAndUserEmail(projectId, email).isPresent();
    }

}
