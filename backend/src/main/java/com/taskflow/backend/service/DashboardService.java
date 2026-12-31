package com.taskflow.backend.service;

import com.taskflow.backend.dto.dashboard.DashboardResponse;

public interface DashboardService {

    DashboardResponse getDashboard(Long userId);
}