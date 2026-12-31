package com.taskflow.backend.dto.project;

import com.taskflow.backend.enums.ProjectRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddProjectMemberRequest(

        @NotBlank
        @Email
        String email,

        @NotNull
        ProjectRole role

) {}