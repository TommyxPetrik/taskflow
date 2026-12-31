package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.auth.AuthResponse;
import com.taskflow.backend.dto.auth.LoginRequest;
import com.taskflow.backend.dto.auth.RegisterRequest;
import com.taskflow.backend.dto.user.UserResponse;

import com.taskflow.backend.entity.User;
import com.taskflow.backend.enums.UserRole;

import com.taskflow.backend.exception.DuplicateResourceException;

import com.taskflow.backend.mapper.UserMapper;
import com.taskflow.backend.repository.UserRepository;

import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    // 1. SUCCESSFUL REGISTRATION

    @Test
    void shouldRegisterUserSuccessfully() {

        // Arrange

        RegisterRequest request =
                mock(RegisterRequest.class);

        UserResponse response =
                mock(UserResponse.class);

        when(request.email())
                .thenReturn("  PETER@example.com  ");

        when(request.username())
                .thenReturn("  Peter  ");

        when(request.password())
                .thenReturn("TestPassword123!");

        when(request.firstName())
                .thenReturn("  Peter  ");

        when(request.lastName())
                .thenReturn("  Novak  ");

        when(userRepository.existsByEmail("peter@example.com"))
                .thenReturn(false);

        when(userRepository.existsByUsername("peter"))
                .thenReturn(false);

        when(passwordEncoder.encode("TestPassword123!"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        when(userMapper.toResponse(any(User.class)))
                .thenReturn(response);

        // Act

        UserResponse result =
                authService.register(request);

        // Assert

        assertSame(response, result);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository)
                .save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals(
                "peter@example.com",
                savedUser.getEmail()
        );

        assertEquals(
                "peter",
                savedUser.getUsername()
        );

        assertEquals(
                "Peter",
                savedUser.getFirstName()
        );

        assertEquals(
                "Novak",
                savedUser.getLastName()
        );

        assertEquals(
                UserRole.USER,
                savedUser.getRole()
        );

        assertTrue(savedUser.isEnabled());

        assertEquals(
                "encoded-password",
                savedUser.getPassword()
        );

        assertNotEquals(
                "TestPassword123!",
                savedUser.getPassword()
        );

        verify(passwordEncoder)
                .encode("TestPassword123!");
    }

    // 2. DUPLICATE EMAIL

    @Test
    void shouldRejectDuplicateEmail() {

        RegisterRequest request =
                mock(RegisterRequest.class);

        when(request.email())
                .thenReturn("peter@example.com");

        when(request.username())
                .thenReturn("peter");

        when(userRepository.existsByEmail("peter@example.com"))
                .thenReturn(true);

        DuplicateResourceException exception =
                assertThrows(

                        DuplicateResourceException.class,

                        () -> authService.register(request)
                );

        assertEquals(
                "Email is already registered",
                exception.getMessage()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                userMapper
        );
    }

    // 3. DUPLICATE USERNAME

    @Test
    void shouldRejectDuplicateUsername() {

        RegisterRequest request =
                mock(RegisterRequest.class);

        when(request.email())
                .thenReturn("new@example.com");

        when(request.username())
                .thenReturn("peter");

        when(userRepository.existsByEmail("new@example.com"))
                .thenReturn(false);

        when(userRepository.existsByUsername("peter"))
                .thenReturn(true);

        DuplicateResourceException exception =
                assertThrows(

                        DuplicateResourceException.class,

                        () -> authService.register(request)
                );

        assertEquals(
                "Username is already taken",
                exception.getMessage()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                userMapper
        );
    }

    // 4. REGISTRATION PASSWORD TOO LONG

    @Test
    void shouldRejectPasswordLongerThan72Bytes() {

        RegisterRequest request =
                mock(RegisterRequest.class);

        when(request.email())
                .thenReturn("peter@example.com");

        when(request.username())
                .thenReturn("peter");

        when(request.password())
                .thenReturn("á".repeat(37));

        when(userRepository.existsByEmail("peter@example.com"))
                .thenReturn(false);

        when(userRepository.existsByUsername("peter"))
                .thenReturn(false);

        IllegalArgumentException exception =
                assertThrows(

                        IllegalArgumentException.class,

                        () -> authService.register(request)
                );

        assertEquals(
                "Password must not exceed 72 bytes",
                exception.getMessage()
        );

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    // 5. SUCCESSFUL LOGIN

    @Test
    void shouldLoginSuccessfully() {

        // Arrange

        LoginRequest request =
                mock(LoginRequest.class);

        Authentication authentication =
                mock(Authentication.class);

        CustomUserDetails userDetails =
                mock(CustomUserDetails.class);

        User user = new User();

        UserResponse userResponse =
                mock(UserResponse.class);

        when(request.email())
                .thenReturn("  PETER@example.com  ");

        when(request.password())
                .thenReturn("TestPassword123!");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        when(userDetails.getUser())
                .thenReturn(user);

        when(jwtService.generateToken(userDetails))
                .thenReturn("test-jwt-token");

        when(userMapper.toResponse(user))
                .thenReturn(userResponse);

        // Act

        AuthResponse result =
                authService.login(request);

        // Assert

        assertNotNull(result);

        assertEquals(
                "test-jwt-token",
                result.accessToken()
        );

        assertSame(
                userResponse,
                result.user()
        );

        ArgumentCaptor<Authentication> authCaptor =
                ArgumentCaptor.forClass(Authentication.class);

        verify(authenticationManager)
                .authenticate(authCaptor.capture());

        Authentication submittedAuthentication =
                authCaptor.getValue();

        assertEquals(
                "peter@example.com",
                submittedAuthentication.getName()
        );

        assertEquals(
                "TestPassword123!",
                submittedAuthentication.getCredentials()
        );

        verify(jwtService)
                .generateToken(userDetails);

        verify(jwtService)
                .getExpirationInSeconds();
    }

    // 6. INVALID LOGIN CREDENTIALS

    @Test
    void shouldRejectInvalidCredentials() {

        LoginRequest request =
                mock(LoginRequest.class);

        when(request.email())
                .thenReturn("peter@example.com");

        when(request.password())
                .thenReturn("wrong-password");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new BadCredentialsException(
                        "Invalid email or password"
                )
        );

        assertThrows(

                BadCredentialsException.class,

                () -> authService.login(request)
        );

        verifyNoInteractions(
                jwtService,
                userMapper
        );
    }

    // 7. DISABLED USER

    @Test
    void shouldRejectDisabledUser() {

        LoginRequest request =
                mock(LoginRequest.class);

        when(request.email())
                .thenReturn("peter@example.com");

        when(request.password())
                .thenReturn("TestPassword123!");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(
                new DisabledException(
                        "User is disabled"
                )
        );

        assertThrows(

                DisabledException.class,

                () -> authService.login(request)
        );

        verifyNoInteractions(
                jwtService,
                userMapper
        );
    }

    // 8. LOGIN PASSWORD TOO LONG

    @Test
    void shouldRejectLoginWithTooLongPassword() {

        LoginRequest request =
                mock(LoginRequest.class);

        when(request.email())
                .thenReturn("peter@example.com");

        when(request.password())
                .thenReturn("a".repeat(73));

        assertThrows(

                BadCredentialsException.class,

                () -> authService.login(request)
        );

        verifyNoInteractions(
                authenticationManager,
                jwtService,
                userMapper
        );
    }
}