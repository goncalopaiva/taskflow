package com.app.taskflow.config;

import com.app.taskflow.model.*;
import com.app.taskflow.model.enums.ProjectMemberRole;
import com.app.taskflow.model.enums.ProjectStatus;
import com.app.taskflow.model.enums.UserRole;
import com.app.taskflow.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("dev")
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final PasswordEncoder passwordEncoder;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public DataLoader(UserRepository userRepository, ProjectRepository projectRepository, PasswordEncoder passwordEncoder, TaskRepository taskRepository, CommentRepository commentRepository, ProjectMemberRepository projectMemberRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.passwordEncoder = passwordEncoder;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Override
    public void run(String... args) throws Exception {

        // UTILIZADORES
        if (userRepository.count() > 0) return;

        User admin = new User();
        admin.setName("Administrador");
        admin.setEmail("admin@taskflow.pt");
        admin.setPassword(passwordEncoder.encode("admin1234"));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);

        User alice = createSimpleUser("Alice", "alice@taskflow.pt", "alice1234");
        userRepository.save(alice);

        User rob = createSimpleUser("Roberto", "rob@taskflow.pt", "rob1234");
        userRepository.save(rob);

        // PROJETOS
        Project p1 = new Project();
        p1.setName("Desenvolvimento API TaskFlow");
        p1.setDescription("Projeto para a cadeira de DAW");
        p1.setOwner(admin);
        p1.setProjectStatus(ProjectStatus.ACTIVE);
        projectRepository.save(p1);

        Project p2 = new Project();
        p2.setName("Desenvolvimento em Java");
        p2.setDescription("Projeto para a cadeira de SP");
        p2.setOwner(admin);
        p2.setProjectStatus(ProjectStatus.ACTIVE);
        projectRepository.save(p2);

        // UTILIZADORES DO PROJETO
        ProjectMember pm1 = new ProjectMember();
        pm1.setProject(p1);
        pm1.setUser(admin);
        pm1.setRole(ProjectMemberRole.MANAGER);
        projectMemberRepository.save(pm1);

        ProjectMember pm2 = new ProjectMember();
        pm2.setProject(p1);
        pm2.setUser(alice);
        pm2.setRole(ProjectMemberRole.MEMBER);
        projectMemberRepository.save(pm2);

        // TASKS
        Task t1 = new Task();
        t1.setTitle("Análise de requisitos");
        t1.setDescription("Análise dos requisitos funcionais e não funcionais");
        t1.setProject(p1);
        t1.setCreator(admin);
        t1.setAssignee(admin);
        t1.setDueDate(LocalDate.now());
        taskRepository.save(t1);

        Task t2 = new Task();
        t2.setTitle("Criação de formulário de login");
        t2.setDescription("Criar formulário de login com redes sociais.");
        t2.setProject(p1);
        t2.setCreator(admin);
        t2.setAssignee(alice);
        t2.setDueDate(LocalDate.now());
        taskRepository.save(t2);

        // COMENTÁRIOS
        Comment c1 = new Comment();
        c1.setContent("Comentário de teste");
        c1.setTask(t1);
        c1.setAuthor(admin);
        commentRepository.save(c1);

        Comment c2 = new Comment();
        c2.setContent("Existe novidades?");
        c2.setTask(t1);
        c2.setAuthor(alice);
        commentRepository.save(c2);

        System.out.println("Seed carregados com sucesso.");
    }

    private User createSimpleUser(String name, String email, String password) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(UserRole.USER);
        return userRepository.save(user);
    }
}