package com.projectmanagement.controller;

import com.projectmanagement.dto.ProjectDTO;
import com.projectmanagement.dto.request.AddProjectMemberRequest;
import com.projectmanagement.dto.request.CreateProjectRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDTO>> createProject(
            Authentication authentication,
            @Valid @RequestBody CreateProjectRequest request) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        UUID ownerId = UUID.randomUUID(); // Should extract from actual user
        ProjectDTO project = projectService.createProject(ownerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ProjectDTO>builder()
                        .success(true)
                        .message("Project created successfully")
                        .data(project)
                        .build());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectDTO>> getProject(@PathVariable UUID projectId) {
        ProjectDTO project = projectService.getProjectById(projectId);
        return ResponseEntity.ok(ApiResponse.<ProjectDTO>builder()
                .success(true)
                .message("Project retrieved successfully")
                .data(project)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProjectDTO>>> getAllProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<ProjectDTO> projects = projectService.getAllProjects(PageRequest.of(page, limit));
        return ResponseEntity.ok(ApiResponse.<Page<ProjectDTO>>builder()
                .success(true)
                .message("Projects retrieved successfully")
                .data(projects)
                .build());
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectDTO>> updateProject(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateProjectRequest request) {
        ProjectDTO project = projectService.updateProject(projectId, request);
        return ResponseEntity.ok(ApiResponse.<ProjectDTO>builder()
                .success(true)
                .message("Project updated successfully")
                .data(project)
                .build());
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable UUID projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.noContent()
                .build();
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ApiResponse<ProjectDTO>> addProjectMember(
            @PathVariable UUID projectId,
            @Valid @RequestBody AddProjectMemberRequest request) {
        ProjectDTO project = projectService.addProjectMember(projectId, request.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ProjectDTO>builder()
                        .success(true)
                        .message("Project member added successfully")
                        .data(project)
                        .build());
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeProjectMember(
            @PathVariable UUID projectId,
            @PathVariable UUID userId) {
        projectService.removeProjectMember(projectId, userId);
        return ResponseEntity.noContent()
                .build();
    }
}
