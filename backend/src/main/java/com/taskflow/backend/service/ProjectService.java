package com.taskflow.backend.service;

import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.project.*;
import com.taskflow.backend.enums.ProjectRole;

import org.springframework.data.domain.Sort;

import java.util.List;

public interface ProjectService {

    ProjectResponse createProject(
            CreateProjectRequest request,
            Long userId
    );

    PageResponse<ProjectResponse> getMyProjects(
            Long userId,
            String search,
            ProjectRole role,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    );

    ProjectResponse getProject(
            Long projectId,
            Long userId
    );

    ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request,
            Long userId
    );

    void deleteProject(
            Long projectId,
            Long userId
    );

    List<ProjectMemberResponse> getMembers(
            Long projectId,
            Long userId
    );

    ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request,
            Long userId
    );

    ProjectMemberResponse updateMemberRole(
            Long projectId,
            Long memberUserId,
            UpdateMemberRoleRequest request,
            Long userId
    );

    void removeMember(
            Long projectId,
            Long memberUserId,
            Long userId
    );
}