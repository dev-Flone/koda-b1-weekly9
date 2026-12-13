package com.example.HelpDeskManagementSystem.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final String START_TIME = "requestStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        request.setAttribute(START_TIME, System.nanoTime());

        log.info(
                "Incoming request: {} {}", request.getMethod(), request.getRequestURI());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {

        Object startTime = request.getAttribute(START_TIME);

        if (startTime instanceof Long start) {

            long duration = (System.nanoTime() - start) / 1_000_000;

            if (ex != null) {
                log.warn(
                        "Request completed with exception: {} {} -> {} ({} ms), exception={}",
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        duration,
                        ex.getClass().getSimpleName());
            } else {
                log.info(
                        "Request completed: {} {} -> {} ({} ms}",
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        duration);
            }
        }
    }
}
