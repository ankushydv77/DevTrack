package com.example.devtrack.dto.project;

import com.example.devtrack.dto.UserSummary;
import java.time.Instant;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        UserSummary owner,
        Instant createdAt,
        Instant updatedAt
) {}
