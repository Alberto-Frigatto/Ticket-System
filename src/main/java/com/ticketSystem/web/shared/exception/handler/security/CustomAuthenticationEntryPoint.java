package com.ticketSystem.web.shared.exception.handler.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.ticketSystem.web.shared.exception.AccessTokenExpired;
import com.ticketSystem.web.shared.exception.AuthenticationRequired;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public final class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    private final ExceptionResponseBuilder responseBuilder;

    public CustomAuthenticationEntryPoint(ExceptionResponseBuilder responseBuilder)
    {
        this.responseBuilder = responseBuilder;
    }

    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException
    {
        if (isExpiredToken(exception))
        {
            responseBuilder.writeResponse(
                new AccessTokenExpired(),
                request,
                response
            );
            return;
        }

        responseBuilder.writeResponse(
            new AuthenticationRequired(),
            request,
            response
        );
    }

    private boolean isExpiredToken(Throwable exception)
    {
        Throwable cause = exception;

        while (cause != null)
        {
            if (cause instanceof JwtValidationException validationException)
            {
                return validationException.getMessage().contains("Jwt expired at ");
            }

            cause = cause.getCause();
        }

        return false;
    }
}
