package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class TicketIsNotAssignedToAnyone extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Ticket is not assigned to anyone.",
        Set.of(
            "The ticket may not have been assigned yet.",
            "The assignee may have been removed previously."
        ),
        Set.of(
            "Verify the ticket assignment before attempting this operation.",
            "Assign a technician to the ticket before proceeding."
        )
    );

    public TicketIsNotAssignedToAnyone()
    {
        super(
            "The ticket does not have an assigned technician.",
            DEFINITION
        );
    }
}
