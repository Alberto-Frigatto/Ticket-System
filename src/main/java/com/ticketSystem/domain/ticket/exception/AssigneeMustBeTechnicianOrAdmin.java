package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AssigneeMustBeTechnicianOrAdmin extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Assignee must be a technician or administrator.",
        Set.of(
            "The assignee may have an unsupported role.",
            "The user's role may have been incorrectly configured."
        ),
        Set.of(
            "Ensure the assignee has the TECHNICIAN or ADMIN role.",
            "Verify the user's role before assigning the ticket."
        )
    );

    public AssigneeMustBeTechnicianOrAdmin(String assigneeId)
    {
        super(
            String.format(
                "The user with ID '%s' cannot be assigned to a ticket because their role is not TECHNICIAN or ADMIN.",
                assigneeId
            ),
            DEFINITION
        );
    }
}
