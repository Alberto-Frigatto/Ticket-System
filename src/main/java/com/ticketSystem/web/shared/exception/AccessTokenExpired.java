package com.ticketSystem.web.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AccessTokenExpired extends AppException
{
    public AccessTokenExpired()
    {
        super(
            new ExceptionDefinition(
                "Access token expired.",
                "The access token has expired. Please authenticate again.",
                Set.of(
                    "The JWT expiration timestamp has been reached."
                ),
                Set.of(
                    "Authenticate again to obtain a new access token."
                )
            )
        );
    }
}
