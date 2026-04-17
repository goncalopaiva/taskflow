package com.app.taskflow.service;

import com.app.taskflow.dto.request.ProjectDTO;
import com.app.taskflow.model.Project;
import com.app.taskflow.model.ProjectMember;
import com.app.taskflow.model.User;
import com.app.taskflow.model.enums.ProjectMemberRole;
import com.app.taskflow.model.enums.ProjectStatus;
import com.app.taskflow.repository.ProjectMemberRepository;
import com.app.taskflow.repository.ProjectRepository;
import com.app.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectDTO convertToDTO(Project project) {
        ProjectDTO dto = new ProjectDTO();
        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getProjectStatus().toString());
        return dto;
    }

    public List<Project> listProjects() {
        return projectRepository.findAll();
    }

    public void deleteProject(Long id) {
        if (projectRepository.existsById(id)) {
            projectRepository.deleteById(id);
        } else {
            throw new RuntimeException("Projeto não existe.");
        }
    }

    // RF-06
    public Project createProject(String name, String description, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setOwner(user);

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(project);
        projectMember.setRole(ProjectMemberRole.MANAGER);
        projectMember.setUser(user);
        projectMemberRepository.save(projectMember);

        return projectRepository.save(project);
    }

    // RF-07
    public List<ProjectDTO> listProjectsByUser(String email) {
        return projectRepository.findByOwnerEmail(email)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // RF-08
    public Optional<Project> getProject(Long id) {
        return projectRepository.findById(id);
    }

    // RF-09
    public ProjectDTO updateProject(Long id, ProjectDTO dto) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Projeto não encontrado"));

        project.setName(dto.getName());
        project.setDescription(dto.getDescription());

        return convertToDTO(projectRepository.save(project));
    }

    // RF-10
    public ProjectDTO archiveProject(Long id) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Projeto não encontrado!"));

        project.setProjectStatus(ProjectStatus.ARCHIVED);

        return convertToDTO(projectRepository.save(project));
    }

    // RF-11
    public void addMember(Long id, String email, ProjectMemberRole role) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Projeto não encontrado!"));

        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(project);
        projectMember.setUser(user);
        projectMember.setRole(role);

        projectMemberRepository.save(projectMember);
    }

    // RF-12
    public void removeMember(Long id, String email) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Projeto não encontrado!"));

        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        ProjectMember projectMember = projectMemberRepository.findByUserAndProject(user, project).orElseThrow(() -> new RuntimeException("Projeto/User não encontrado"));

        projectMemberRepository.delete(projectMember);
    }

    // RF-13
    public void changeMemberRole(Long id, String email, ProjectMemberRole role) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new RuntimeException("Projeto não encontrado!"));

        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        ProjectMember projectMember = projectMemberRepository.findByUserAndProject(user, project).orElseThrow(() -> new RuntimeException("Projeto/User não encontrado"));
        projectMember.setRole(role);

        projectMemberRepository.save(projectMember);
    }

}
