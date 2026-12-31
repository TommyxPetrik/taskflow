package com.taskflow.backend.dto.auth;

import com.taskflow.backend.dto.user.UserResponse;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user

) {}