package com.taskflow.backend.mapper;

import com.taskflow.backend.dto.project.ProjectResponse;
import com.taskflow.backend.dto.project.ProjectMemberResponse;
import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.enums.ProjectRole;

import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(
            Project project,
            ProjectRole role
    ) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getDueDate(),
                role,
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public ProjectMemberResponse toMemberResponse(
            ProjectMember member
    ) {

        return new ProjectMemberResponse(
                member.getUser().getId(),
                member.getUser().getUsername(),
                member.getUser().getFirstName(),
                member.getUser().getLastName(),
                member.getRole(),
                member.getCreatedAt()
        );
    }
}