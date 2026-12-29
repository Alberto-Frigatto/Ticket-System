package com.ticketSystem.web.error;

import java.util.Set;

import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public record ExceptionDefinitionResponse(
    String title,
    Set<String> causes,
    Set<String> solutions
) {
    public static ExceptionDefinitionResponse fromExceptionDefinition(ExceptionDefinition definition)
    {
        return new ExceptionDefinitionResponse(
            definition.title(),
            definition.causes(),
            definition.solutions()
        );
    }
}
