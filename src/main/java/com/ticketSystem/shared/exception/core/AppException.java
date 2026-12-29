package com.ticketSystem.shared.exception.core;

import java.util.Map;
import java.util.Set;

public abstract class AppException extends RuntimeException
{
    private final String detail;
    private final ExceptionDefinition definition;
    private Map<String, ?> extensions;

    public AppException(String detail, ExceptionDefinition definition)
    {
        super(detail);

        this.detail = detail;
        this.definition = definition;
        this.extensions = Map.of();
    }

    public AppException(String detail, ExceptionDefinition definition, Map<String, ?> extensions)
    {
        super(detail);

        this.detail = detail;
        this.definition = definition;
        this.extensions = Map.copyOf(extensions);
    }

    public String getTitle()
    {
        return definition.title();
    }

    public String getDetail()
    {
        return this.detail;
    }

    public Set<String> getCauses()
    {
        return definition.causes();
    }

    public Set<String> getSolutions()
    {
        return definition.solutions();
    }

    public Map<String, ?> getExtensions()
    {
        return extensions;
    }
}
