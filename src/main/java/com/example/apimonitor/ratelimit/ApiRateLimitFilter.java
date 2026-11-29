package com.example.apimonitor.ratelimit;

import com.example.apimonitor.auth.CustomUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class ApiRateLimitFilter extends OncePerRequestFilter {

    private final FixedWindowRateLimiter limiter = new FixedWindowRateLimiter();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if (!path.startsWith("/api/v1/")) {
            chain.doFilter(request, response);
            return;
        }

        boolean post = "POST".equals(request.getMethod());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String caller = "ip:" + request.getRemoteAddr();
        int retryAfter;

        if (post && (path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/refresh"))) {
            retryAfter = limiter.retryAfter("login:" + caller, 10);
        } else if (post && path.equals("/api/v1/auth/register")) {
            retryAfter = limiter.retryAfter("register:" + caller, 5);
        } else {
            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user) {
                caller = "user:" + user.id();
            }
            retryAfter = limiter.retryAfter("api:" + caller, 120);
            if (retryAfter == 0 && post && path.endsWith("/executions")) {
                retryAfter = limiter.retryAfter("execution:" + caller, 10);
            }
        }

        if (retryAfter == 0) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setHeader(HttpHeaders.RETRY_AFTER, Integer.toString(retryAfter));
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write("""
                {"type":"about:blank","title":"Too Many Requests","status":429}
                """);
    }
}
