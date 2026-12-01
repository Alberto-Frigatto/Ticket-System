package com.ticketSystem.web.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AuthenticationRequired extends AppException
{
    public AuthenticationRequired()
    {
        super(new ExceptionDefinition(
            "Authentication required.",
            "Authentication is required to access this resource.",
            Set.of(
                "The request does not contain an authentication token.",
                "The provided authentication token may be invalid or expired."
            ),
            Set.of(
                "Provide a valid authentication token.",
                "Authenticate again if your token has expired."
            )
        ));
    }
}
