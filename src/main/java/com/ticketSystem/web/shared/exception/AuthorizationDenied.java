package com.ticketSystem.web.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AuthorizationDenied extends AppException
{
    public AuthorizationDenied()
    {
        super(new ExceptionDefinition(
            "Authorization denied.",
            "You do not have permission to perform this operation.",
            Set.of(
                "The authenticated user does not have the required permissions.",
                "The requested resource may be restricted to specific roles."
            ),
            Set.of(
                "Ensure you have the required permissions.",
                "Contact an administrator if you believe this is incorrect."
            )
        ));
    }
}
