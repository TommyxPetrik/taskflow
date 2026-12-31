package com.taskflow.backend.service.impl;

import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.exception.TaskConflictException;
import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.project.*;
import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.enums.ProjectRole;
import com.taskflow.backend.exception.DuplicateResourceException;
import com.taskflow.backend.exception.ResourceNotFoundException;
import com.taskflow.backend.mapper.ProjectMapper;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.ProjectMemberRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.security.ProjectPermissionService;
import com.taskflow.backend.service.ProjectService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;
    private final ProjectPermissionService permissionService;
    private final TaskRepository taskRepository;

    @Override
    public ProjectResponse createProject(
            CreateProjectRequest request,
            Long userId
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Project project = new Project();

        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setDueDate(request.dueDate());

        Project savedProject = projectRepository.save(project);

        ProjectMember owner = new ProjectMember();

        owner.setProject(savedProject);
        owner.setUser(user);
        owner.setRole(ProjectRole.OWNER);

        memberRepository.save(owner);

        return projectMapper.toResponse(
                savedProject,
                ProjectRole.OWNER
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getMyProjects(
            Long userId,
            String search,
            ProjectRole role,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        String sortProperty = switch (sortBy) {

            case "name" -> "project.name";

            case "dueDate" -> "project.dueDate";

            case "updatedAt" -> "project.updatedAt";

            case "createdAt" -> "project.createdAt";

            default -> throw new IllegalArgumentException(
                    "Invalid sorting property"
            );
        };

        Sort sort = Sort.by(direction, sortProperty)
                .and(Sort.by("id"));

        PageRequest pageable = PageRequest.of(
                page,
                size,
                sort
        );

        return PageResponse.from(

                memberRepository.findUserProjects(
                        userId,
                        search == null ? "" : search.trim(),
                        role,
                        pageable
                ).map(member ->
                        projectMapper.toResponse(
                                member.getProject(),
                                member.getRole()
                        )
                )
        );
    }
    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProject(
            Long projectId,
            Long userId
    ) {

        ProjectMember member =
                permissionService.requireMembership(
                        projectId,
                        userId
                );

        return projectMapper.toResponse(
                member.getProject(),
                member.getRole()
        );
    }
    @Override
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request,
            Long userId
    ) {

        Project project = getLockedProject(projectId);

        ProjectMember member =
                permissionService.requireRole(
                        projectId,
                        userId,
                        ProjectRole.OWNER,
                        ProjectRole.MANAGER
                );

        project.setName(request.name().trim());
        project.setDescription(request.description());
        project.setDueDate(request.dueDate());

        Project updatedProject =
                projectRepository.saveAndFlush(project);

        return projectMapper.toResponse(
                updatedProject,
                member.getRole()
        );
    }
    @Override
    public void deleteProject(
            Long projectId,
            Long userId
    ) {

        Project project = getLockedProject(projectId);

        permissionService.requireRole(
                projectId,
                userId,
                ProjectRole.OWNER
        );

        projectRepository.delete(project);
    }
    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getMembers(
            Long projectId,
            Long userId
    ) {

        permissionService.requireMembership(
                projectId,
                userId
        );

        return memberRepository
                .findAllByProjectId(projectId)
                .stream()
                .map(projectMapper::toMemberResponse)
                .toList();
    }
    @Override
    public ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request,
            Long userId
    ) {

        Project project = getLockedProject(projectId);

        ProjectMember actor =
                permissionService.requireRole(
                        projectId,
                        userId,
                        ProjectRole.OWNER,
                        ProjectRole.MANAGER
                );

        permissionService.requireCanManageMember(
                actor.getRole(),
                request.role()
        );

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active user not found"
                        )
                );

        if (memberRepository.existsByProjectIdAndUserId(
                projectId,
                user.getId()
        )) {
            throw new DuplicateResourceException(
                    "User is already a project member"
            );
        }

        ProjectMember member = new ProjectMember();

        member.setProject(project);
        member.setUser(user);
        member.setRole(request.role());

        return projectMapper.toMemberResponse(
                memberRepository.save(member)
        );
    }
    @Override
    public ProjectMemberResponse updateMemberRole(
            Long projectId,
            Long memberUserId,
            UpdateMemberRoleRequest request,
            Long userId
    ) {

        getLockedProject(projectId);

        ProjectMember actor =
                permissionService.requireRole(
                        projectId,
                        userId,
                        ProjectRole.OWNER,
                        ProjectRole.MANAGER
                );

        ProjectMember member = getProjectMember(
                projectId,
                memberUserId
        );

        permissionService.requireCanManageMember(
                actor.getRole(),
                member.getRole()
        );

        permissionService.requireCanManageMember(
                actor.getRole(),
                request.role()
        );

        member.setRole(request.role());

        return projectMapper.toMemberResponse(
                memberRepository.save(member)
        );
    }

    @Override
    public void removeMember(
            Long projectId,
            Long memberUserId,
            Long userId
    ) {

        getLockedProject(projectId);

        ProjectMember actor =
                permissionService.requireRole(
                        projectId,
                        userId,
                        ProjectRole.OWNER,
                        ProjectRole.MANAGER
                );

        ProjectMember member = getProjectMember(
                projectId,
                memberUserId
        );

        permissionService.requireCanManageMember(
                actor.getRole(),
                member.getRole()
        );

        if (taskRepository.existsByProjectIdAndAssignedUserId(
                projectId,
                memberUserId
        )) {

            throw new TaskConflictException(
                    "Reassign user's tasks before removing the member"
            );
        }

        memberRepository.delete(member);
    }
    private Project getLockedProject(Long projectId) {

        return projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );
    }

    private ProjectMember getProjectMember(
            Long projectId,
            Long userId
    ) {

        return memberRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project member not found"
                        )
                );
    }

}