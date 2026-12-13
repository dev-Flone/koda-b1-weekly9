package com.example.HelpDeskManagementSystem.Attachment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.unit.DataSize;

import com.example.HelpDeskManagementSystem.Config.StorageProperties;

class AttachmentValidatorTest {

    @Test
    void validateShouldAcceptPdfWithMatchingContent() throws Exception {
        AttachmentValidator validator = new AttachmentValidator(
                new StorageProperties("./storage/attachments", DataSize.ofMegabytes(1)));
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf",
                "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj".getBytes());

        assertDoesNotThrow(() -> validator.validate(file));
    }

    @Test
    void validateShouldRejectEmptyFile() {
        AttachmentValidator validator = new AttachmentValidator(
                new StorageProperties("./storage/attachments", DataSize.ofMegabytes(1)));
        MockMultipartFile file = new MockMultipartFile("file", "empty.pdf", "application/pdf", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldRejectFileLargerThanConfiguredLimit() {
        AttachmentValidator validator = new AttachmentValidator(
                new StorageProperties("./storage/attachments", DataSize.ofBytes(4)));
        MockMultipartFile file = new MockMultipartFile("file", "large.pdf", "application/pdf",
                "%PDF-1.4".getBytes());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldRejectUnsupportedExtension() {
        AttachmentValidator validator = new AttachmentValidator(
                new StorageProperties("./storage/attachments", DataSize.ofMegabytes(1)));
        MockMultipartFile file = new MockMultipartFile("file", "script.exe",
                "application/octet-stream", "MZ".getBytes());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(file));
    }

    @Test
    void validateShouldRejectContentThatDoesNotMatchExtension() {
        AttachmentValidator validator = new AttachmentValidator(
                new StorageProperties("./storage/attachments", DataSize.ofMegabytes(1)));
        MockMultipartFile file = new MockMultipartFile("file", "fake.png",
                "image/png", "%PDF-1.4\nnot a png".getBytes());

        assertThrows(IllegalArgumentException.class, () -> validator.validate(file));
    }
}
