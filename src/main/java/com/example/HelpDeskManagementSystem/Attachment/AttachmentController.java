package com.example.HelpDeskManagementSystem.Attachment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService service;

    @PostMapping(value = "/tickets/{ticketId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AttachmentResponse> upload(
            @PathVariable Long ticketId,
            @RequestParam MultipartFile file) throws IOException {

        AttachmentResponse response = service.upload(ticketId, file);

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/tickets/{ticketId}/attachments")
    public ResponseEntity<List<AttachmentResponse>> findByTicketId(@PathVariable Long ticketId) {

        return ResponseEntity.ok(service.findByTicketId(ticketId));
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<?> download(@PathVariable Long attachmentId) {
        AttachmentDownload download = service.download(attachmentId);

        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(
                        download.originalFilename(),
                        StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok().contentType(MediaType.parseMediaType(
                download.contentType()))
                .contentLength(download.size())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString())
                .body(download.resource());
    }

    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<Void> delete(@PathVariable Long attachmentId) throws IOException {

        service.delete(attachmentId);

        return ResponseEntity.noContent().build();
    }
}
