package com.ticketSystem.application.usecase.ticket.inactivate.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class UserCannotCancelTicket extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "User cannot cancel ticket.",
        Set.of(
            "The user may not be the requester of the ticket.",
            "The user may not have the required permissions."
        ),
        Set.of(
            "Ensure the user is the requester of the ticket.",
            "Contact an administrator if you believe this restriction is incorrect."
        )
    );

    public UserCannotCancelTicket(String userId)
    {
        super(
            String.format("User %s cannot cancel ticket.", userId),
            DEFINITION
        );
    }
}
