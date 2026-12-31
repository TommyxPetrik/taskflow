package com.taskflow.backend.dto.project;

import com.taskflow.backend.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(

        @NotNull
        ProjectRole role

) {}