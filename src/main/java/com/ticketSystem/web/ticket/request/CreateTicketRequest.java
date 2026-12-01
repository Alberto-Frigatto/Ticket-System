package com.ticketSystem.web.ticket.request;

import com.ticketSystem.application.usecase.ticket.create.CreateTicketInput;
import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.user.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
    @NotBlank
    @Size(max = 100)
    String title,

    @NotBlank
    @Size(max = 1000)
    String description,

    @NotNull
    Priority priority,

    @NotNull
    Category category
) {
    public CreateTicketInput toInput(User authenticatedRequester)
    {
        return new CreateTicketInput(
            this.title,
            this.description,
            this.priority,
            authenticatedRequester,
            this.category
        );
    }
}
