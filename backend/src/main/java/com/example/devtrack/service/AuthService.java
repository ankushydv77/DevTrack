package com.example.devtrack.service;

import com.example.devtrack.dto.auth.AuthResponse;
import com.example.devtrack.dto.auth.LoginRequest;
import com.example.devtrack.dto.auth.RegisterRequest;
import com.example.devtrack.entity.User;
import com.example.devtrack.exception.ConflictException;
import com.example.devtrack.model.Role;
import com.example.devtrack.repository.UserRepository;
import com.example.devtrack.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email is already registered");
        }
        Role requestedRole = request.role() == null ? Role.TESTER : request.role();
        if (requestedRole == Role.ADMIN) {
            throw new IllegalArgumentException("Public registration cannot create ADMIN users");
        }
        User user = new User(request.name().trim(), request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()), requestedRole);
        userRepository.save(user);
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.generateToken(user), user.getId(), user.getName(),
                user.getEmail(), user.getRole());
    }
}
