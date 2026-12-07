package com.example.devtrack.controller;

import com.example.devtrack.dto.issue.*;
import com.example.devtrack.model.IssueStatus;
import com.example.devtrack.model.Priority;
import com.example.devtrack.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/issues")
public class IssueController {
    private final IssueService issueService;
    public IssueController(IssueService issueService) { this.issueService = issueService; }

    @GetMapping
    public Page<IssueResponse> list(
            @RequestParam(required = false) IssueStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "updatedAt"));
        return issueService.list(status, priority, projectId, assigneeId, q, pageable);
    }

    @GetMapping("/{id}")
    public IssueResponse get(@PathVariable Long id) { return issueService.get(id); }

    @PostMapping
    public ResponseEntity<IssueResponse> create(@Valid @RequestBody IssueRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(issueService.create(request, principal.getName()));
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public IssueResponse assign(@PathVariable Long id, @Valid @RequestBody AssignIssueRequest request) {
        return issueService.assign(id, request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DEVELOPER')")
    public IssueResponse status(@PathVariable Long id, @Valid @RequestBody UpdateIssueStatusRequest request,
                                Principal principal) {
        return issueService.updateStatus(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        issueService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
