package com.example.HelpDeskManagementSystem.Ticket;

import java.time.Instant;

import com.example.HelpDeskManagementSystem.Category.Category;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tickets {

        private Long id;
        private String reportNumber;
        private String title;
        private String description;
        private String reporterName;
        private String reporterEmail;
        private Category category;
        private Priority priority;
        private TicketStatus status;
        private Instant createdAt;

}
