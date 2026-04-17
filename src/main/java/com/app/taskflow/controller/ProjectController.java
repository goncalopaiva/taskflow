package com.app.taskflow.controller;

import com.app.taskflow.dto.request.ProjectDTO;
import com.app.taskflow.dto.request.UserDTO;
import com.app.taskflow.model.Project;
import com.app.taskflow.model.ProjectMember;
import com.app.taskflow.model.User;
import com.app.taskflow.model.enums.ProjectMemberRole;
import com.app.taskflow.service.ProjectMemberService;
import com.app.taskflow.service.ProjectService;
import com.app.taskflow.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;
    private final ProjectMemberService projectMemberService;

    @GetMapping("/all-projects")
    public ResponseEntity<List<Project>> listAllProjects() {
        List<Project> projects = projectService.listProjects();
        return ResponseEntity.ok(projects);
    }

    // RF-06
    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody ProjectDTO dto, Principal principal) {
        String email = principal.getName();
        return ResponseEntity.ok(projectService.createProject(dto.getName(), dto.getDescription(), email));
    }

    // RF-07
    @GetMapping("/my-projects")
    public ResponseEntity<List<ProjectDTO>> listProjectByUser(Principal principal) {
        String email = principal.getName();
        List<ProjectDTO> projects = projectService.listProjectsByUser(email);
        return ResponseEntity.ok(projects);
    }

    // RF-08
    @GetMapping("/get/{id}")
    public ResponseEntity<ProjectDTO> getProject(@PathVariable Long id) {
        return projectService.getProject(id)
                .map(project -> ResponseEntity.ok(projectService.convertToDTO(project)))
                .orElse(ResponseEntity.notFound().build());
    }

    // RF-09
    // Aapenas membros com papel MANAGER podem alterar o nome, descrição ou status do projecto.
    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@RequestBody ProjectDTO dto, Principal principal) {
        //TODO
        return null;
    }

    // RF-10
    // Apenas um MANAGER pode arquivar o projecto. Projectos arquivados não permitem criação de novas tarefas.
    @PatchMapping("/{id}/archive")
    public ProjectDTO archiveProject(@PathVariable Long id, Principal principal) {
        String email = principal.getName();
        User user = userService.getUserByEmail(email);

        Project project = projectService.getProject(id)
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado."));

        ProjectMember projectMember = projectMemberService.getProjectMemberByUserAndProject(user, project)
                .orElseThrow(() -> new RuntimeException("Relação utilizador/projeto não encontrada"));

        if (projectMember.getRole() == ProjectMemberRole.MANAGER) {
            return projectService.archiveProject(id);
        } else {
            throw new RuntimeException("O utilizador não tem permissões para arquivar o projeto.");
        }
    }

    // RF-11
    // Apenas um MANAGER pode convidar um utilizador pelo email. O utilizador convidado torna-se membro com papel MEMBER.
    // TODO

    // RF-12
    // Apenas um MANAGER pode remover um membro do projecto. O MANAGER não se pode remover a si próprio se for o único MANAGER
    @DeleteMapping("/{id}/members")
    public ProjectDTO removeMember(@PathVariable Long id, @RequestBody UserDTO userToRemove, Principal principal) {
        String currentUserEmail = principal.getName();
        User currentUser = userService.getUserByEmail(currentUserEmail);

        Project project = projectService.getProject(id)
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado."));

        ProjectMember currentMember = projectMemberService.getProjectMemberByUserAndProject(currentUser, project)
                .orElseThrow(() -> new RuntimeException("Relação utilizador/projeto não encontrada"));

        if (currentMember.getRole() != ProjectMemberRole.MANAGER) {
            throw new RuntimeException("Apenas managers podem remover membros.");
        }

        if (currentUserEmail.equals(userToRemove.getEmail())) {
            long managersCount = projectMemberService.countManagersInProject(id);
            if (managersCount <= 1) {
                throw new RuntimeException("Não te podes remover a ti próprio sendo o único manager.");
            }
        }

        projectService.removeMember(id, userToRemove.getEmail());
        return ResponseEntity.ok(projectService.convertToDTO(project)).getBody();
    }

    // RF-13
    // Apenas um MANAGER pode promover um MEMBER a MANAGER ou rebaixar um MANAGER a MEMBER.
    @PutMapping("/{id}/members/role")
    public ProjectDTO changeMemberRole(@PathVariable Long id, @RequestBody UserDTO userToChange, Principal principal) {
        String currentUserEmail = principal.getName();
        User currentUser = userService.getUserByEmail(currentUserEmail);

        Project project = projectService.getProject(id)
                .orElseThrow(() -> new RuntimeException("Projeto não encontrado."));

        ProjectMember currentMember = projectMemberService.getProjectMemberByUserAndProject(currentUser, project)
                .orElseThrow(() -> new RuntimeException("Relação utilizador/projeto não encontrada"));

        if (currentMember.getRole() != ProjectMemberRole.MANAGER) {
            throw new RuntimeException("Apenas managers podem remover membros.");
        }

        User user = userService.getUserByEmail(userToChange.getEmail());

        ProjectMember memberToChange = projectMemberService.getProjectMemberByUserAndProject(user, project)
                .orElseThrow(() -> new RuntimeException("Relação utilizador/projeto não encontrada"));

        if (memberToChange.getRole() == ProjectMemberRole.MEMBER) {
            projectService.changeMemberRole(id, userToChange.getEmail(), ProjectMemberRole.MANAGER);
        } else {
            projectService.changeMemberRole(id, userToChange.getEmail(), ProjectMemberRole.MEMBER);
        }

        return ResponseEntity.ok(projectService.convertToDTO(project)).getBody();
    }

}
