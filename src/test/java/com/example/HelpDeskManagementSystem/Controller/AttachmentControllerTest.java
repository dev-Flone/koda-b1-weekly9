package com.example.HelpDeskManagementSystem.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.HelpDeskManagementSystem.Attachment.AttachmentController;
import com.example.HelpDeskManagementSystem.Attachment.AttachmentDownload;
import com.example.HelpDeskManagementSystem.Attachment.AttachmentResponse;
import com.example.HelpDeskManagementSystem.Attachment.AttachmentService;
import com.example.HelpDeskManagementSystem.Exceptions.GlobalExceptionHandling;

@ExtendWith(MockitoExtension.class)
class AttachmentControllerTest {
    @Mock
    AttachmentService service;
    private MockMvc mockMvc;
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AttachmentController(service))
                .setControllerAdvice(new GlobalExceptionHandling())
                .build();
    }

    @Test
    void uploadShouldReturn201() throws Exception {
        when(service.upload(eq(7L), any()))
                .thenReturn(new AttachmentResponse(1L, 7L, "report.pdf",
                        "application/pdf", 12L, Instant.parse("2026-01-01T00:00:00Z")));
        MockMultipartFile file = new MockMultipartFile("file", "report.pdf",
                "application/pdf", "%PDF-1.4 test".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/tickets/7/attachments").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.originalFilename").value("report.pdf"));
    }

    @Test
    void findByTicketShouldReturnAttachmentList() throws Exception {
        when(service.findByTicketId(7L)).thenReturn(List.of(
                new AttachmentResponse(1L, 7L, "report.pdf", "application/pdf", 12L, Instant.now())));
        mockMvc.perform(get("/api/tickets/7/attachments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void downloadShouldReturnFileAndHeaders() throws Exception {
        Path file = tempDir.resolve("report.pdf");
        Files.writeString(file, "%PDF-1.4 test");
        when(service.download(1L)).thenReturn(new AttachmentDownload(
                new FileSystemResource(file), "report.pdf", "application/pdf", Files.size(file)));

        mockMvc.perform(get("/api/attachments/1/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("report.pdf")));
    }

    @Test
    void deleteShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/attachments/1"))
                .andExpect(status().isNoContent());
        verify(service).delete(1L);
    }
}
