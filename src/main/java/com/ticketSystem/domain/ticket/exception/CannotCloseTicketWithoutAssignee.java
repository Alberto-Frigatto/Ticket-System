package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotCloseTicketWithoutAssignee extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Cannot close a ticket without an assignee.",
        Set.of(
            "The ticket may not have been assigned yet.",
            "The assignee may have been removed previously."
        ),
        Set.of(
            "Assign a technician to the ticket before closing it.",
            "Verify the ticket assignment before attempting to close it."
        )
    );

    public CannotCloseTicketWithoutAssignee()
    {
        super(
            "The ticket cannot be closed because it has no assigned technician.",
            DEFINITION
        );
    }
}
