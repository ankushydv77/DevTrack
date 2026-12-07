package com.example.devtrack.service;

import com.example.devtrack.dto.DashboardResponse;
import com.example.devtrack.entity.User;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.repository.IssueRepository;
import com.example.devtrack.repository.ProjectRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
    private final ProjectRepository projectRepository;
    private final IssueRepository issueRepository;
    private final UserService userService;

    public DashboardService(ProjectRepository projectRepository, IssueRepository issueRepository, UserService userService) {
        this.projectRepository = projectRepository;
        this.issueRepository = issueRepository;
        this.userService = userService;
    }

    public DashboardResponse summary(String email) {
        User current = userService.getByEmail(email);
        return new DashboardResponse(
                projectRepository.count(),
                issueRepository.count(),
                issueRepository.countByStatus(IssueStatus.OPEN),
                issueRepository.countByStatus(IssueStatus.IN_PROGRESS),
                issueRepository.countByStatus(IssueStatus.RESOLVED),
                issueRepository.countByStatus(IssueStatus.CLOSED),
                issueRepository.countByAssigneeId(current.getId())
        );
    }
}
