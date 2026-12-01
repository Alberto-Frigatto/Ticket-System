package com.ticketSystem.web.shared.exception.security;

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

import com.ticketSystem.web.shared.exception.AccessTokenExpired;
import com.ticketSystem.web.shared.exception.AuthenticationRequired;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;
import com.ticketSystem.web.shared.exception.handler.security.CustomAuthenticationEntryPoint;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class CustomAuthenticationEntryPointTest
{
    @Mock
    private ExceptionResponseBuilder responseBuilder;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private CustomAuthenticationEntryPoint entryPoint;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        this.entryPoint = new CustomAuthenticationEntryPoint(this.responseBuilder);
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

        this.entryPoint.commence(this.request, this.response, exception);

        verify(this.responseBuilder).writeResponse(
            any(AccessTokenExpired.class),
            same(this.request),
            same(this.response)
        );

        verifyNoMoreInteractions(this.responseBuilder);
    }

    @Test
    void should_WriteAccessTokenExpiredResponse_When_TokenExpirationIsNested() throws Exception
    {
        JwtValidationException jwtException = new JwtValidationException(
            "Jwt expired at 2026-11-28T10:00:00Z",
            List.of(new OAuth2Error("invalid_token"))
        );

        AuthenticationException exception = new BadCredentialsException(
            "Authentication failed.",
            jwtException
        );

        this.entryPoint.commence(this.request, this.response, exception);

        verify(this.responseBuilder).writeResponse(
            any(AccessTokenExpired.class),
            same(this.request),
            same(this.response)
        );

        verifyNoMoreInteractions(this.responseBuilder);
    }

    @Test
    void should_WriteAuthenticationRequiredResponse_When_TokenIsNotExpired() throws Exception
    {
        AuthenticationException exception = new BadCredentialsException(
            "Invalid credentials."
        );

        this.entryPoint.commence(this.request, this.response, exception);

        verify(this.responseBuilder).writeResponse(
            any(AuthenticationRequired.class),
            same(this.request),
            same(this.response)
        );

        verifyNoMoreInteractions(this.responseBuilder);
    }

    @Test
    void should_WriteAuthenticationRequiredResponse_When_JwtValidationFailsForAnotherReason() throws Exception
    {
        JwtValidationException jwtException = new JwtValidationException(
            "Jwt expired at 2026-11-28T10:00:00Z",
            List.of(new OAuth2Error("invalid_token"))
        );

        AuthenticationException exception = new BadCredentialsException(
            "Authentication failed.",
            jwtException
        );

        this.entryPoint.commence(this.request, this.response, exception);

        verify(this.responseBuilder).writeResponse(
            any(AccessTokenExpired.class),
            same(this.request),
            same(this.response)
        );

        verifyNoMoreInteractions(this.responseBuilder);
    }
}
