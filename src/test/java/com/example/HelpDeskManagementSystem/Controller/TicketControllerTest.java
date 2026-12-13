package com.example.HelpDeskManagementSystem.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.example.HelpDeskManagementSystem.Category.CategoryResponse;
import com.example.HelpDeskManagementSystem.Exceptions.GlobalExceptionHandling;
import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Ticket.CreateTicketRequest;
import com.example.HelpDeskManagementSystem.Ticket.Priority;
import com.example.HelpDeskManagementSystem.Ticket.TicketController;
import com.example.HelpDeskManagementSystem.Ticket.TicketPageResponse;
import com.example.HelpDeskManagementSystem.Ticket.TicketResponse;
import com.example.HelpDeskManagementSystem.Ticket.TicketSearchRequest;
import com.example.HelpDeskManagementSystem.Ticket.TicketService;
import com.example.HelpDeskManagementSystem.Ticket.TicketStatus;
import com.example.HelpDeskManagementSystem.Ticket.UpdateTicketRequest;

@ExtendWith(MockitoExtension.class)
class TicketControllerTest {
    @Mock
    TicketService service;
    private MockMvc mockMvc;
    private TicketResponse response;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new TicketController(service))
                .setControllerAdvice(new GlobalExceptionHandling())
                .setValidator(validator)
                .build();

        response = new TicketResponse(1L, "TKT-12345678", "Internet down", "No connection",
                "Alex", "alex@example.com", new CategoryResponse(1L, "NETWORK", "Network"),
                Priority.HIGH, TicketStatus.OPEN, Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void createShouldReturn201() throws Exception {
        when(service.createTicket(any(CreateTicketRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Internet down","description":"No connection","reporterName":"Alex",
                         "reporterEmail":"alex@example.com","categoryId":1,"priority":"HIGH"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.reportNumber").value("TKT-12345678"));
    }

    @Test
    void createShouldReturn400ForInvalidBody() throws Exception {
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"","description":"","reporterName":"","reporterEmail":"invalid",
                         "categoryId":0,"priority":null}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"));
        verify(service, never()).createTicket(any());
    }

    @Test
    void createShouldReturn400ForUnsupportedEnumValue() throws Exception {
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Internet down","description":"No connection","reporterName":"Alex",
                         "reporterEmail":"alex@example.com","categoryId":1,"priority":"URGENT"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Request"));
        verify(service, never()).createTicket(any());
    }

    @Test
    void findByIdShouldReturn200() throws Exception {
        when(service.findById(1L)).thenReturn(response);
        mockMvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Internet down"));
    }

    @Test
    void findByIdShouldReturn404WhenMissing() throws Exception {
        when(service.findById(404L)).thenThrow(new ResourceNotFoundException("Ticket not found"));
        mockMvc.perform(get("/api/tickets/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void findByReportNumberShouldReturn200() throws Exception {
        when(service.findByReportNumber("TKT-12345678")).thenReturn(response);
        mockMvc.perform(get("/api/tickets/report/TKT-12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportNumber").value("TKT-12345678"));
    }

    @Test
    void updateShouldReturn200() throws Exception {
        when(service.updateTicket(eq(1L), any(UpdateTicketRequest.class))).thenReturn(response);
        mockMvc.perform(put("/api/tickets/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Internet down","description":"No connection","reporterName":"Alex",
                         "reporterEmail":"alex@example.com","categoryId":1,"priority":"HIGH","status":"OPEN"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isNoContent());
        verify(service).deleteTicket(1L);
    }

    @Test
    void searchShouldReturnPage() throws Exception {
        TicketPageResponse page = new TicketPageResponse(List.of(response), 0, 10, 1, 1, false, false);
        when(service.searchTIcket(any(TicketSearchRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/tickets").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].reportNumber").value("TKT-12345678"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void exportShouldReturnCsvAttachment() throws Exception {
        when(service.exportTickets(any(TicketSearchRequest.class))).thenReturn("ID,Title\\n1,Internet down\\n");
        mockMvc.perform(get("/api/tickets/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"tickets.csv"))
                .andExpect(content().contentType("text/csv;charset=UTF-8"));
    }
}
