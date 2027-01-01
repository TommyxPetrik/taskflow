package com.taskflow.backend.security;

import org.junit.jupiter.api.Test;

import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class AuthRateLimitFilterTest {

    @Test
    void shouldRejectRequestsAfterLimit() throws Exception {

        AuthRateLimitFilter filter =
                new AuthRateLimitFilter(2, 1);

        for (int i = 0; i < 2; i++) {

            MockHttpServletRequest request =
                    new MockHttpServletRequest(
                            "POST",
                            "/api/auth/login"
                    );

            MockHttpServletResponse response =
                    new MockHttpServletResponse();

            filter.doFilter(
                    request,
                    response,
                    new MockFilterChain()
            );

            assertEquals(200, response.getStatus());
        }

        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "POST",
                        "/api/auth/login"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        filter.doFilter(
                request,
                response,
                new MockFilterChain()
        );

        assertEquals(429, response.getStatus());

        assertNotNull(
                response.getHeader("Retry-After")
        );
    }

    @Test
    void shouldNotLimitHealthEndpoint() throws Exception {

        AuthRateLimitFilter filter =
                new AuthRateLimitFilter(1, 1);

        for (int i = 0; i < 5; i++) {

            MockHttpServletRequest request =
                    new MockHttpServletRequest(
                            "GET",
                            "/api/health"
                    );

            MockHttpServletResponse response =
                    new MockHttpServletResponse();

            filter.doFilter(
                    request,
                    response,
                    new MockFilterChain()
            );

            assertEquals(200, response.getStatus());
        }
    }
}