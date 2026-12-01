package com.ticketSystem.application.usecase.user.create.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public class AdminAlreadyExists extends AppException
{
    public AdminAlreadyExists()
    {
        super(new ExceptionDefinition(
            "Admin user already exists.",
            String.format("An admin user already exists in the system."),
            Set.of("The system can only have one admin user.", "The system may have been compromised."),
            Set.of("Contact the system administrator.", "Recover the account associated with the admin user.")
        ));
    }
}
