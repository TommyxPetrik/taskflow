package com.taskflow.backend.entity;

import com.taskflow.backend.enums.TaskHistoryAction;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "task_history")
@Getter
@Setter
@NoArgsConstructor
public class TaskHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by_id", nullable = false)
    private User changedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskHistoryAction action;

    @Column(name = "field_name", length = 50)
    private String fieldName;

    @Column(
            name = "old_value",
            columnDefinition = "TEXT"
    )
    private String oldValue;

    @Column(
            name = "new_value",
            columnDefinition = "TEXT"
    )
    private String newValue;
}