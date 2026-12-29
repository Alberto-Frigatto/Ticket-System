package com.ticketSystem.application.usecase.user.create.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class UnauthorizedUserCreation extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Unauthorized user creation attempt.",
        Set.of(
            "The requester user may not have the necessary permissions.",
            "The requester user may not exist in the system."
        ),
        Set.of(
            "Contact the system administrator.",
            "Ensure that the requester user has the necessary permissions to create a new user."
        )
    );

    public UnauthorizedUserCreation()
    {
        super(
            "The requester user is not authorized to create a new user.",
            DEFINITION
        );
    }
}
