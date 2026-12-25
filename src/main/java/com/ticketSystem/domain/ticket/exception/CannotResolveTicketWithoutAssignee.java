package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class CannotResolveTicketWithoutAssignee extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Cannot resolve a ticket without an assignee.",
        Set.of(
            "The ticket may not have been assigned yet.",
            "The assignee may have been removed previously."
        ),
        Set.of(
            "Assign a technician to the ticket before resolving it.",
            "Verify the ticket assignment before attempting to resolve it."
        )
    );

    public CannotResolveTicketWithoutAssignee()
    {
        super(
            "The ticket cannot be resolved because it has no assigned technician.",
            DEFINITION
        );
    }
}
