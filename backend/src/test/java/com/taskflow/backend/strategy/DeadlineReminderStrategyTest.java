package com.taskflow.backend.strategy;

import com.taskflow.backend.enums.NotificationType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DeadlineReminderStrategyTest {

    private final LocalDate today =
            LocalDate.of(2027, 1, 10);

    private final DeadlineReminderStrategy approaching =
            new ApproachingDeadlineStrategy();

    private final DeadlineReminderStrategy overdue =
            new OverdueDeadlineStrategy();

    @ParameterizedTest
    @CsvSource({
            "-2, false",
            "-1, false",
            "0, true",
            "1, true",
            "2, true",
            "3, true",
            "4, false",
            "10, false"
    })
    void shouldIdentifyApproachingDeadline(

            int daysOffset,

            boolean expected

    ) {

        // Arrange

        LocalDate dueDate =
                today.plusDays(daysOffset);

        // Act

        boolean result =
                approaching.matches(dueDate, today);

        // Assert

        assertEquals(expected, result);
    }

    @ParameterizedTest
    @CsvSource({
            "-10, true",
            "-1, true",
            "0, false",
            "1, false",
            "3, false"
    })
    void shouldIdentifyOverdueDeadline(

            int daysOffset,

            boolean expected

    ) {

        LocalDate dueDate =
                today.plusDays(daysOffset);

        assertEquals(
                expected,
                overdue.matches(dueDate, today)
        );
    }

    @Test
    void shouldReturnCorrectApproachingType() {

        assertEquals(
                NotificationType.DEADLINE_APPROACHING,
                approaching.getType()
        );
    }

    @Test
    void shouldReturnCorrectOverdueType() {

        assertEquals(
                NotificationType.DEADLINE_OVERDUE,
                overdue.getType()
        );
    }

    @Test
    void shouldReturnDueTodayMessage() {

        assertEquals(
                "Your task is due today.",

                approaching.getMessage(
                        today,
                        today
                )
        );
    }

    @Test
    void shouldReturnOneDayMessage() {

        assertEquals(
                "Your task is due in 1 day.",

                approaching.getMessage(
                        today.plusDays(1),
                        today
                )
        );
    }

    @Test
    void shouldReturnMultipleDaysMessage() {

        assertEquals(
                "Your task is due in 3 days.",

                approaching.getMessage(
                        today.plusDays(3),
                        today
                )
        );
    }

    @Test
    void shouldReturnOverdueMessage() {

        assertEquals(
                "Your task is past its deadline (2027-01-09).",

                overdue.getMessage(
                        today.minusDays(1),
                        today
                )
        );
    }
}