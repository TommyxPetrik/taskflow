package com.taskflow.backend.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(

        @NotBlank(message = "Email is required")
        @Schema(
                description = "Registered user email address",
                example = "user@example.com"
        )
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @Schema(
                description = "User account password",
                example = "ExamplePassword123!",
                accessMode = Schema.AccessMode.WRITE_ONLY
        )
        @NotBlank(message = "Password is required")
        @Size(max = 72)
        String password

) {}