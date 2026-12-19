package com.example.demo.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limits how often one address can submit the forms that check passwords, create accounts or send email.
 * Counts are kept in memory, so each running copy of the app counts separately.
 */
@Component
@Order(SecurityFilterProperties.DEFAULT_FILTER_ORDER - 1) // before Spring Security handles the login
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MILLIS = 15 * 60 * 1000;
    private static final int CLEANUP_SIZE = 10_000;

    private record Window(long start, int count) {
    }

    private final Map<String, Integer> limits;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(@Value("${app.rate-limit.login}") int login,
                           @Value("${app.rate-limit.register}") int register,
                           @Value("${app.rate-limit.contact}") int contact,
                           @Value("${app.rate-limit.forgot-password}") int forgotPassword) {
        this.limits = Map.of("/login", login, "/account", login, "/reset-password", login,
                "/register", register, "/contact/send", contact, "/forgot-password", forgotPassword);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        Integer limit = "POST".equals(request.getMethod()) ? limits.get(path) : null;
        if (limit != null && count(path + "|" + request.getRemoteAddr()) > limit) {
            response.sendError(429);
            return;
        }
        chain.doFilter(request, response);
    }

    private int count(String key) {
        long now = System.currentTimeMillis();
        if (windows.size() > CLEANUP_SIZE) {
            windows.values().removeIf(w -> now - w.start() >= WINDOW_MILLIS);
        }
        return windows.compute(key, (k, w) -> w == null || now - w.start() >= WINDOW_MILLIS
                ? new Window(now, 1)
                : new Window(w.start(), w.count() + 1)).count();
    }
}
