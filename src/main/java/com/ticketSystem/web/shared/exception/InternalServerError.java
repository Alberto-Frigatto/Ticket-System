package com.ticketSystem.web.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class InternalServerError extends AppException
{
    public InternalServerError()
    {
        super(new ExceptionDefinition(
            "Internal server error.",
            "An unexpected error occurred while processing the request.",
            Set.of(
                "An unexpected application error occurred.",
                "The server encountered an unexpected condition."
            ),
            Set.of(
                "Try again later.",
                "Contact support if the problem persists."
            )
        ));
    }
}
