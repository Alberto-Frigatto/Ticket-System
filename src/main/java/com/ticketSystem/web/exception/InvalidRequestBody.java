package com.ticketSystem.web.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class InvalidRequestBody extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Invalid request body.",
        Set.of(
            "The request body may be missing.",
            "The request body may be malformed."
        ),
        Set.of(
            "Ensure the request body is present and correctly formatted."
        )
    );

    public InvalidRequestBody()
    {
        super(
            "The request body is not readable or is malformed.",
            DEFINITION
        );
    }
}
