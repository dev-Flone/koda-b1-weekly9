package com.example.HelpDeskManagementSystem.Ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(

        @NotBlank(message = "Title is required") @Size(max = 120, message = "Maximum characters is 120") String title,

        @NotBlank(message = "Description is required") @Size(max = 2000) String description,

        @NotBlank(message = "Resporter name cannot be empty") @Size(max = 100) String reporterName,

        @NotBlank(message = "Reporter email cannot be empty") @Email(message = "Invalid format") @Size(max = 254, message = "Maximun characters is 245") String reporterEmail,

        @NotNull(message = "Category Id is required") @Positive(message = "Category ID must be positive") Long categoryId,

        @NotNull(message = "Priority is Required") Priority priority

) {
}
