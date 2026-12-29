package com.ticketSystem.domain.ticket.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class ClosedAtCannotBeBeforeCreatedAt extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Closed timestamp cannot be before creation timestamp.",
        Set.of(
            "The closed timestamp may have been incorrectly assigned.",
            "The ticket timestamps may be inconsistent."
        ),
        Set.of(
            "Ensure the closed timestamp is equal to or later than the creation timestamp.",
            "Verify the ticket timestamps."
        )
    );

    public ClosedAtCannotBeBeforeCreatedAt()
    {
        super(
            "The ticket has a closed timestamp earlier than its creation timestamp.",
            DEFINITION
        );
    }
}
