package com.example.HelpDeskManagementSystem.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    Tickets save(Tickets ticket);

    Optional<Tickets> findById(Long id);

    Optional<Tickets> findByReportNumber(String reportNumber);

    List<Tickets> findAll();

    boolean existsByReportNumber(String reportNumber);

    void deleteById(Long id);

}
