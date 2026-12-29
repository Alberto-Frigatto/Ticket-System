package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class TicketAlreadyInactive extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Ticket already closed.",
        Set.of(
            "The ticket may have been closed previously.",
            "The ticket status may have been changed by another user."
        ),
        Set.of(
            "Verify the ticket status before attempting to modify it."
        )
    );

    public TicketAlreadyInactive()
    {
        super(
            "The ticket is already closed and cannot be modified.",
            DEFINITION
        );
    }
}
