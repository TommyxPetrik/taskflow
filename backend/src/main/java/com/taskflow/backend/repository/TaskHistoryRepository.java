package com.taskflow.backend.repository;

import com.taskflow.backend.entity.TaskHistory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskHistoryRepository
        extends JpaRepository<TaskHistory, Long> {

    @EntityGraph(attributePaths = "changedBy")
    List<TaskHistory> findAllByTaskIdOrderByCreatedAtDescIdDesc(
            Long taskId
    );
}