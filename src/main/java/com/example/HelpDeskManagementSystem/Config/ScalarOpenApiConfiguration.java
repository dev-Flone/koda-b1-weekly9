
package com.example.HelpDeskManagementSystem.Config;

import java.util.Set;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScalarOpenApiConfiguration {

    @Bean
    public OpenApiCustomizer optionalEnumParametersDisabledByDefault() {

        return openApi -> {
            var ticketSearch = openApi.getPaths().get("/api/tickets");
            if (ticketSearch == null || ticketSearch.getGet() == null) {
                return;
            }

            var operation = ticketSearch.getGet();
            if (operation.getParameters() == null) {
                return;
            }

            operation.getParameters().stream()
                    .filter(parameter -> "query".equals(parameter.getIn()))
                    .filter(parameter -> Set.of("priority", "status")
                            .contains(parameter.getName()))
                    .forEach(parameter -> {
                        if (parameter.getSchema() != null) {
                            parameter.getSchema().setEnum(null);
                        }
                        if ("priority".equals(parameter.getName())) {
                            parameter.setDescription(
                                    "Optional filter. Valid values: LOW, MEDIUM, HIGH, CRITICAL.");
                        } else {
                            parameter.setDescription(
                                    "Optional filter. Valid values: OPEN, IN_PROGRESS, RESOLVED, CLOSED.");
                        }
                    });
        };
    }
}
