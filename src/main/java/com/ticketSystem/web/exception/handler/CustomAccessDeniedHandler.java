package com.ticketSystem.web.exception.handler;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.ticketSystem.web.exception.AuthorizationDenied;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public final class CustomAccessDeniedHandler implements AccessDeniedHandler
{
    private final ProblemDetailsResponseBuilder responseBuilder;

    public CustomAccessDeniedHandler(ProblemDetailsResponseBuilder responseBuilder)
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
