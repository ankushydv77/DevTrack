package com.example.devtrack.service;

import com.example.devtrack.dto.issue.UpdateIssueStatusRequest;
import com.example.devtrack.entity.Issue;
import com.example.devtrack.entity.User;
import com.example.devtrack.exception.ForbiddenOperationException;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.model.Role;
import com.example.devtrack.repository.IssueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class IssueServiceTest {
    private IssueRepository issueRepository;
    private UserService userService;
    private IssueService issueService;

    @BeforeEach
    void setUp() {
        issueRepository = mock(IssueRepository.class);
        ProjectService projectService = mock(ProjectService.class);
        userService = mock(UserService.class);
        issueService = new IssueService(issueRepository, projectService, userService);
    }

    @Test
    void developerCannotUpdateIssueAssignedToSomeoneElse() {
        User current = new User("Dev A", "a@example.com", "x", Role.DEVELOPER);
        current.setId(1L);
        User another = new User("Dev B", "b@example.com", "x", Role.DEVELOPER);
        another.setId(2L);
        Issue issue = new Issue();
        issue.setId(10L);
        issue.setStatus(IssueStatus.OPEN);
        issue.setAssignee(another);

        when(issueRepository.findById(10L)).thenReturn(java.util.Optional.of(issue));
        when(userService.getByEmail("a@example.com")).thenReturn(current);

        assertThrows(ForbiddenOperationException.class,
                () -> issueService.updateStatus(10L, new UpdateIssueStatusRequest(IssueStatus.IN_PROGRESS), "a@example.com"));
        verify(issueRepository, never()).save(any());
    }
}
