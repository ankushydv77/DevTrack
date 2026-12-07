package com.example.devtrack.dto.issue;

import com.example.devtrack.dto.UserSummary;
import com.example.devtrack.dto.project.ProjectResponse;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.model.Priority;
import java.time.Instant;

public record IssueResponse(
        Long id,
        String title,
        String description,
        IssueStatus status,
        Priority priority,
        ProjectResponse project,
        UserSummary reporter,
        UserSummary assignee,
        Instant createdAt,
        Instant updatedAt
) {}
