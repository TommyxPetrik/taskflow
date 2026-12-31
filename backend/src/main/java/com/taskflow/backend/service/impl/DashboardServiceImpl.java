package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.dashboard.DashboardResponse;
import com.taskflow.backend.dto.dashboard.DashboardResponse.ChartCount;
import com.taskflow.backend.dto.dashboard.DashboardResponse.ProjectProgress;

import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;

import com.taskflow.backend.repository.DashboardRepository;
import com.taskflow.backend.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.time.Clock;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl
        implements DashboardService {

    private final DashboardRepository dashboardRepository;
    private final Clock applicationClock;

    @Override
    @Transactional(
            readOnly = true,
            isolation = Isolation.REPEATABLE_READ
    )
    public DashboardResponse getDashboard(
            Long userId
    ) {

        // 1. Tasks by status

        Map<TaskStatus, Long> statusCounts =
                new EnumMap<>(TaskStatus.class);

        dashboardRepository
                .countTasksByStatus(userId)
                .forEach(row -> {

                    statusCounts.put(
                            row.getStatus(),
                            row.getTotal()
                    );
                });

        List<ChartCount> tasksByStatus =
                Arrays.stream(TaskStatus.values())

                        .map(status -> new ChartCount(

                                status.name(),

                                statusCounts.getOrDefault(
                                        status,
                                        0L
                                )
                        ))

                        .toList();

        // 2. Tasks by priority

        Map<TaskPriority, Long> priorityCounts =
                new EnumMap<>(TaskPriority.class);

        dashboardRepository
                .countTasksByPriority(userId)
                .forEach(row -> {

                    priorityCounts.put(
                            row.getPriority(),
                            row.getTotal()
                    );
                });

        List<ChartCount> tasksByPriority =
                Arrays.stream(TaskPriority.values())

                        .map(priority -> new ChartCount(

                                priority.name(),

                                priorityCounts.getOrDefault(
                                        priority,
                                        0L
                                )
                        ))

                        .toList();

        // 3. Total tasks

        long totalTasks = statusCounts.values()

                .stream()

                .mapToLong(Long::longValue)

                .sum();

        // 4. Completed tasks

        long completedTasks = statusCounts.getOrDefault(
                TaskStatus.DONE,
                0L
        );

        // 5. Overdue tasks

        long overdueTasks =
                dashboardRepository.countOverdueTasks(

                        userId,
                        LocalDate.now(applicationClock),

                        TaskStatus.DONE,

                        TaskStatus.CANCELLED
                );

        // 6. Project progress

        List<ProjectProgress> projects =
                dashboardRepository
                        .findProjectStats(
                                userId,
                                TaskStatus.DONE
                        )

                        .stream()

                        .map(this::toProjectProgress)

                        .toList();

        // 7. Final response

        return new DashboardResponse(

                projects.size(),

                totalTasks,

                completedTasks,

                overdueTasks,

                tasksByStatus,

                tasksByPriority,

                projects
        );
    }

    private ProjectProgress toProjectProgress(
            DashboardRepository.ProjectStats stats
    ) {

        long totalTasks = stats.getTotalTasks();

        long completedTasks = stats.getCompletedTasks();

        int progress = totalTasks == 0

                ? 0

                : (int) Math.round(
                completedTasks * 100.0 / totalTasks
        );

        return new ProjectProgress(

                stats.getProjectId(),

                stats.getProjectName(),

                totalTasks,

                completedTasks,

                progress
        );
    }
}