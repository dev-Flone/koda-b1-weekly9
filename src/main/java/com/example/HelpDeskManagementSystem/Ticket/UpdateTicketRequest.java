package com.example.HelpDeskManagementSystem.Ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(

                @NotBlank @Size(max = 120) String title,

                @NotBlank @Size(max = 2000) String description,

                @NotBlank @Size(max = 100) String reporterName,

                @NotBlank @Email String reporterEmail,

                @NotNull @Positive Long categoryId,

                @NotNull Priority priority,

                @NotNull TicketStatus status

) {

}
