package com.ticketSystem.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class ResourceNotFound extends AppException
{
    public static final ExceptionDefinition DEFINITION = new ExceptionDefinition(
        "Resource not found.",
        Set.of("The resource may not exist.", "The resource ID may be incorrect."),
        Set.of("Verify the resource name and ID.", "Ensure the resource exists in the system.")
    );

    public ResourceNotFound(String resourceType, String resourceId)
    {
        super(
            String.format("The resource '%s' with ID '%s' was not found.", resourceType, resourceId),
            DEFINITION
        );
    }
}
