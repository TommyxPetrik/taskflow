package com.taskflow.backend.security;

import com.taskflow.backend.entity.ProjectMember;
import com.taskflow.backend.enums.ProjectRole;
import com.taskflow.backend.repository.ProjectMemberRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectPermissionServiceTest {

    @Mock
    private ProjectMemberRepository memberRepository;

    @InjectMocks
    private ProjectPermissionService permissionService;

    private static final Long PROJECT_ID = 1L;

    private static final Long USER_ID = 2L;

    // 1. EXISTING PROJECT MEMBER

    @Test
    void shouldReturnExistingProjectMember() {

        // Arrange

        ProjectMember member = new ProjectMember();

        member.setRole(ProjectRole.DEVELOPER);

        when(memberRepository.findByProjectIdAndUserId(
                PROJECT_ID,
                USER_ID
        )).thenReturn(Optional.of(member));

        // Act

        ProjectMember result =
                permissionService.requireMembership(
                        PROJECT_ID,
                        USER_ID
                );

        // Assert

        assertSame(member, result);

        verify(memberRepository)
                .findByProjectIdAndUserId(
                        PROJECT_ID,
                        USER_ID
                );
    }

    // 2. USER IS NOT A PROJECT MEMBER

    @Test
    void shouldRejectNonMember() {

        when(memberRepository.findByProjectIdAndUserId(
                PROJECT_ID,
                USER_ID
        )).thenReturn(Optional.empty());

        AccessDeniedException exception =
                assertThrows(

                        AccessDeniedException.class,

                        () -> permissionService.requireMembership(
                                PROJECT_ID,
                                USER_ID
                        )
                );

        assertEquals(

                "You are not a project member",

                exception.getMessage()
        );
    }

    // 3. ROLE PERMISSIONS

    @ParameterizedTest
    @CsvSource({
            "OWNER, true",
            "MANAGER, true",
            "DEVELOPER, true",
            "VIEWER, false"
    })
    void shouldValidateEditorPermissions(

            ProjectRole role,

            boolean allowed

    ) {

        // Arrange

        ProjectMember member = new ProjectMember();

        member.setRole(role);

        when(memberRepository.findByProjectIdAndUserId(
                PROJECT_ID,
                USER_ID
        )).thenReturn(Optional.of(member));

        // Act + Assert

        if (allowed) {

            ProjectMember result = assertDoesNotThrow(

                    () -> permissionService.requireRole(

                            PROJECT_ID,

                            USER_ID,

                            ProjectRole.OWNER,

                            ProjectRole.MANAGER,

                            ProjectRole.DEVELOPER
                    )
            );

            assertSame(member, result);

        } else {

            AccessDeniedException exception =
                    assertThrows(

                            AccessDeniedException.class,

                            () -> permissionService.requireRole(

                                    PROJECT_ID,

                                    USER_ID,

                                    ProjectRole.OWNER,

                                    ProjectRole.MANAGER,

                                    ProjectRole.DEVELOPER
                            )
                    );

            assertEquals(

                    "Insufficient project permissions",

                    exception.getMessage()
            );
        }
    }

    // 4. MEMBER MANAGEMENT PERMISSIONS

    @ParameterizedTest
    @CsvSource({

            "OWNER, OWNER, false",
            "OWNER, MANAGER, true",
            "OWNER, DEVELOPER, true",
            "OWNER, VIEWER, true",

            "MANAGER, OWNER, false",
            "MANAGER, MANAGER, false",
            "MANAGER, DEVELOPER, true",
            "MANAGER, VIEWER, true",

            "DEVELOPER, OWNER, false",
            "DEVELOPER, MANAGER, false",
            "DEVELOPER, DEVELOPER, false",
            "DEVELOPER, VIEWER, false",

            "VIEWER, OWNER, false",
            "VIEWER, MANAGER, false",
            "VIEWER, DEVELOPER, false",
            "VIEWER, VIEWER, false"
    })
    void shouldValidateMemberManagementPermissions(

            ProjectRole actor,

            ProjectRole target,

            boolean allowed

    ) {

        if (allowed) {

            assertDoesNotThrow(

                    () -> permissionService
                            .requireCanManageMember(
                                    actor,
                                    target
                            )
            );

        } else {

            assertThrows(

                    AccessDeniedException.class,

                    () -> permissionService
                            .requireCanManageMember(
                                    actor,
                                    target
                            )
            );
        }
    }

    // 5. PROJECT OWNER PROTECTION

    @Test
    void shouldNeverAllowOwnerModification() {

        AccessDeniedException exception =
                assertThrows(

                        AccessDeniedException.class,

                        () -> permissionService
                                .requireCanManageMember(

                                        ProjectRole.OWNER,

                                        ProjectRole.OWNER
                                )
                );

        assertEquals(

                "Project owner cannot be modified",

                exception.getMessage()
        );
    }
}