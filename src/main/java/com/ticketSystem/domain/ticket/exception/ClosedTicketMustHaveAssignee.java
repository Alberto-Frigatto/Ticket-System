package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class ClosedTicketMustHaveAssignee extends AppException
{
    public ClosedTicketMustHaveAssignee()
    {
        super(new ExceptionDefinition(
            "Closed ticket must have an assignee.",
            "The ticket is closed but does not have an assigned technician.",
            Set.of("The ticket may have been closed without assigning a technician.", "The ticket data may be inconsistent."),
            Set.of("Ensure a technician is assigned before closing the ticket.", "Verify the ticket data integrity.")
        ));
    }
}
