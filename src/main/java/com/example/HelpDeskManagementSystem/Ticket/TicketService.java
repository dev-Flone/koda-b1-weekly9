package com.example.HelpDeskManagementSystem.Ticket;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Category.CategoryRepository;
import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Mapper.TicketMapper;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    TicketMapper mapper;

    public TicketService(
            TicketRepository ticketRepository,
            CategoryRepository categoryRepository,
            TicketMapper mapper) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    // Create
    public TicketResponse createTicket(CreateTicketRequest request) {

        Category category = findCategory(request.categoryId());

        Tickets ticket = mapper.toEntity(request, category);

        ticket.setReportNumber(generateReportNumber());
        ticket.setCreatedAt(LocalDateTime.now());

        Tickets saveTicket = ticketRepository.save(ticket);

        return mapper.toResponse(saveTicket);

    }

    // Find By Id
    public TicketResponse findById(Long id) {

        Tickets ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        return mapper.toResponse(ticket);

    }

    // Find By Report Number
    public TicketResponse findByReportNumber(String reportNumber) {

        Tickets ticket = ticketRepository.findReportNumber(reportNumber).orElseThrow(
                () -> new ResourceNotFoundException("Ticket not found with report number " + reportNumber));

        return mapper.toResponse(ticket);

    }

    // Find All
    public List<TicketResponse> findAll() {
        return ticketRepository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // Update
    public TicketResponse updateTicket(Long id, UpdateTicketRequest request) {

        Tickets ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        Category category = findCategory(request.categoryId());

        mapper.updateEntity(ticket, request, category);

        Tickets updatedTicket = ticketRepository.save(ticket);

        return mapper.toResponse(updatedTicket);

    }

    // Delete
    public void deleteTicket(Long id) {

        ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with ID: " + id));

        ticketRepository.deleteById(id);

    }

    // Helper Method
    private Category findCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

    }

    private String generateReportNumber() {

        String reportNumber;

        do {
            reportNumber = "TKT-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase();

        } while (ticketRepository.existsyReportNumber(reportNumber));

        return reportNumber;

    }
}
