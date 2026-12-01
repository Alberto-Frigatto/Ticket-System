package com.ticketSystem.web.shared.exception;

import java.util.Set;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;

public final class HttpMethodNotAllowed extends AppException
{
    public HttpMethodNotAllowed(String method)
    {
        super(new ExceptionDefinition(
            "Method not allowed.",
            "HTTP method '%s' is not supported for this resource.".formatted(method),
            Set.of(
                "The requested resource does not support the HTTP method used.",
                "The client may have sent the request using an incorrect HTTP method."
            ),
            Set.of(
                "Use an HTTP method supported by the requested endpoint.",
                "Check the API documentation to identify the allowed HTTP methods."
            )
        ));
    }
}
