package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.project.CreateProjectRequest;
import com.taskflow.backend.dto.project.ProjectResponse;

import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.entity.User;

import com.taskflow.backend.enums.ProjectRole;

import com.taskflow.backend.exception.ResourceNotFoundException;

import com.taskflow.backend.mapper.ProjectMapper;

import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.ProjectMemberRepository;
import com.taskflow.backend.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void shouldCreateProjectAndAssignOwner() {

        // Arrange

        Long userId = 1L;

        User user = new User();

        LocalDate dueDate =
                LocalDate.of(2027, 3, 1);

        CreateProjectRequest request =
                mock(CreateProjectRequest.class);

        ProjectResponse response =
                mock(ProjectResponse.class);

        when(request.name())
                .thenReturn("  TaskFlow Development  ");

        when(request.description())
                .thenReturn("Development of TaskFlow");

        when(request.dueDate())
                .thenReturn(dueDate);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        when(projectMapper.toResponse(
                any(Project.class),
                eq(ProjectRole.OWNER)
        )).thenReturn(response);

        // Act

        ProjectResponse result =
                projectService.createProject(
                        request,
                        userId
                );

        // Assert

        assertSame(response, result);

        ArgumentCaptor<Project> projectCaptor =
                ArgumentCaptor.forClass(Project.class);

        verify(projectRepository)
                .save(projectCaptor.capture());

        Project savedProject =
                projectCaptor.getValue();

        assertEquals(
                "TaskFlow Development",
                savedProject.getName()
        );

        assertEquals(
                "Development of TaskFlow",
                savedProject.getDescription()
        );

        assertEquals(
                dueDate,
                savedProject.getDueDate()
        );

        ArgumentCaptor<ProjectMember> memberCaptor =
                ArgumentCaptor.forClass(ProjectMember.class);

        verify(memberRepository)
                .save(memberCaptor.capture());

        ProjectMember savedMember =
                memberCaptor.getValue();

        assertSame(user, savedMember.getUser());

        assertSame(
                savedProject,
                savedMember.getProject()
        );

        assertEquals(
                ProjectRole.OWNER,
                savedMember.getRole()
        );
    }

    @Test
    void shouldRejectProjectForNonExistingUser() {

        // Arrange

        Long userId = 999L;

        CreateProjectRequest request =
                mock(CreateProjectRequest.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // Act + Assert

        assertThrows(

                ResourceNotFoundException.class,

                () -> projectService.createProject(
                        request,
                        userId
                )
        );

        verifyNoInteractions(
                projectRepository,
                memberRepository,
                projectMapper
        );
    }
}