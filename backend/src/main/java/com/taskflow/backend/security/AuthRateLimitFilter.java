package com.taskflow.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private final RateLimitWindow loginWindow;
    private final RateLimitWindow registerWindow;

    public AuthRateLimitFilter(
            int loginLimit,
            int registerLimit
    ) {

        loginWindow = new RateLimitWindow(loginLimit);
        registerWindow = new RateLimitWindow(registerLimit);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        if (!"POST".equals(request.getMethod())) {

            filterChain.doFilter(request, response);
            return;
        }

        RateLimitWindow window;

        switch (path) {

            case "/api/auth/login":
                window = loginWindow;
                break;

            case "/api/auth/register":
                window = registerWindow;
                break;

            default:
                filterChain.doFilter(request, response);
                return;
        }

        long retryAfter = window.tryAcquire();

        if (retryAfter > 0) {

            response.setStatus(429);

            response.setContentType("application/json");

            response.setHeader(
                    "Retry-After",
                    String.valueOf(retryAfter)
            );

            response.getWriter().write(
                    """
                    {
                        "status": 429,
                        "message": "Too many requests. Please try again later."
                    }
                    """
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    private static class RateLimitWindow {

        private static final long WINDOW_DURATION =
                TimeUnit.MINUTES.toNanos(1);

        private final int limit;

        private int requestCount = 0;

        private long windowStart = System.nanoTime();

        private RateLimitWindow(int limit) {

            if (limit <= 0) {
                throw new IllegalArgumentException(
                        "Rate limit must be positive"
                );
            }

            this.limit = limit;
        }

        private synchronized long tryAcquire() {

            long now = System.nanoTime();

            long elapsed = now - windowStart;

            if (elapsed >= WINDOW_DURATION) {

                windowStart = now;

                requestCount = 0;

                elapsed = 0;
            }

            if (requestCount >= limit) {

                long remaining = WINDOW_DURATION - elapsed;

                return Math.max(
                        1,
                        (remaining + 999_999_999L)
                                / 1_000_000_000L
                );
            }

            requestCount++;

            return 0;
        }
    }
}