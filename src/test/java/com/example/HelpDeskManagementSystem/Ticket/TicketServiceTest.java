package com.example.HelpDeskManagementSystem.Ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Category.CategoryRepository;
import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Mapper.TicketMapper;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TicketCsvExporter csvExporter;

    @Mock
    private TicketMapper mapper;

    @InjectMocks
    private TicketService ticketService;

    private Category category;
    private Tickets ticket;
    private TicketResponse response;

    @BeforeEach
    void setUp() {
        // Persiapan sebelum SETIAP test
        category = new Category(1L, "NETWORK", "Network Issues");
        ticket = new Tickets(10L, "TKT-123456", "Internet Down", "No Connection", "Alex", "alex@example.com", category,
                Priority.HIGH, TicketStatus.OPEN, Instant.parse("2026-01-01T00:00:00Z"));

        response = new TicketResponse(10L, "TKT-12345678", "Internet down", "No connection", "Alex", "alex@example.com",
                null, Priority.HIGH, TicketStatus.OPEN, ticket.getCreatedAt());
    }

    @Test
    void createTicketShouldSaveTicketAndReturnResponse() {
        CreateTicketRequest request = new CreateTicketRequest("Internet down", "No connection",
                "Alex", "alex@example.com", 1L, Priority.HIGH);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(mapper.toEntity(request, category)).thenReturn(ticket);
        when(ticketRepository.existsByReportNumber(anyString())).thenReturn(false);
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toResponse(ticket)).thenReturn(response);

        TicketResponse result = ticketService.createTicket(request);

        assertEquals(response, result);
        assertTrue(ticket.getReportNumber().matches("TKT-[A-F0-9]{8}"));
        verify(ticketRepository).save(ticket);
    }

    @Test
    void createTicketShouldFailWhenCategoryDoesNotExist() {
        CreateTicketRequest request = new CreateTicketRequest("Internet down", "No connection",
                "Alex", "alex@example.com", 99L, Priority.HIGH);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.createTicket(request));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void findByIdShouldReturnTicket() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        when(mapper.toResponse(ticket)).thenReturn(response);

        assertEquals(response, ticketService.findById(10L));
    }

    @Test
    void findByIdShouldThrowWhenMissing() {
        when(ticketRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ticketService.findById(404L));
    }

    @Test
    void findByReportNumberShouldReturnTicket() {
        when(ticketRepository.findByReportNumber("TKT-12345678")).thenReturn(Optional.of(ticket));
        when(mapper.toResponse(ticket)).thenReturn(response);
        assertEquals(response, ticketService.findByReportNumber("TKT-12345678"));
    }

    @Test
    void findByReportNumberShouldThrowWhenMissing() {
        when(ticketRepository.findByReportNumber("TKT-MISSING")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> ticketService.findByReportNumber("TKT-MISSING"));
    }

    @Test
    void findAllShouldMapAllTickets() {
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));
        when(mapper.toResponse(ticket)).thenReturn(response);
        assertEquals(List.of(response), ticketService.findAll());
    }

    @Test
    void updateTicketShouldUpdateExistingTicket() {
        UpdateTicketRequest request = new UpdateTicketRequest("Updated title", "Updated description",
                "Alex", "alex@example.com", 1L, Priority.CRITICAL, TicketStatus.IN_PROGRESS);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(ticketRepository.save(ticket)).thenReturn(ticket);
        when(mapper.toResponse(ticket)).thenReturn(response);

        TicketResponse result = ticketService.updateTicket(10L, request);

        assertEquals(response, result);
        verify(mapper).updateEntity(ticket, request, category);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void updateTicketShouldThrowWhenTicketDoesNotExist() {
        UpdateTicketRequest request = new UpdateTicketRequest("Updated", "Description",
                "Alex", "alex@example.com", 1L, Priority.HIGH, TicketStatus.OPEN);
        when(ticketRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.updateTicket(404L, request));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void updateTicketShouldThrowWhenCategoryDoesNotExist() {
        UpdateTicketRequest request = new UpdateTicketRequest("Updated", "Description",
                "Alex", "alex@example.com", 99L, Priority.HIGH, TicketStatus.OPEN);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> ticketService.updateTicket(10L, request));
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void deleteTicketShouldDeleteExistingTicket() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(ticket));
        ticketService.deleteTicket(10L);
        verify(ticketRepository).deleteById(10L);
    }

    @Test
    void deleteTicketShouldThrowWhenMissing() {
        when(ticketRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ticketService.deleteTicket(404L));
        verify(ticketRepository, never()).deleteById(anyLong());
    }

    @Test
    void searchShouldApplyPaginationAndMapResults() {
        Tickets second = new Tickets(11L, "TKT-22222222", "Printer issue", "Printer offline",
                "Sam", "sam@example.com", category, Priority.LOW, TicketStatus.OPEN,
                Instant.parse("2026-01-02T00:00:00Z"));
        when(ticketRepository.findAll()).thenReturn(List.of(ticket, second));
        when(mapper.toResponse(ticket)).thenReturn(response);

        TicketPageResponse result = ticketService.searchTIcket(
                new TicketSearchRequest(null, null, null, null, "title", "ASC", 0, 1));

        assertEquals(2, result.totalElements());
        assertEquals(2, result.totalPages());
        assertEquals(1, result.items().size());
        assertEquals("Internet down", result.items().get(0).title());
        assertTrue(result.hasNext());
        assertFalse(result.hasPrevious());
    }

    @Test
    void searchShouldRejectNegativePage() {
        assertThrows(IllegalArgumentException.class, () -> ticketService.searchTIcket(
                new TicketSearchRequest(null, null, null, null, null, null, -1, 10)));
    }

    @Test
    void searchShouldRejectInvalidPageSize() {
        assertThrows(IllegalArgumentException.class, () -> ticketService.searchTIcket(
                new TicketSearchRequest(null, null, null, null, null, null, 0, 101)));
    }

    @Test
    void searchShouldRejectUnsupportedSortField() {
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));
        assertThrows(IllegalArgumentException.class, () -> ticketService.searchTIcket(
                new TicketSearchRequest(null, null, null, null, "unknown", "ASC", 0, 10)));
    }

    @Test
    void searchShouldRejectInvalidDirection() {
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));
        assertThrows(IllegalArgumentException.class, () -> ticketService.searchTIcket(
                new TicketSearchRequest(null, null, null, null, "title", "SIDEWAYS", 0, 10)));
    }

    @Test
    void exportShouldPassFilteredTicketsToCsvExporter() {
        when(ticketRepository.findAll()).thenReturn(List.of(ticket));
        when(csvExporter.export(List.of(ticket))).thenReturn("ID,Title\n10,Internet down\n");

        String csv = ticketService.exportTickets(
                new TicketSearchRequest(null, null, null, null, null, null, 0, 10));

        assertTrue(csv.contains("Internet down"));
        verify(csvExporter).export(List.of(ticket));
    }
}
