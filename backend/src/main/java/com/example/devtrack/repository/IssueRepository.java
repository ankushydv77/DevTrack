package com.example.devtrack.repository;

import com.example.devtrack.entity.Issue;
import com.example.devtrack.model.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface IssueRepository extends JpaRepository<Issue, Long>, JpaSpecificationExecutor<Issue> {
    long countByStatus(IssueStatus status);
    long countByAssigneeId(Long assigneeId);
    boolean existsByProjectId(Long projectId);
}
