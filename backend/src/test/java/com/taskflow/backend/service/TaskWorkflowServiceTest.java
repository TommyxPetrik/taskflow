package com.taskflow.backend.service;

import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.exception.InvalidTaskStatusException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class TaskWorkflowServiceTest {

    private TaskWorkflowService workflowService;

    @BeforeEach
    void setUp() {

        workflowService = new TaskWorkflowService();
    }

    @Test
    @DisplayName("TODO can move to IN_PROGRESS")
    void shouldAllowTodoToInProgress() {

        // Arrange

        TaskStatus currentStatus = TaskStatus.TODO;

        TaskStatus newStatus = TaskStatus.IN_PROGRESS;

        // Act + Assert

        assertDoesNotThrow(() ->
                workflowService.validateTransition(
                        currentStatus,
                        newStatus
                )
        );
    }

    @Test
    @DisplayName("TODO cannot move directly to DONE")
    void shouldRejectTodoToDone() {

        assertThrows(
                InvalidTaskStatusException.class,

                () -> workflowService.validateTransition(
                        TaskStatus.TODO,
                        TaskStatus.DONE
                )
        );
    }

    @ParameterizedTest
    @CsvSource({
            "BACKLOG, TODO",
            "TODO, IN_PROGRESS",
            "IN_PROGRESS, IN_REVIEW",
            "IN_REVIEW, DONE",
            "DONE, TODO",
            "CANCELLED, BACKLOG",
            "TODO, CANCELLED",
            "IN_REVIEW, IN_PROGRESS"
    })
    void shouldAllowValidTransitions(

            TaskStatus currentStatus,

            TaskStatus newStatus

    ) {

        assertDoesNotThrow(() ->
                workflowService.validateTransition(
                        currentStatus,
                        newStatus
                )
        );
    }

    @ParameterizedTest
    @CsvSource({
            "BACKLOG, DONE",
            "TODO, DONE",
            "DONE, IN_PROGRESS",
            "CANCELLED, DONE"
    })
    void shouldRejectInvalidTransitions(

            TaskStatus currentStatus,

            TaskStatus newStatus

    ) {

        assertThrows(
                InvalidTaskStatusException.class,

                () -> workflowService.validateTransition(
                        currentStatus,
                        newStatus
                )
        );
    }

    @Test
    void shouldAllowSameStatus() {

        assertDoesNotThrow(() ->
                workflowService.validateTransition(
                        TaskStatus.TODO,
                        TaskStatus.TODO
                )
        );
    }
}