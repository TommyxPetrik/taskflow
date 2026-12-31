package com.taskflow.backend.dto.user;

import com.taskflow.backend.enums.UserRole;

import java.time.Instant;

public record UserResponse(

        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        UserRole role,
        boolean enabled,
        Instant createdAt

) {}