package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class OpenTicketCannotHaveClosedAt extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Open ticket cannot have a closed timestamp.",
        Set.of(
            "The ticket may have been reopened without clearing its closed timestamp.",
            "The ticket data may be inconsistent."
        ),
        Set.of(
            "Ensure the closed timestamp is cleared when reopening a ticket.",
            "Verify the ticket data integrity."
        )
    );

    public OpenTicketCannotHaveClosedAt()
    {
        super(
            "The ticket is open but has a closed timestamp.",
            DEFINITION
        );
    }
}
