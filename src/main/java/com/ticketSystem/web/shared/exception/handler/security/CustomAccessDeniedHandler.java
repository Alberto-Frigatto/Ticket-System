package com.ticketSystem.web.shared.exception.handler.security;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.ticketSystem.web.shared.exception.AuthorizationDenied;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public final class CustomAccessDeniedHandler implements AccessDeniedHandler
{
    private final ExceptionResponseBuilder responseBuilder;

    public CustomAccessDeniedHandler(ExceptionResponseBuilder responseBuilder)
    {
        this.responseBuilder = responseBuilder;
    }

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException exception
    ) throws IOException, ServletException
    {
        responseBuilder.writeResponse(
            new AuthorizationDenied(),
            request,
            response
        );
    }
}
