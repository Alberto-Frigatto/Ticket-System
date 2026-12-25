package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class ClosedTicketMustHaveClosedAt extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Closed ticket must have a closed timestamp.",
        Set.of(
            "The ticket may have been closed without setting its closed timestamp.",
            "The ticket data may be inconsistent."
        ),
        Set.of(
            "Ensure the closed timestamp is assigned when closing a ticket.",
            "Verify the ticket data integrity."
        )
    );

    public ClosedTicketMustHaveClosedAt()
    {
        super(
            "The ticket is closed but does not have a closed timestamp.",
            DEFINITION
        );
    }
}
