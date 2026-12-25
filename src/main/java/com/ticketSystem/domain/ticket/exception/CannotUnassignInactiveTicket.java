package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotUnassignInactiveTicket extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Cannot unassign a closed ticket.",
        Set.of(
            "The ticket may have been closed previously.",
            "The ticket status does not allow assignee removal."
        ),
        Set.of(
            "Verify the ticket status before removing its assignee.",
            "Ensure the ticket is open before attempting to unassign it."
        )
    );

    public CannotUnassignInactiveTicket()
    {
        super(
            "The ticket is closed and cannot have its assignee removed.",
            DEFINITION
        );
    }
}
