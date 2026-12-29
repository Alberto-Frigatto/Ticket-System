package com.ticketSystem.web.exception.handler;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.ticketSystem.web.exception.AccessTokenExpired;
import com.ticketSystem.web.exception.AuthenticationRequired;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public final class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    private final ProblemDetailsResponseBuilder responseBuilder;

    public CustomAuthenticationEntryPoint(ProblemDetailsResponseBuilder responseBuilder)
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
                if (containsExpiredMessage(validationException.getMessage()))
                {
                    return true;
                }

                for (var error : validationException.getErrors())
                {
                    if (containsExpiredMessage(error.getDescription()))
                    {
                        return true;
                    }
                }
            }

            cause = cause.getCause();
        }

        return false;
    }

    private boolean containsExpiredMessage(String message)
    {
        return message != null
            && message.contains("Jwt expired at ");
    }
}
