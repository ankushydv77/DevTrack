package com.example.devtrack.service;

import com.example.devtrack.dto.UserSummary;
import com.example.devtrack.entity.User;
import com.example.devtrack.exception.ResourceNotFoundException;
import com.example.devtrack.model.Role;
import com.example.devtrack.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public List<UserSummary> listAssignableUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.DEVELOPER)
                .map(this::toSummary)
                .toList();
    }

    public UserSummary toSummary(User user) {
        if (user == null) return null;
        return new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
