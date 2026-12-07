package com.example.devtrack.dto.auth;

import com.example.devtrack.model.Role;

public record AuthResponse(
        String token,
        Long userId,
        String name,
        String email,
        Role role
) {}
