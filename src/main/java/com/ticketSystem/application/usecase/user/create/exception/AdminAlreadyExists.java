package com.ticketSystem.application.usecase.user.create.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class AdminAlreadyExists extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Admin user already exists.",
        Set.of(
            "The system can only have one admin user.",
            "The system may have been compromised."
        ),
        Set.of(
            "Contact the system administrator.",
            "Recover the account associated with the admin user."
        )
    );

    public AdminAlreadyExists()
    {
        super(
            "An admin user already exists in the system.",
            DEFINITION
        );
    }
}
