package com.ticketSystem.web.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AuthenticationRequired extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Authentication required.",
        Set.of(
            "The request does not contain an authentication token.",
            "The provided authentication token may be invalid or expired."
        ),
        Set.of(
            "Provide a valid authentication token.",
            "Authenticate again if your token has expired."
        )
    );

    public AuthenticationRequired()
    {
        super(
            "Authentication is required to access this resource.",
            DEFINITION
        );
    }
}
