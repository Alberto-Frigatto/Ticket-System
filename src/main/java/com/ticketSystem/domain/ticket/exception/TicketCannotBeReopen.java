package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class TicketCannotBeReopen extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Ticket cannot be reopened.",
        Set.of(
            "Ensure the ticket is closed before attempting to reopen it."
        ),
        Set.of(
            "Check the ticket's status before calling the reopen method."
        )
    );

    public TicketCannotBeReopen()
    {
        super(
            "The ticket is not in a state that allows it to be reopened.",
            DEFINITION
        );
    }
}
