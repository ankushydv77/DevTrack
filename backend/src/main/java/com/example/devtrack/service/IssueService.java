package com.example.devtrack.service;

import com.example.devtrack.dto.issue.*;
import com.example.devtrack.entity.Issue;
import com.example.devtrack.entity.Project;
import com.example.devtrack.entity.User;
import com.example.devtrack.exception.ForbiddenOperationException;
import com.example.devtrack.exception.ResourceNotFoundException;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.model.Priority;
import com.example.devtrack.model.Role;
import com.example.devtrack.repository.IssueRepository;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IssueService {
    private final IssueRepository issueRepository;
    private final ProjectService projectService;
    private final UserService userService;

    public IssueService(IssueRepository issueRepository, ProjectService projectService, UserService userService) {
        this.issueRepository = issueRepository;
        this.projectService = projectService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public Page<IssueResponse> list(IssueStatus status, Priority priority, Long projectId,
                                    Long assigneeId, String q, Pageable pageable) {
        Specification<Issue> spec = Specification.where(null);
        if (status != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        if (priority != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        if (projectId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("project").get("id"), projectId));
        if (assigneeId != null) spec = spec.and((root, query, cb) -> cb.equal(root.join("assignee", JoinType.LEFT).get("id"), assigneeId));
        if (q != null && !q.isBlank()) {
            String term = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), term),
                    cb.like(cb.lower(root.get("description")), term)));
        }
        return issueRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public IssueResponse get(Long id) { return toResponse(getEntity(id)); }

    public Issue getEntity(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));
    }

    @Transactional
    public IssueResponse create(IssueRequest request, String reporterEmail) {
        User reporter = userService.getByEmail(reporterEmail);
        Project project = projectService.getEntity(request.projectId());
        Issue issue = new Issue();
        issue.setTitle(request.title().trim());
        issue.setDescription(request.description().trim());
        issue.setPriority(request.priority());
        issue.setStatus(IssueStatus.OPEN);
        issue.setProject(project);
        issue.setReporter(reporter);

        if (request.assigneeId() != null) {
            if (reporter.getRole() != Role.ADMIN) {
                throw new ForbiddenOperationException("Only ADMIN can assign an issue during creation");
            }
            issue.setAssignee(validDeveloper(request.assigneeId()));
        }
        return toResponse(issueRepository.save(issue));
    }

    @Transactional
    public IssueResponse assign(Long issueId, AssignIssueRequest request) {
        Issue issue = getEntity(issueId);
        issue.setAssignee(validDeveloper(request.assigneeId()));
        return toResponse(issue);
    }

    @Transactional
    public IssueResponse updateStatus(Long issueId, UpdateIssueStatusRequest request, String currentEmail) {
        Issue issue = getEntity(issueId);
        User current = userService.getByEmail(currentEmail);
        if (current.getRole() == Role.DEVELOPER) {
            if (issue.getAssignee() == null || !issue.getAssignee().getId().equals(current.getId())) {
                throw new ForbiddenOperationException("Developers may update only issues assigned to them");
            }
        } else if (current.getRole() != Role.ADMIN) {
            throw new ForbiddenOperationException("Only ADMIN or the assigned DEVELOPER can update issue status");
        }
        validateTransition(issue.getStatus(), request.status());
        issue.changeStatus(request.status());
        return toResponse(issue);
    }

    @Transactional
    public void delete(Long id) { issueRepository.delete(getEntity(id)); }

    private User validDeveloper(Long id) {
        User user = userService.getById(id);
        if (user.getRole() != Role.DEVELOPER) {
            throw new IllegalArgumentException("Issues can be assigned only to DEVELOPER users");
        }
        return user;
    }

    private void validateTransition(IssueStatus from, IssueStatus to) {
        if (from == to) return;
        boolean valid = switch (from) {
            case OPEN -> to == IssueStatus.IN_PROGRESS || to == IssueStatus.CLOSED;
            case IN_PROGRESS -> to == IssueStatus.RESOLVED || to == IssueStatus.OPEN;
            case RESOLVED -> to == IssueStatus.CLOSED || to == IssueStatus.IN_PROGRESS;
            case CLOSED -> to == IssueStatus.OPEN;
        };
        if (!valid) throw new IllegalArgumentException("Invalid status transition: " + from + " -> " + to);
    }

    public IssueResponse toResponse(Issue i) {
        return new IssueResponse(i.getId(), i.getTitle(), i.getDescription(), i.getStatus(), i.getPriority(),
                projectService.toResponse(i.getProject()), userService.toSummary(i.getReporter()),
                userService.toSummary(i.getAssignee()), i.getCreatedAt(), i.getUpdatedAt());
    }
}
