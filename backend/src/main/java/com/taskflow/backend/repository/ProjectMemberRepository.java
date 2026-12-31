package com.taskflow.backend.repository;

import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.enums.ProjectRole;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    Optional<ProjectMember> findByProjectIdAndUserId(
            Long projectId,
            Long userId
    );

    boolean existsByProjectIdAndUserId(
            Long projectId,
            Long userId
    );

    @EntityGraph(attributePaths = "user")
    List<ProjectMember> findAllByProjectId(Long projectId);

    @EntityGraph(attributePaths = "project")
    @Query("""
        SELECT m FROM ProjectMember m
        WHERE m.user.id = :userId
        AND LOWER(m.project.name)
            LIKE LOWER(CONCAT('%', :search, '%'))
        AND (:role IS NULL OR m.role = :role)
        """)
    Page<ProjectMember> findUserProjects(
            @Param("userId") Long userId,
            @Param("search") String search,
            @Param("role") ProjectRole role,
            Pageable pageable
    );
}