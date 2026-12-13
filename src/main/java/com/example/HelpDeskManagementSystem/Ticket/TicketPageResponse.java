package com.example.HelpDeskManagementSystem.Ticket;

import java.util.List;

public record TicketPageResponse(

        List<TicketResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious) {

}
