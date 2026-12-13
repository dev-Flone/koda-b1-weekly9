package com.example.HelpDeskManagementSystem.Ticket;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService service;

    // Create
    @PostMapping()
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request) {

        TicketResponse response = service.createTicket(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    // Changed with using pagination
    // // Find All
    // @GetMapping()
    // public ResponseEntity<List<TicketResponse>> findAll() {

    // return ResponseEntity.ok(service.findAll());

    // }

    // Find By ID
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> findById(@PathVariable Long id) {

        return ResponseEntity.ok(service.findById(id));

    }

    // Find by ReportNumber
    @GetMapping("/report/{reportNumber}")
    public ResponseEntity<TicketResponse> findByReportNumber(@PathVariable String reportNumber) {

        return ResponseEntity.ok(service.findByReportNumber(reportNumber));

    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> update(@PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {

        return ResponseEntity.ok(service.updateTicket(id, request));

    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.deleteTicket(id);

        return ResponseEntity.noContent().build();

    }

    // Search
    @GetMapping
    public ResponseEntity<TicketPageResponse> searchTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        TicketSearchRequest request = new TicketSearchRequest(

                search,
                categoryId,
                priority,
                status,
                sortBy,
                direction,
                page,
                size);

        return ResponseEntity.ok(service.searchTIcket(request));
    }

    // Export CSV
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {
        TicketSearchRequest request = new TicketSearchRequest(
                search,
                categoryId,
                priority,
                status,
                sortBy,
                direction,
                0,
                100);

        String csv = service.exportTickets(request);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"tickets.csv")
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

}
