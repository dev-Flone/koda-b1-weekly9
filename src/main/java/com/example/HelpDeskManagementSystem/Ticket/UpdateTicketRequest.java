package com.example.HelpDeskManagementSystem.Ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(

        @NotBlank(message = "Title is required") @Size(max = 120, message = "Maximum characters is 120") String title,

        @NotBlank(message = "Description is required") @Size(max = 2000) String description,

        @NotBlank(message = "Reporter Name cannot be empty") @Size(max = 100) String reporterName,

        @NotBlank(message = "Reporter Email cannot be empty") @Email(message = "Invalid format") String reporterEmail,

        @NotNull(message = "Category Id is required") @Positive(message = "Category ID must be positive") Long categoryId,

        @NotNull(message = "Priority is required") Priority priority,

        @NotNull(message = "Status is required") TicketStatus status

) {

}
