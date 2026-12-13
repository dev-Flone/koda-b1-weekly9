package com.example.HelpDeskManagementSystem.Mapper;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.example.HelpDeskManagementSystem.Category.Category;
import com.example.HelpDeskManagementSystem.Ticket.CreateTicketRequest;
import com.example.HelpDeskManagementSystem.Ticket.TicketResponse;
import com.example.HelpDeskManagementSystem.Ticket.TicketStatus;
import com.example.HelpDeskManagementSystem.Ticket.Tickets;
import com.example.HelpDeskManagementSystem.Ticket.UpdateTicketRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TicketMapper {

    private final CategoryMapper categoryMapper;

    public Tickets toEntity(CreateTicketRequest request, Category category) {

        Tickets ticket = new Tickets();

        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setReporterName(request.reporterName());
        ticket.setReporterEmail(request.reporterEmail());
        ticket.setCategory(category);
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedAt(Instant.now());

        return ticket;

    }

    public void updateEntity(Tickets ticket, UpdateTicketRequest request, Category category) {

        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setReporterName(request.reporterName());
        ticket.setReporterEmail(request.reporterEmail());
        ticket.setCategory(category);
        ticket.setPriority(request.priority());
        ticket.setStatus(request.status());

    }

    public TicketResponse toResponse(Tickets ticket) {

        return new TicketResponse(
                ticket.getId(),
                ticket.getReportNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getReporterName(),
                ticket.getReporterEmail(),
                categoryMapper.toResponse(ticket.getCategory()),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt());

    }

}
