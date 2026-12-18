package com.ivan.musiclog.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ivan.musiclog.dto.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MILLIS = 60_000L;
    private static final int LOGIN_LIMIT = 10;
    private static final int REGISTER_LIMIT = 5;
    private static final int CLEANUP_EVERY = 100;

    private final ObjectMapper objectMapper;
    private final LongSupplier clock;
    private final Map<String, Deque<Long>> attempts = new HashMap<>();
    private final Object lock = new Object();
    private int requestsSinceCleanup = 0;

    public RateLimitFilter(ObjectMapper objectMapper) {
        this(objectMapper, System::currentTimeMillis);
    }

    // Para tests: permite controlar el reloj
    RateLimitFilter(ObjectMapper objectMapper, LongSupplier clock) {
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        int limit = limitFor(request);
        if (limit == 0) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = request.getRequestURI() + "|" + clientIp(request);
        long retryAfterMillis;

        synchronized (lock) {
            long now = clock.getAsLong();
            Deque<Long> timestamps = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());

            long cutoff = now - WINDOW_MILLIS;
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < limit) {
                timestamps.addLast(now);
                retryAfterMillis = 0;
            } else {
                retryAfterMillis = timestamps.peekFirst() + WINDOW_MILLIS - now;
            }

            if (++requestsSinceCleanup >= CLEANUP_EVERY) {
                requestsSinceCleanup = 0;
                attempts.entrySet().removeIf(entry -> {
                    Deque<Long> deque = entry.getValue();
                    while (!deque.isEmpty() && deque.peekFirst() <= cutoff) {
                        deque.pollFirst();
                    }
                    return deque.isEmpty();
                });
            }
        }

        if (retryAfterMillis > 0) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(
                    HttpHeaders.RETRY_AFTER,
                    String.valueOf((retryAfterMillis + 999) / 1000)
            );
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    new ApiError(
                            HttpStatus.TOO_MANY_REQUESTS.value(),
                            "Demasiados intentos. Inténtalo de nuevo más tarde."
                    )
            ));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private int limitFor(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return 0;
        }
        String path = request.getRequestURI();
        if ("/auth/login".equals(path)) {
            return LOGIN_LIMIT;
        }
        if ("/auth/register".equals(path)) {
            return REGISTER_LIMIT;
        }
        return 0;
    }

    // En Render el proxy añade la IP real al final de X-Forwarded-For.
    // Usamos la última para que no se pueda falsear con cabeceras inventadas.
    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String[] parts = forwarded.split(",");
            for (int i = parts.length - 1; i >= 0; i--) {
                String candidate = parts[i].trim();
                if (!candidate.isEmpty()) {
                    return candidate;
                }
            }
        }
        return request.getRemoteAddr();
    }
}