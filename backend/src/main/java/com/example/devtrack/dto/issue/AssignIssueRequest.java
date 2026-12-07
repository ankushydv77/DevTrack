package com.example.devtrack.dto.issue;

import jakarta.validation.constraints.NotNull;

public record AssignIssueRequest(@NotNull Long assigneeId) {}
