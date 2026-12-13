package com.example.HelpDeskManagementSystem.Filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID = "X-Correlation-ID";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String correlationId = resolveCorrelationId(request.getHeader(CORRELATION_ID));
        long startTime = System.nanoTime();

        try {
            MDC.put("correlationId", correlationId);

            response.setHeader(CORRELATION_ID, correlationId);

            log.info(
                    "Incoming request: {} {}",
                    request.getMethod(),
                    request.getRequestURI());

            filterChain.doFilter(request, response);
        } finally {
            long duration = (System.nanoTime() - startTime) / 1_000_000;

            log.info("HTTP {} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), response.getStatus(),
                    duration);

            MDC.remove("correlationId");

        }
    }

    // Helper
    private String resolveCorrelationId(String incomingId) {

        if (incomingId != null && !incomingId.isBlank()) {

            try {
                UUID uuid = UUID.fromString(incomingId);

                if (uuid.toString().equalsIgnoreCase(incomingId))
                    return uuid.toString();
            } catch (IllegalArgumentException ignored) {

                // Invalid correlation ID, generate a new one
            }
        }

        return UUID.randomUUID().toString();
    }
}
