package com.taskflow.backend.scheduler;

import com.taskflow.backend.enums.TaskStatus;

import com.taskflow.backend.repository.DeadlineReminderRepository;
import com.taskflow.backend.repository.DeadlineReminderRepository.ReminderCandidate;

import com.taskflow.backend.service.DeadlineReminderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeadlineReminderScheduler {

    private final DeadlineReminderRepository reminderRepository;

    private final DeadlineReminderService reminderService;

    private final Clock applicationClock;

    @Scheduled(

            cron = "${taskflow.reminders.cron}",

            zone = "${taskflow.reminders.zone}"

    )
    public void checkDeadlines() {

        LocalDate today =
                LocalDate.now(applicationClock);

        log.info(
                "Checking task deadlines..."
        );

        List<ReminderCandidate> candidates =
                reminderRepository.findCandidates(

                        today.plusDays(3),

                        TaskStatus.DONE,

                        TaskStatus.CANCELLED
                );

        log.info(

                "Found {} deadline candidates",

                candidates.size()
        );

        for (ReminderCandidate candidate : candidates) {

            try {

                reminderService.processTask(

                        candidate.getProjectId(),

                        candidate.getTaskId(),

                        today
                );

            } catch (RuntimeException exception) {

                log.error(

                        "Could not process reminder for task {}",

                        candidate.getTaskId(),

                        exception
                );
            }
        }

        log.info(
                "Deadline check completed."
        );
    }
}