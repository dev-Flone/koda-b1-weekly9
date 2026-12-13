package com.example.HelpDeskManagementSystem.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfiguration {

    @Bean
    public Path attachmentStoragePath(StorageProperties properties) throws IOException {

        Path storagePath = Path.of(properties.location())
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(storagePath);
        return storagePath;
    }

}
