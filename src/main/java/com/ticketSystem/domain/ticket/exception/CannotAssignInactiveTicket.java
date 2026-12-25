package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotAssignInactiveTicket extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Cannot assign a closed ticket.",
        Set.of(
            "The ticket may have been closed previously.",
            "The ticket status does not allow technician assignment."
        ),
        Set.of(
            "Verify the ticket status before assigning a technician.",
            "Ensure the ticket is open before attempting to assign it."
        )
    );

    public CannotAssignInactiveTicket()
    {
        super(
            "The ticket is closed and cannot be assigned to a technician.",
            DEFINITION
        );
    }
}
