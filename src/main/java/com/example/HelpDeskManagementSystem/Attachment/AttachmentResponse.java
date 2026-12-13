package com.example.HelpDeskManagementSystem.Attachment;

import java.time.Instant;

public record AttachmentResponse(

        Long id,
        Long ticketId,
        String originalFilename,
        String contentType,
        long size,
        Instant uploadedAt

) {

}
