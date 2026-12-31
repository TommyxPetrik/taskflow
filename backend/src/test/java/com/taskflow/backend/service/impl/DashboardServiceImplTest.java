package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.dashboard.DashboardResponse;
import com.taskflow.backend.dto.dashboard.DashboardResponse.ChartCount;
import com.taskflow.backend.dto.dashboard.DashboardResponse.ProjectProgress;

import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;

import com.taskflow.backend.repository.DashboardRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private DashboardRepository dashboardRepository;

    private DashboardServiceImpl dashboardService;

    private static final Long USER_ID = 1L;

    private static final LocalDate TODAY =
            LocalDate.of(2027, 1, 10);

    @BeforeEach
    void setUp() {

        Clock clock = Clock.fixed(

                Instant.parse("2027-01-10T10:00:00Z"),

                ZoneId.of("Europe/Bratislava")
        );

        dashboardService = new DashboardServiceImpl(
                dashboardRepository,
                clock
        );
    }

    @Test
    void shouldCalculateDashboardStatistics() {

        // Arrange - Status counts

        List<DashboardRepository.StatusCount> statuses =
                List.of(
                        statusCount(TaskStatus.DONE, 4L),
                        statusCount(TaskStatus.TODO, 2L),
                        statusCount(TaskStatus.IN_PROGRESS, 1L)
                );

        when(dashboardRepository.countTasksByStatus(USER_ID))
                .thenReturn(statuses);

        // Arrange - Priority counts

        List<DashboardRepository.PriorityCount> priorities =
                List.of(
                        priorityCount(TaskPriority.LOW, 2L),
                        priorityCount(TaskPriority.HIGH, 5L)
                );

        when(dashboardRepository.countTasksByPriority(USER_ID))
                .thenReturn(priorities);

        // Arrange - Overdue tasks

        when(dashboardRepository.countOverdueTasks(

                USER_ID,

                TODAY,

                TaskStatus.DONE,

                TaskStatus.CANCELLED

        )).thenReturn(1L);

        // Arrange - Project statistics

        List<DashboardRepository.ProjectStats> projects =
                List.of(

                        projectStats(
                                1L,
                                "TaskFlow Development",
                                5L,
                                4L
                        ),

                        projectStats(
                                2L,
                                "Backend API",
                                2L,
                                0L
                        ),

                        projectStats(
                                3L,
                                "Empty project",
                                0L,
                                0L
                        )
                );

        when(dashboardRepository.findProjectStats(
                USER_ID,
                TaskStatus.DONE
        )).thenReturn(projects);

        // Act

        DashboardResponse result =
                dashboardService.getDashboard(USER_ID);

        // Assert

        assertEquals(3L, result.totalProjects());

        assertEquals(7L, result.totalTasks());

        assertEquals(4L, result.completedTasks());

        assertEquals(1L, result.overdueTasks());

        assertTrue(
                result.tasksByStatus().contains(
                        new ChartCount("DONE", 4L)
                )
        );

        assertTrue(
                result.tasksByStatus().contains(
                        new ChartCount("CANCELLED", 0L)
                )
        );

        assertTrue(
                result.tasksByPriority().contains(
                        new ChartCount("HIGH", 5L)
                )
        );

        assertEquals(
                new ProjectProgress(
                        1L,
                        "TaskFlow Development",
                        5L,
                        4L,
                        80
                ),

                result.projects().get(0)
        );

        assertEquals(
                0,
                result.projects().get(2).progress()
        );
    }

    @Test
    void shouldReturnZeroStatisticsWhenNoProjectsExist() {

        // Arrange

        when(dashboardRepository.countTasksByStatus(USER_ID))
                .thenReturn(List.of());

        when(dashboardRepository.countTasksByPriority(USER_ID))
                .thenReturn(List.of());

        when(dashboardRepository.countOverdueTasks(

                USER_ID,

                TODAY,

                TaskStatus.DONE,

                TaskStatus.CANCELLED

        )).thenReturn(0L);

        when(dashboardRepository.findProjectStats(
                USER_ID,
                TaskStatus.DONE
        )).thenReturn(List.of());

        // Act

        DashboardResponse result =
                dashboardService.getDashboard(USER_ID);

        // Assert

        assertEquals(0L, result.totalProjects());

        assertEquals(0L, result.totalTasks());

        assertEquals(0L, result.completedTasks());

        assertEquals(0L, result.overdueTasks());

        assertTrue(result.projects().isEmpty());

        assertEquals(
                TaskStatus.values().length,
                result.tasksByStatus().size()
        );

        assertEquals(
                TaskPriority.values().length,
                result.tasksByPriority().size()
        );

        assertTrue(
                result.tasksByStatus()
                        .stream()
                        .allMatch(item -> item.count() == 0)
        );

        assertTrue(
                result.tasksByPriority()
                        .stream()
                        .allMatch(item -> item.count() == 0)
        );
    }

    // Helper methods

    private DashboardRepository.StatusCount statusCount(

            TaskStatus status,

            Long total

    ) {

        DashboardRepository.StatusCount row =
                mock(DashboardRepository.StatusCount.class);

        when(row.getStatus()).thenReturn(status);

        when(row.getTotal()).thenReturn(total);

        return row;
    }

    private DashboardRepository.PriorityCount priorityCount(

            TaskPriority priority,

            Long total

    ) {

        DashboardRepository.PriorityCount row =
                mock(DashboardRepository.PriorityCount.class);

        when(row.getPriority()).thenReturn(priority);

        when(row.getTotal()).thenReturn(total);

        return row;
    }

    private DashboardRepository.ProjectStats projectStats(

            Long projectId,

            String projectName,

            Long totalTasks,

            Long completedTasks

    ) {

        DashboardRepository.ProjectStats row =
                mock(DashboardRepository.ProjectStats.class);

        when(row.getProjectId())
                .thenReturn(projectId);

        when(row.getProjectName())
                .thenReturn(projectName);

        when(row.getTotalTasks())
                .thenReturn(totalTasks);

        when(row.getCompletedTasks())
                .thenReturn(completedTasks);

        return row;
    }
}