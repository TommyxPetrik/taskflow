package com.taskflow.backend.security;

import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.enums.ProjectRole;
import com.taskflow.backend.repository.ProjectMemberRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class ProjectPermissionService {

    private final ProjectMemberRepository memberRepository;

    public ProjectMember requireMembership(
            Long projectId,
            Long userId
    ) {

        return memberRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not a project member"
                        )
                );
    }

    public ProjectMember requireRole(
            Long projectId,
            Long userId,
            ProjectRole... allowedRoles
    ) {

        ProjectMember member =
                requireMembership(projectId, userId);

        boolean allowed = Arrays.stream(allowedRoles)
                .anyMatch(role -> role == member.getRole());

        if (!allowed) {
            throw new AccessDeniedException(
                    "Insufficient project permissions"
            );
        }

        return member;
    }

    public void requireCanManageMember(
            ProjectRole actor,
            ProjectRole target
    ) {

        if (target == ProjectRole.OWNER) {
            throw new AccessDeniedException(
                    "Project owner cannot be modified"
            );
        }

        if (actor == ProjectRole.OWNER) {
            return;
        }

        if (actor == ProjectRole.MANAGER
                && (target == ProjectRole.DEVELOPER
                || target == ProjectRole.VIEWER)) {
            return;
        }

        throw new AccessDeniedException(
                "Cannot manage this project role"
        );
    }
}