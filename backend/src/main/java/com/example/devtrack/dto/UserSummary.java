package com.example.devtrack.dto;

import com.example.devtrack.model.Role;

public record UserSummary(Long id, String name, String email, Role role) {}
