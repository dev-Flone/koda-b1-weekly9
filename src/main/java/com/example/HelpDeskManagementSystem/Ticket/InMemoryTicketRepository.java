package com.example.HelpDeskManagementSystem.Ticket;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class InMemoryTicketRepository implements TicketRepository {

    private final ConcurrentNavigableMap<Long, Tickets> tickets = new ConcurrentSkipListMap<>();

    private final AtomicLong lastId = new AtomicLong(tickets.isEmpty() ? 0L : tickets.lastKey());

    @PostConstruct
    public void initialize() {
        log.info("Ticket repository initialized with {} tickets", tickets.size());
    }

    @PreDestroy
    public void shutdown() {
        log.info("Ticket repository shutting down");
    }

    @Override
    public synchronized Tickets save(Tickets ticket) {

        if (ticket.getId() == null) {
            ticket.setId(lastId.incrementAndGet());
        } else {
            lastId.accumulateAndGet(ticket.getId(), Math::max);
        }

        tickets.put(ticket.getId(), ticket);

        return ticket;
    }

    // Find By ID
    @Override
    public Optional<Tickets> findById(Long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    // Find Report Number
    @Override
    public Optional<Tickets> findByReportNumber(String reportNumber) {
        return tickets.values()
                .stream()
                .filter(ticket -> ticket.getReportNumber() != null
                        && ticket.getReportNumber().equalsIgnoreCase(reportNumber))
                .findFirst();
    }

    // Find All
    @Override
    public List<Tickets> findAll() {
        return new ArrayList<>(tickets.values());
    }

    // Exists by Report Number
    @Override
    public boolean existsByReportNumber(String reportNumber) {
        return tickets.values()
                .stream()
                .anyMatch(ticket -> ticket.getReportNumber().equals(reportNumber));
    }

    // Delete By ID
    @Override
    public void deleteById(Long id) {
        tickets.remove(id);
    }

}
