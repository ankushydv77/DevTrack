package com.example.devtrack.dto;

public record DashboardResponse(
        long totalProjects,
        long totalIssues,
        long openIssues,
        long inProgressIssues,
        long resolvedIssues,
        long closedIssues,
        long myAssignedIssues
) {}
