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
        private String Title;
        private String Description;
        private String reporterName;
        private String reporterEmail;
        private Category category;
        private Priority Priority;
        private TicketStatus status;
        private Instant createdAt;

}
