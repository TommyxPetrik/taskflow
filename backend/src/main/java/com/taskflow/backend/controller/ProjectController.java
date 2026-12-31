package com.taskflow.backend.controller;

import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.project.*;
import com.taskflow.backend.enums.ProjectRole;
import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.service.ProjectService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

@Tag(
        name = "Projects",
        description = "Project management operations"
)
@Tag(
        name = "project controller",
        description = "Project and task statistics"
)
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @Operation(
            summary = "Create project",
            description = "Creates a project and assigns the current user as OWNER"
    )
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(projectService.createProject(
                        request,
                        user.getId()
                ));
    }

    @Operation(
            summary = "Get user projects",
            description = "Returns a paginated list of projects accessible to the current user"
    )
    @GetMapping
    public PageResponse<ProjectResponse> getMyProjects(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) ProjectRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return projectService.getMyProjects(
                user.getId(),
                search,
                role,
                page,
                size,
                sortBy,
                direction
        );
    }

    @Operation(
            summary = "Get project details",
            description = "Returns details of a project accessible to the current user"
    )
    @GetMapping("/{projectId}")
    public ProjectResponse getProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return projectService.getProject(
                projectId,
                user.getId()
        );
    }

    @Operation(
            summary = "Update project",
            description = "Updates project information. Requires OWNER or MANAGER role"
    )
    @PutMapping("/{projectId}")
    public ProjectResponse updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return projectService.updateProject(
                projectId,
                request,
                user.getId()
        );
    }

    @Operation(
            summary = "Delete project",
            description = "Deletes a project. Requires OWNER role"
    )
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        projectService.deleteProject(
                projectId,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    public List<ProjectMemberResponse> getMembers(
            @PathVariable Long projectId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return projectService.getMembers(
                projectId,
                user.getId()
        );
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(projectService.addMember(
                        projectId,
                        request,
                        user.getId()
                ));
    }

    @PatchMapping("/{projectId}/members/{memberUserId}/role")
    public ProjectMemberResponse updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long memberUserId,
            @Valid @RequestBody UpdateMemberRoleRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return projectService.updateMemberRole(
                projectId,
                memberUserId,
                request,
                user.getId()
        );
    }

    @DeleteMapping("/{projectId}/members/{memberUserId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long memberUserId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        projectService.removeMember(
                projectId,
                memberUserId,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }
}