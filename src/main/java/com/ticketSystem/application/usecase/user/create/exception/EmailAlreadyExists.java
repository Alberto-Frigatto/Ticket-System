package com.ticketSystem.application.usecase.user.create.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class EmailAlreadyExists extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Email already exists.",
        Set.of(
            "The email may be already registered.",
            "The user may have forgotten their credentials."
        ),
        Set.of(
            "Use a different email address.",
            "Recover the account associated with this email."
        )
    );

    public EmailAlreadyExists(String email)
    {
        super(
            String.format("The email %s is already associated with another user.", email),
            DEFINITION
        );
    }
}
