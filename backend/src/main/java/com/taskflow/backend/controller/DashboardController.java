package com.taskflow.backend.controller;

import com.taskflow.backend.dto.dashboard.DashboardResponse;
import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
        name = "Dashboard",
        description = "Project and task statistics"
)
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse getDashboard(

            @AuthenticationPrincipal
            CustomUserDetails user

    ) {

        return dashboardService.getDashboard(
                user.getId()
        );
    }
}