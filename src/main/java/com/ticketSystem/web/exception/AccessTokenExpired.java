package com.ticketSystem.web.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AccessTokenExpired extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Access token expired.",
        Set.of(
            "The JWT expiration timestamp has been reached."
        ),
        Set.of(
            "Authenticate again to obtain a new access token."
        )
    );

    public AccessTokenExpired()
    {
        super(
            "The access token has expired. Please authenticate again.",
            DEFINITION
        );
    }
}
