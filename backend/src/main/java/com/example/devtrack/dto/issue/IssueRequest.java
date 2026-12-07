package com.example.devtrack.dto.issue;

import com.example.devtrack.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IssueRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 3000) String description,
        @NotNull Priority priority,
        @NotNull Long projectId,
        Long assigneeId
) {}
