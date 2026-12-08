package com.example.HelpDeskManagementSystem.Ticket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryTicketRepository implements TicketRepository {

    private final Map<Long, Tickets> tickets = new HashMap<>();

    private Long nextId = 1L;

    @Override
    public Tickets save(Tickets ticket) {
        if (ticket.getId() == null) {
            ticket.setId(nextId++);
        }

        tickets.put(ticket.getId(), ticket);

        return ticket;
    }

    @Override
    public Optional<Tickets> findById(Long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public Optional<Tickets> findReportNumber(String reportNumber) {
        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getReportNumber().equals(reportNumber))
                .findFirst();
    }

    @Override
    public List<Tickets> findAll() {
        return new ArrayList<>(tickets.values());
    }

    @Override
    public boolean existsyReportNumber(String reportNumber) {
        return tickets.values()
                .stream()
                .anyMatch(ticket -> ticket.getReportNumber().equals(reportNumber));
    }

    @Override
    public void deleteById(Long id) {
        tickets.remove(id);
    }

}
