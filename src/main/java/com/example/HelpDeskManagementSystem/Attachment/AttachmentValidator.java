package com.example.HelpDeskManagementSystem.Attachment;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.example.HelpDeskManagementSystem.Config.StorageProperties;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AttachmentValidator {

    private final StorageProperties properties;

    private final Tika tika = new Tika();

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "pdf", "application/pdf",
            "png", "image/png",
            "jpg", "image/jpg",
            "jpeg", "image/jpeg",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    private static final Set<String> ALLOWED_EXTENSIONS = ALLOWED_TYPES.keySet();

    public void validate(MultipartFile file) throws IOException {
        validateNotEmpty(file);
        validateSize(file);
        validateExtension(file);
        validateMimeType(file);
    }

    public String detectMimeType(MultipartFile file) throws IOException {

        try (InputStream inputStream = file.getInputStream()) {

            return tika.detect(inputStream, file.getOriginalFilename());
        }
    }

    // Helper
    private void validateNotEmpty(MultipartFile file) {

        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("Attachment cannot be empty");
    }

    private void validateSize(MultipartFile file) {

        long maxSize = properties.maxFileSize().toBytes();

        if (file.getSize() > maxSize)
            throw new IllegalArgumentException("Attachment exceeds maximum size of " + properties.maxFileSize());
    }

    private void validateExtension(MultipartFile file) {

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank())
            throw new IllegalArgumentException("Attachment filename is required");

        String filename = originalFilename.trim();

        int lastDot = filename.lastIndexOf('.');

        if (lastDot <= 0 | lastDot == filename.length() - 1)
            throw new IllegalArgumentException("Attachment must have a valid file extension");

        String extension = filename.substring(lastDot + 1).toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension))
            throw new IllegalArgumentException("Unsupported attachment extensions: " + extension);

    }

    private void validateMimeType(MultipartFile file) throws IOException {

        String detectedMimeType = detectMimeType(file);

        String extension = getExtension(file.getOriginalFilename());

        String expectedMimeType = ALLOWED_TYPES.get(extension);

        if (!expectedMimeType.equalsIgnoreCase(detectedMimeType))
            throw new IllegalArgumentException("File content does not match its extension. " + "Extension: " + extension
                    + ", Expected MIME: " + expectedMimeType + ", Detected MIME: " + detectedMimeType);
    }

    private String getExtension(String filename) {

        int lastDot = filename.lastIndexOf(".");

        return filename.substring(lastDot + 1).toLowerCase();
    }

}
