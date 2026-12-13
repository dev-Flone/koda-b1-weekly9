package com.example.HelpDeskManagementSystem.Ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Mapper.CategoryMapper;
import com.example.HelpDeskManagementSystem.Mapper.TicketMapper;

class TicketMapperTest {

    private final TicketMapper mapper = new TicketMapper(new CategoryMapper());

    @Test
    void toEntityShouldSetOpenStatusAndCreatedAt() {
        CreateTicketRequest request = new CreateTicketRequest("Internet down", "No connection",
                "Alex", "alex@example.com", 1L, Priority.HIGH);
        Category category = new Category(1L, "NETWORK", "Network");

        Tickets result = mapper.toEntity(request, category);

        assertEquals(TicketStatus.OPEN, result.getStatus());
        assertEquals(category, result.getCategory());
        assertNotNull(result.getCreatedAt());
    }

    @Test
    void toResponseShouldPreserveOriginalCreatedAt() {
        Instant createdAt = Instant.parse("2026-01-01T12:00:00Z");
        Tickets ticket = new Tickets(1L, "TKT-12345678", "Title", "Description",
                "Alex", "alex@example.com", new Category(1L, "NETWORK", "Network"),
                Priority.HIGH, TicketStatus.OPEN, createdAt);

        TicketResponse result = mapper.toResponse(ticket);

        assertEquals(createdAt, result.createdAt());
    }

    @Test
    void updateEntityShouldUpdateMutableTicketFields() {
        Tickets ticket = new Tickets(1L, "TKT-12345678", "Old", "Old description",
                "Alex", "alex@example.com", new Category(1L, "OLD", "Old"),
                Priority.LOW, TicketStatus.OPEN, Instant.parse("2026-01-01T00:00:00Z"));
        Category newCategory = new Category(2L, "NETWORK", "Network");
        UpdateTicketRequest request = new UpdateTicketRequest("New", "New description",
                "Sam", "sam@example.com", 2L, Priority.CRITICAL, TicketStatus.IN_PROGRESS);

        mapper.updateEntity(ticket, request, newCategory);

        assertEquals("New", ticket.getTitle());
        assertEquals(newCategory, ticket.getCategory());
        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertEquals("TKT-12345678", ticket.getReportNumber());
    }
}
