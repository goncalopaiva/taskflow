package com.app.taskflow.service;

import com.app.taskflow.dto.request.LoginRequest;
import com.app.taskflow.dto.request.RegisterRequest;
import com.app.taskflow.model.User;
import com.app.taskflow.model.enums.UserRole;
import com.app.taskflow.repository.UserRepository;
import com.app.taskflow.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void registerUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Erro: Este email já está em uso!");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());

        String hashPassword = passwordEncoder.encode(request.password());
        user.setPassword(hashPassword);

        user.setRole(UserRole.USER);
        user.setActive(true);

        userRepository.save(user);
    }

    public String authenticate(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));

        if (!user.isActive()) {
            throw new RuntimeException("Conta desactivada");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Credenciais inválidas");
        }

        return jwtService.generateToken(user);
    }

    public User getUserByEmail(String email) {
        return null;
    }

}
