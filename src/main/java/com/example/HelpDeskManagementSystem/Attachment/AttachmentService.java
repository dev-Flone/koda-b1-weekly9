package com.example.HelpDeskManagementSystem.Attachment;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Ticket.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TicketRepository ticketRepository;
    private final AttachmentValidator validator;
    private final Path attachmentStoragePath;

    public AttachmentResponse upload(Long ticketId, MultipartFile file) throws IOException {

        // 1. Cek ketersediaan ticket
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + ticketId));

        // 2. Validasi file
        validator.validate(file);

        String detectedMimeType = validator.detectMimeType(file);

        // 3. Buat nama file baru
        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);

        String storedFilename = UUID.randomUUID() + "." + extension;

        // 4. Menentukan lokasi penyimpanan
        Path targetPath = attachmentStoragePath.resolve(storedFilename).normalize();

        if (!targetPath.startsWith(attachmentStoragePath))
            throw new IllegalArgumentException("Invalid attachment storage path");

        // 5. Simpan file
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath);
        }

        try {
            // 6. Buat metadata
            Attachment attachment = new Attachment(
                    null,
                    ticketId,
                    originalFilename,
                    storedFilename,
                    detectedMimeType,
                    file.getSize(),
                    Instant.now());

            // 7. Simpan metadata
            Attachment saved = attachmentRepository.save(attachment);

            return toResponse(saved);

        } catch (RuntimeException ex) {

            // 8. Hapus file jika metadata gagal disimpan
            Files.deleteIfExists(targetPath);

            throw ex;
        }

    }

    public List<AttachmentResponse> findByTicketId(Long ticketId) {

        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + ticketId));

        return attachmentRepository.findByTicketId(ticketId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AttachmentDownload download(Long attachmentId) {

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with ID: " + attachmentId));

        Path filePath = resolveStoredPath(attachment.getStoredFileName());

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath))
            throw new ResourceNotFoundException("Attachment file not found");

        return new AttachmentDownload(
                new FileSystemResource(filePath),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSize());
    }

    public void delete(Long attachmentId) throws IOException {

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with ID " + attachmentId));

        Path filePath = resolveStoredPath(attachment.getStoredFileName());

        attachmentRepository.delete(attachmentId);

        try {

            Files.deleteIfExists(filePath);

        } catch (IOException ex) {

            attachmentRepository.save(attachment);
            throw ex;

        }
    }

    // Helper
    private Path resolveStoredPath(String storedFilename) {

        Path filePath = attachmentStoragePath
                .resolve(storedFilename)
                .normalize();

        if (!filePath.startsWith(attachmentStoragePath))
            throw new IllegalArgumentException("Invalid attachment storage path");

        return filePath;
    }

    private String getExtension(String filename) {

        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename is required");

        int lastDot = filename.lastIndexOf(".");

        if (lastDot <= 0 || lastDot == filename.length() - 1)
            throw new IllegalArgumentException("Invalid file extension");

        return filename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
    }

    private AttachmentResponse toResponse(Attachment attachment) {

        return new AttachmentResponse(
                attachment.getId(),
                attachment.getTicketId(),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSize(),
                attachment.getUploadedAt());
    }

}
