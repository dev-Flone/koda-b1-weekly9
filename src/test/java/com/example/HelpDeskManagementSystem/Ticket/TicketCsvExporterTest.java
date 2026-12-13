package com.example.HelpDeskManagementSystem.Ticket;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.HelpDeskManagementSystem.Category.Category;

class TicketCsvExporterTest {
    private final TicketCsvExporter exporter = new TicketCsvExporter();

    @Test
    void exportShouldIncludeHeaderAndTicketFields() {
        Tickets ticket = new Tickets(1L, "TKT-12345678", "Printer issue", "Printer is offline",
                "Alex", "alex@example.com", new Category(2L, "HARDWARE", "Hardware"),
                Priority.MEDIUM, TicketStatus.OPEN, Instant.parse("2026-01-01T00:00:00Z"));

        String csv = exporter.export(List.of(ticket));

        assertTrue(csv.startsWith("ID,Report Number,Title,Description"));
        assertTrue(csv.contains("\"Printer issue\""));
        assertTrue(csv.contains("\"HARDWARE\""));
    }

    @Test
    void exportShouldEscapeQuotesAndPreventFormulaInjection() {
        Tickets ticket = new Tickets(1L, "TKT-12345678", "=HYPERLINK(\"https://bad.test\")",
                "Description", "Alex", "alex@example.com", null,
                Priority.HIGH, TicketStatus.OPEN, null);

        String csv = exporter.export(List.of(ticket));

        assertTrue(csv.contains("\"'=HYPERLINK(\"\"https://bad.test\"\")\""));
    }

    @Test
    void exportShouldHandleNullOptionalFields() {
        Tickets ticket = new Tickets(1L, "TKT-12345678", "Title", "Description",
                "Alex", "alex@example.com", null, null, null, null);

        String csv = exporter.export(List.of(ticket));

        assertTrue(csv.contains("\"\",\"\",\"\",\"\""));
    }
}
