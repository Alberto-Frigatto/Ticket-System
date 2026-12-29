package com.ticketSystem.web.shared.handler.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import com.ticketSystem.web.exception.AccessTokenExpired;
import com.ticketSystem.web.exception.AuthenticationRequired;
import com.ticketSystem.web.exception.handler.CustomAuthenticationEntryPoint;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class CustomAuthenticationEntryPointTest
{
    @Mock ProblemDetailsResponseBuilder responseBuilder;
    @Mock HttpServletRequest request;
    @Mock HttpServletResponse response;

    CustomAuthenticationEntryPoint entryPoint;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        entryPoint = new CustomAuthenticationEntryPoint(responseBuilder);
    }

    @Test
    void should_WriteAccessTokenExpiredResponse_When_TokenIsExpired() throws Exception
    {
        JwtValidationException jwtException = new JwtValidationException(
            "Jwt expired at 2026-11-28T10:00:00Z",
            List.of(new OAuth2Error("invalid_token"))
        );

        AuthenticationException exception = new BadCredentialsException(
            "Authentication failed.",
            jwtException
        );

        entryPoint.commence(request, response, exception);

        verify(responseBuilder).writeResponse(
            any(AccessTokenExpired.class),
            same(request),
            same(response)
        );

        verifyNoMoreInteractions(responseBuilder);
    }

    @Test
    void should_WriteAccessTokenExpiredResponse_When_TokenExpirationIsNested() throws Exception
    {
        JwtValidationException jwtException = new JwtValidationException(
            "Jwt expired at 2026-11-28T10:00:00Z",
            List.of(new OAuth2Error("invalid_token"))
        );

        RuntimeException nestedException = new RuntimeException(
            "Authentication failed.",
            jwtException
        );
        AuthenticationException exception = new BadCredentialsException(
            "Authentication failed.",
            nestedException
        );

        entryPoint.commence(request, response, exception);

        verify(responseBuilder).writeResponse(
            any(AccessTokenExpired.class),
            same(request),
            same(response)
        );

        verifyNoMoreInteractions(responseBuilder);
    }

    @Test
    void should_WriteAuthenticationRequiredResponse_When_TokenIsNotExpired() throws Exception
    {
        AuthenticationException exception = new BadCredentialsException(
            "Invalid credentials."
        );

        entryPoint.commence(request, response, exception);

        verify(responseBuilder).writeResponse(
            any(AuthenticationRequired.class),
            same(request),
            same(response)
        );

        verifyNoMoreInteractions(responseBuilder);
    }

    @Test
    void should_WriteAuthenticationRequiredResponse_When_JwtValidationFailsForAnotherReason() throws Exception
    {
        JwtValidationException jwtException = new JwtValidationException(
            "Jwt used before 2026-11-28T10:00:00Z",
            List.of(new OAuth2Error("invalid_token"))
        );

        AuthenticationException exception = new BadCredentialsException(
            "Authentication failed.",
            jwtException
        );

        entryPoint.commence(request, response, exception);

        verify(responseBuilder).writeResponse(
            any(AuthenticationRequired.class),
            same(request),
            same(response)
        );

        verifyNoMoreInteractions(responseBuilder);
    }
}
