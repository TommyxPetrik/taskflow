package com.taskflow.backend.dto.project;

import com.taskflow.backend.enums.ProjectRole;

import java.time.Instant;

public record ProjectMemberResponse(

        Long userId,
        String username,
        String firstName,
        String lastName,
        ProjectRole role,
        Instant joinedAt

) {}