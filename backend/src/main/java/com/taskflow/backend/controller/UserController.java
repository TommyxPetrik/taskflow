package com.taskflow.backend.controller;

import com.taskflow.backend.dto.user.UserResponse;
import com.taskflow.backend.mapper.UserMapper;
import com.taskflow.backend.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
        name = "User controller",
        description = "Project and task statistics"
)
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    @GetMapping("/me")
    public UserResponse getCurrentUser(
            @AuthenticationPrincipal
            CustomUserDetails userDetails
    ) {

        return userMapper.toResponse(
                userDetails.getUser()
        );
    }
    @GetMapping("/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminTest() {

        return "Admin access granted!";
    }
}