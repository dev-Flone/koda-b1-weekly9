package com.example.HelpDeskManagementSystem.Ticket;

import java.time.LocalDateTime;

import com.example.HelpDeskManagementSystem.Category.CategoryResponse;

public record TicketResponse(

        Long id,
        String reportNumber,
        String title,
        String description,
        String reporterName,
        String reporterEmail,
        CategoryResponse category,
        Priority priority,
        TicketStatus status,
        LocalDateTime createdAt

) {

}
