package com.example.HelpDeskManagementSystem.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        String location,
        DataSize maxFileSize) {

}
