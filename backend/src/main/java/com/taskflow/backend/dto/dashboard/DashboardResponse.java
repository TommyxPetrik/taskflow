package com.taskflow.backend.dto.dashboard;

import java.util.List;

public record DashboardResponse(

        long totalProjects,

        long totalTasks,

        long completedTasks,

        long overdueTasks,

        List<ChartCount> tasksByStatus,

        List<ChartCount> tasksByPriority,

        List<ProjectProgress> projects

) {

    public record ChartCount(

            String name,

            long count

    ) {}

    public record ProjectProgress(

            Long projectId,

            String projectName,

            long totalTasks,

            long completedTasks,

            int progress

    ) {}
}