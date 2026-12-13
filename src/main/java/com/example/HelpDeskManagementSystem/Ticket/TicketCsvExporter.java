
package com.example.HelpDeskManagementSystem.Ticket;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class TicketCsvExporter {

    public String export(List<Tickets> tickets) {

        StringBuilder csv = new StringBuilder();

        csv.append("ID,Report Number,Title,Description,")
                .append("Reporter Name,Reporter Email,Category,")
                .append("Priority,Status,Created At\n");

        for (Tickets ticket : tickets) {

            csv.append(ticket.getId()).append(",")
                    .append(escape(ticket.getReportNumber())).append(",")
                    .append(escape(ticket.getTitle())).append(",")
                    .append(escape(ticket.getDescription())).append(",")
                    .append(escape(ticket.getReporterName())).append(",")
                    .append(escape(ticket.getReporterEmail())).append(",")
                    .append(escape(
                            ticket.getCategory() == null
                                    ? ""
                                    : ticket.getCategory().getName()))
                    .append(",")
                    .append(escape(
                            ticket.getPriority() == null
                                    ? ""
                                    : ticket.getPriority().name()))
                    .append(",")
                    .append(escape(
                            ticket.getStatus() == null
                                    ? ""
                                    : ticket.getStatus().name()))
                    .append(",")
                    .append(escape(
                            ticket.getCreatedAt() == null
                                    ? ""
                                    : ticket.getCreatedAt().toString()))
                    .append("\n");
        }

        return csv.toString();
    }

    // Helper
    private String escape(String value) {

        if (value == null) {
            return "\"\"";
        }

        String safeValue = value;

        // Prevent CSV Formula Injection
        String trimmed = safeValue.stripLeading();

        if (!trimmed.isEmpty()) {
            char firstChar = trimmed.charAt(0);

            if (firstChar == '='
                    || firstChar == '+'
                    || firstChar == '-'
                    || firstChar == '@') {

                safeValue = "'" + safeValue;
            }
        }

        // Escape double quotes
        safeValue = safeValue.replace("\"", "\"\"");

        // Wrap field with double quotes
        return "\"" + safeValue + "\"";
    }
}
