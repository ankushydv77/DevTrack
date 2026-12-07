package com.example.devtrack.dto.issue;

import com.example.devtrack.model.IssueStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateIssueStatusRequest(@NotNull IssueStatus status) {}
