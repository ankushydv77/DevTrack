package com.example.devtrack.service;

import com.example.devtrack.dto.project.ProjectRequest;
import com.example.devtrack.dto.project.ProjectResponse;
import com.example.devtrack.entity.Project;
import com.example.devtrack.entity.User;
import com.example.devtrack.exception.ConflictException;
import com.example.devtrack.exception.ResourceNotFoundException;
import com.example.devtrack.repository.ProjectRepository;
import com.example.devtrack.repository.IssueRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final IssueRepository issueRepository;

    public ProjectService(ProjectRepository projectRepository, UserService userService, IssueRepository issueRepository) {
        this.projectRepository = projectRepository;
        this.userService = userService;
        this.issueRepository = issueRepository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> list() {
        return projectRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(this::toResponse).toList();
    }

    public Project getEntity(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long id) { return toResponse(getEntity(id)); }

    @Transactional
    public ProjectResponse create(ProjectRequest request, String ownerEmail) {
        if (projectRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("A project with this name already exists");
        }
        User owner = userService.getByEmail(ownerEmail);
        Project project = new Project();
        project.setName(request.name().trim());
        project.setDescription(request.description().trim());
        project.setOwner(owner);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = getEntity(id);
        project.setName(request.name().trim());
        project.setDescription(request.description().trim());
        return toResponse(project);
    }

    @Transactional
    public void delete(Long id) {
        Project project = getEntity(id);
        if (issueRepository.existsByProjectId(id)) {
            throw new ConflictException("Project has issues. Delete or move those issues before deleting the project.");
        }
        projectRepository.delete(project);
    }

    public ProjectResponse toResponse(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                userService.toSummary(p.getOwner()), p.getCreatedAt(), p.getUpdatedAt());
    }
}
