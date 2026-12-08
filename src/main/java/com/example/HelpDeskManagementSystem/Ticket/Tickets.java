package com.example.HelpDeskManagementSystem.Ticket;

import java.time.LocalDateTime;

import com.example.HelpDeskManagementSystem.Category.Category;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tickets {

        Long id;
        String reportNumber;
        String Title;
        String Description;
        String reporterName;
        String reporterEmail;
        Category category;
        Priority Priority;
        TicketStatus status;
        LocalDateTime createdAt;

}
