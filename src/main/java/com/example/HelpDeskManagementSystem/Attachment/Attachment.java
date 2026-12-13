package com.example.HelpDeskManagementSystem.Attachment;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Attachment {
    private Long id;
    private Long ticketId;
    private String originalFileName;
    private String storedFileName;
    private String contentType;
    private long size;
    private Instant uploadedAt;
}
