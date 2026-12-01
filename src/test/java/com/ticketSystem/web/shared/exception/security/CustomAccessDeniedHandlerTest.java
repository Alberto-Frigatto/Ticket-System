package com.ticketSystem.web.shared.exception.security;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.access.AccessDeniedException;

import com.ticketSystem.web.shared.exception.AuthorizationDenied;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;
import com.ticketSystem.web.shared.exception.handler.security.CustomAccessDeniedHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class CustomAccessDeniedHandlerTest
{
    @Mock
    private ExceptionResponseBuilder responseBuilder;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private CustomAccessDeniedHandler handler;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        this.handler = new CustomAccessDeniedHandler(this.responseBuilder);
    }

    @Test
    void should_WriteAuthorizationDeniedResponse_When_AccessIsDenied() throws Exception
    {
        AccessDeniedException exception = new AccessDeniedException("Access denied.");

        this.handler.handle(this.request, this.response, exception);

        verify(this.responseBuilder).writeResponse(
            org.mockito.ArgumentMatchers.any(AuthorizationDenied.class),
            org.mockito.ArgumentMatchers.same(this.request),
            org.mockito.ArgumentMatchers.same(this.response)
        );

        verifyNoMoreInteractions(this.responseBuilder);
    }
}
