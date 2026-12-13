package com.example.HelpDeskManagementSystem.Ticket;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

    // Find All
    @GetMapping()
    public ResponseEntity<List<TicketResponse>> findAll() {

        return ResponseEntity.ok(service.findAll());

    }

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

}
