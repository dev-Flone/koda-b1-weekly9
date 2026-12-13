package com.example.HelpDeskManagementSystem.Runner;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.startup", name = "info-enabled", havingValue = "true")
public class ApplicationStartupRunner implements ApplicationRunner {

    private final Environment environment;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String applicationName = environment.getProperty(
                "spring.application.name",
                "Unknown Application");

        String port = environment.getProperty(
                "server.port",
                "8080");

        String[] activeProfiles = environment.getActiveProfiles();

        log.info("==========================================");
        log.info("Application startup completed");
        log.info("Application Name: {}", applicationName);
        log.info("Server Port: {}", port);
        log.info("Active Profiles: {}", activeProfiles.length > 0 ? String.join(",", activeProfiles) : "default");
        log.info("==========================================");

    }

}
