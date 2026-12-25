package com.ticketSystem.application.usecase.ticket.inactivate.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class UserCannotResolveTicket extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "User cannot resolve ticket.",
        Set.of(
            "The user may not have the required permissions."
        ),
        Set.of(
            "Contact an administrator if you believe this restriction is incorrect."
        )
    );

    public UserCannotResolveTicket(String userId)
    {
        super(
            String.format("User %s cannot resolve ticket.", userId),
            DEFINITION
        );
    }
}
