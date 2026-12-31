package com.taskflow.backend.event;

import com.taskflow.backend.entity.TaskHistory;

import com.taskflow.backend.repository.TaskHistoryRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TaskHistoryListener {

    private final TaskHistoryRepository historyRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handleTaskChanged(
            TaskChangedEvent event
    ) {

        TaskHistory history = new TaskHistory();

        history.setTask(
                taskRepository.getReferenceById(
                        event.taskId()
                )
        );

        history.setChangedBy(
                userRepository.getReferenceById(
                        event.changedById()
                )
        );

        history.setAction(event.action());
        history.setFieldName(event.fieldName());
        history.setOldValue(event.oldValue());
        history.setNewValue(event.newValue());

        historyRepository.save(history);
    }
}