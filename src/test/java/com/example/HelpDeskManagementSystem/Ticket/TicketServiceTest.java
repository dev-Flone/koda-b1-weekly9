package com.example.HelpDeskManagementSystem.Ticket;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.HelpDeskManagementSystem.Category.CategoryRepository;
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

    @BeforeEach
    void setUp() {
        // Persiapan sebelum SETIAP test
    }

    @Test
    void shouldInitializeService() {
        assertNotNull(ticketService);
    }
}
