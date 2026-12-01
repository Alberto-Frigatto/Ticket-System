package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotAssignClosedTicket extends AppException
{
    public CannotAssignClosedTicket()
    {
        super(new ExceptionDefinition(
            "Cannot assign a closed ticket.",
            "The ticket is closed and cannot be assigned to a technician.",
            Set.of("The ticket may have been closed previously.", "The ticket status does not allow technician assignment."),
            Set.of("Verify the ticket status before assigning a technician.", "Ensure the ticket is open before attempting to assign it.")
        ));
    }
}
