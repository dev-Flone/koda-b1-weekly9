package com.example.HelpDeskManagementSystem.Ticket;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Category.CategoryRepository;
import com.example.HelpDeskManagementSystem.Exceptions.ResourceNotFoundException;
import com.example.HelpDeskManagementSystem.Mapper.TicketMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final TicketCsvExporter csvExporter;
    private final TicketMapper mapper;

    // Create
    public TicketResponse createTicket(CreateTicketRequest request) {

        Category category = findCategory(request.categoryId());

        Tickets ticket = mapper.toEntity(request, category);

        ticket.setReportNumber(generateReportNumber());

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

        Tickets ticket = ticketRepository.findByReportNumber(reportNumber).orElseThrow(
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

    // Pagination, Filter, & Search
    public TicketPageResponse searchTIcket(TicketSearchRequest request) {

        int page = request.page() == null ? 0 : request.page();
        int size = request.size() == null ? 10 : request.size();

        if (page < 0)
            throw new IllegalArgumentException("Page cannot be negatie");

        if (size < 1 || size > 100)
            throw new IllegalArgumentException("Size must be between 1 and 100");

        List<Tickets> filteredTickets = getFilteredAndSortedTickets(request);

        long totalElements = filteredTickets.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        long offset = (long) page * size;

        List<TicketResponse> items = filteredTickets.stream()
                .skip(offset)
                .limit(size)
                .map(mapper::toResponse)
                .toList();

        return new TicketPageResponse(
                items,
                page,
                size,
                totalElements,
                totalPages,
                page + 1 < totalPages,
                page > 0 && page < totalPages);

        // // Search

    }

    // Csv Exporter
    public String exportTickets(TicketSearchRequest request) {

        // Reuse search and filtering logic
        List<Tickets> tickets = getFilteredAndSortedTickets(request);

        log.info("Exporting {} tickets to CSV", tickets.size());

        return csvExporter.export(tickets);
    }

    // Shared Search, Filter, & Sort
    private List<Tickets> getFilteredAndSortedTickets(TicketSearchRequest request) {

        // log.info("Ticket query: search={}, category={}, priority={}, status={},
        // sortBy={}, direction={}",
        // request.search(),
        // request.categoryId(),
        // request.priority(),
        // request.status(),
        // request.sortBy(),
        // request.direction());

        Stream<Tickets> stream = ticketRepository.findAll().stream();

        // Search
        if (request.search() != null && !request.search().isBlank()) {

            String keyword = request.search().toLowerCase(Locale.ROOT);

            stream = stream.filter(ticket -> contains(ticket.getReportNumber(), keyword)
                    || contains(ticket.getTitle(), keyword)
                    || contains(ticket.getReporterName(), keyword)
                    || contains(ticket.getReporterEmail(), keyword));
        }

        // Category Filter
        if (request.categoryId() != null) {

            stream = stream.filter(ticket -> ticket.getCategory() != null
                    && ticket.getCategory().getId().equals(request.categoryId()));
        }

        // Priority Filter
        if (request.priority() != null) {

            stream = stream.filter(ticket -> ticket.getPriority() == request.priority());
        }

        // Status Filter
        if (request.status() != null) {
            stream = stream.filter(ticket -> ticket.getStatus() == request.status());
        }

        // Sorting
        Comparator<Tickets> comparator = getComparator(request.sortBy());

        String direction = request.direction() == null ? "DESC" : request.direction().toUpperCase(Locale.ROOT);

        if (!direction.equals("ASC") && !direction.equals("DESC"))
            throw new IllegalArgumentException("Direction must be ASC or DESC");

        if (direction.equals("DESC")) {
            comparator = comparator.reversed();
        }

        List<Tickets> result = stream.sorted(comparator).toList();

        // log.info("Tickets after search and filtering: {}", result.size());

        return result;
    }

    // Search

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

        } while (ticketRepository.existsByReportNumber(reportNumber));

        return reportNumber;

    }

    private boolean contains(String value, String keyword) {

        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private Comparator<Tickets> getComparator(String sortBy) {

        String field = sortBy == null ? "createdAt" : sortBy;

        return switch (field) {
            case "title" -> Comparator.comparing(
                    Tickets::getTitle,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

            case "priority" -> Comparator.comparing(
                    Tickets::getPriority,
                    Comparator.nullsLast(Comparator.naturalOrder()));

            case "status" -> Comparator.comparing(
                    Tickets::getStatus,
                    Comparator.nullsLast(Comparator.naturalOrder()));

            case "reportNumber" -> Comparator.comparing(
                    Tickets::getReportNumber,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

            case "createdAt" -> Comparator.comparing(
                    Tickets::getCreatedAt,
                    Comparator.nullsLast(Comparator.naturalOrder()));

            default -> throw new IllegalArgumentException("Unsupported sort field " + field);
        };
    }

}
