package com.example.HelpDeskManagementSystem.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    Tickets save(Tickets ticket);

    Optional<Tickets> findById(Long id);

    Optional<Tickets> findReportNumber(String reportNumber);

    List<Tickets> findAll();

    boolean existsyReportNumber(String reportNumber);

    void deleteById(Long id);

}
