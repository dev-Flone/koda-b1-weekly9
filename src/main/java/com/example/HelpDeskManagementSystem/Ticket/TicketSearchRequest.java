package com.example.HelpDeskManagementSystem.Ticket;

public record TicketSearchRequest(

        String search,
        Long categoryId,
        Priority priority,
        TicketStatus status,
        String sortBy,
        String direction,
        Integer page,
        Integer size

) {

}
