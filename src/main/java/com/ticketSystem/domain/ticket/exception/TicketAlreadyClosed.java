package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class TicketAlreadyClosed extends AppException
{
    public TicketAlreadyClosed()
    {
        super(new ExceptionDefinition(
            "Ticket already closed.",
            "The ticket is already closed and cannot be modified.",
            Set.of("The ticket may have been closed previously.", "The ticket status may have been changed by another user."),
            Set.of("Verify the ticket status before attempting to modify it.")
        ));
    }
}
