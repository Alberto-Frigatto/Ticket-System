package com.ticketSystem.shared.exception.core;

import java.util.Map;
import java.util.Set;

public abstract class AppException extends RuntimeException
{
    private final String title;
    private final String detail;
    private final Set<String> causes;
    private final Set<String> solutions;
    private Map<String, ?> extensions;

    public AppException(ExceptionDefinition definition)
    {
        super(definition.detail());

        this.title = definition.title();
        this.detail = definition.detail();
        this.causes = definition.causes();
        this.solutions = definition.solutions();
        this.extensions = Map.of();
    }

    public AppException(ExceptionDefinition definition, Map<String, ?> extensions)
    {
        super(definition.detail());

        this.title = definition.title();
        this.detail = definition.detail();
        this.causes = definition.causes();
        this.solutions = definition.solutions();
        this.extensions = Map.copyOf(extensions);
    }

    public String getTitle()
    {
        return title;
    }

    public String getDetail()
    {
        return detail;
    }

    public Set<String> getCauses()
    {
        return causes;
    }

    public Set<String> getSolutions()
    {
        return solutions;
    }

    public Map<String, ?> getExtensions()
    {
        return extensions;
    }
}
