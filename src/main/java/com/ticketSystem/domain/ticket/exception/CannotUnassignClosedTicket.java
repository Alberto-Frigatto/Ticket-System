package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotUnassignClosedTicket extends AppException
{
    public CannotUnassignClosedTicket()
    {
        super(new ExceptionDefinition(
            "Cannot unassign a closed ticket.",
            "The ticket is closed and cannot have its assignee removed.",
            Set.of("The ticket may have been closed previously.", "The ticket status does not allow assignee removal."),
            Set.of("Verify the ticket status before removing its assignee.", "Ensure the ticket is open before attempting to unassign it.")
        ));
    }
}
