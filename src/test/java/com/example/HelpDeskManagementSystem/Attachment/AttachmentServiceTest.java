package com.example.HelpDeskManagementSystem.Attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Ticket.TicketRepository;
import com.example.HelpDeskManagementSystem.Ticket.Tickets;

@ExtendWith(MockitoExtension.class)
class AttachmentServiceTest {
    @Mock
    AttachmentRepository attachmentRepository;
    @Mock
    TicketRepository ticketRepository;
    @Mock
    AttachmentValidator validator;
    @TempDir
    Path storagePath;

    private AttachmentService service;
    private Tickets ticket;

    @BeforeEach
    void setUp() {
        service = new AttachmentService(attachmentRepository, ticketRepository, validator, storagePath);
        ticket = new Tickets();
        ticket.setId(7L);
    }

    @Test
    void uploadShouldStoreFileAndMetadata() throws Exception {
        byte[] content = "%PDF-1.4\nsample pdf".getBytes();
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", content);
        when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));
        when(validator.detectMimeType(file)).thenReturn("application/pdf");
        when(attachmentRepository.save(any(Attachment.class))).thenAnswer(invocation -> {
            Attachment saved = invocation.getArgument(0);
            saved.setId(21L);
            return saved;
        });

        AttachmentResponse result = service.upload(7L, file);

        assertEquals(21L, result.id());
        assertEquals(7L, result.ticketId());
        assertEquals("report.pdf", result.originalFilename());
        assertEquals(content.length, result.size());
        assertTrue(Files.list(storagePath).findAny().isPresent());
        verify(validator).validate(file);
    }

    @Test
    void uploadShouldFailWhenTicketDoesNotExist() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[] { 1 });
        when(ticketRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.upload(7L, file));
        verify(validator, never()).validate(any());
    }

    @Test
    void uploadShouldDeleteStoredFileWhenMetadataSaveFails() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf",
                "%PDF-1.4\nsample".getBytes());
        when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));
        when(validator.detectMimeType(file)).thenReturn("application/pdf");
        when(attachmentRepository.save(any(Attachment.class))).thenThrow(new IllegalStateException("storage failed"));

        assertThrows(IllegalStateException.class, () -> service.upload(7L, file));
        try (var files = Files.list(storagePath)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void findByTicketIdShouldReturnAttachmentMetadata() {
        Attachment attachment = new Attachment(1L, 7L, "report.pdf", "stored.pdf",
                "application/pdf", 100L, Instant.now());
        when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));
        when(attachmentRepository.findByTicketId(7L)).thenReturn(List.of(attachment));

        List<AttachmentResponse> result = service.findByTicketId(7L);

        assertEquals(1, result.size());
        assertEquals("report.pdf", result.get(0).originalFilename());
    }

    @Test
    void findByTicketIdShouldFailWhenTicketMissing() {
        when(ticketRepository.findById(7L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByTicketId(7L));
    }

    @Test
    void downloadShouldReturnExistingFile() throws Exception {
        Path file = storagePath.resolve("stored.pdf");
        Files.writeString(file, "pdf");
        Attachment attachment = new Attachment(2L, 7L, "original.pdf", "stored.pdf",
                "application/pdf", 3L, Instant.now());
        when(attachmentRepository.findById(2L)).thenReturn(Optional.of(attachment));

        AttachmentDownload result = service.download(2L);

        assertEquals("original.pdf", result.originalFilename());
        assertEquals("application/pdf", result.contentType());
        assertTrue(result.resource().exists());
    }

    @Test
    void downloadShouldFailWhenMetadataMissing() {
        when(attachmentRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.download(404L));
    }

    @Test
    void downloadShouldFailWhenPhysicalFileMissing() {
        Attachment attachment = new Attachment(2L, 7L, "original.pdf", "missing.pdf",
                "application/pdf", 3L, Instant.now());
        when(attachmentRepository.findById(2L)).thenReturn(Optional.of(attachment));
        assertThrows(ResourceNotFoundException.class, () -> service.download(2L));
    }

    @Test
    void deleteShouldRemoveMetadataAndPhysicalFile() throws Exception {
        Path file = storagePath.resolve("stored.pdf");
        Files.writeString(file, "pdf");
        Attachment attachment = new Attachment(2L, 7L, "original.pdf", "stored.pdf",
                "application/pdf", 3L, Instant.now());
        when(attachmentRepository.findById(2L)).thenReturn(Optional.of(attachment));

        service.delete(2L);

        verify(attachmentRepository).delete(2L);
        assertFalse(Files.exists(file));
    }

    @Test
    void deleteShouldFailWhenMetadataMissing() {
        when(attachmentRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(404L));
    }
}
