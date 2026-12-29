package com.ticketSystem.web.exception;

import java.util.Map;
import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class InternalServerError extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Internal server error.",
        Set.of(
            "An unexpected application error occurred.",
            "The server encountered an unexpected condition."
        ),
        Set.of(
            "Try again later.",
            "Contact support if the problem persists."
        )
    );

    public InternalServerError(String cause)
    {
        super(
            "An unexpected error occurred while processing the request.",
            DEFINITION,
            Map.of("cause", cause)
        );
    }
}
