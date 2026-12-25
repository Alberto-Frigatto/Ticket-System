package com.ticketSystem.web.exception;

import java.util.Map;
import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class InvalidRequestData extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Invalid request data.",
        Set.of(
            "A required field may be missing.",
            "A field may violate its validation constraints.",
            "A field may contain an invalid value."
        ),
        Set.of(
            "Ensure all required fields are provided.",
            "Verify that each field satisfies its validation constraints."
        )
    );

    public InvalidRequestData(Map<String, ?> errors)
    {
        super(
            "One or more request fields contain invalid values.",
            DEFINITION,
            errors
        );
    }
}
