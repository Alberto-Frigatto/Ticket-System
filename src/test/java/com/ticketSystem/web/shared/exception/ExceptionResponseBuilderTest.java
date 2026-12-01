package com.ticketSystem.web.shared.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.OutputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.http.ResponseEntity;

import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;
import com.ticketSystem.web.shared.exception.handler.AppExceptionMap;
import com.ticketSystem.web.shared.exception.handler.ExceptionResponseBuilder;

import tools.jackson.databind.ObjectMapper;

class ExceptionResponseBuilderTest
{
    static final Instant FIXED_INSTANT = Instant.parse("2026-11-29T15:00:00Z");

    static final String CONTEXT_PATH = "/api";

    Clock clock;
    ObjectMapper objectMapper;
    ExceptionResponseBuilder responseBuilder;
    MockHttpServletRequest request;

    @BeforeEach
    void setUp()
    {
        clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        objectMapper = mock(ObjectMapper.class);

        responseBuilder = new ExceptionResponseBuilder(
            clock,
            objectMapper
        );

        request = new MockHttpServletRequest();
        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setContextPath(CONTEXT_PATH);
        request.setRequestURI("/api/tickets/123");
        request.setServletPath("/tickets/123");
    }

    @Test
    void should_BuildProblemDetail_When_AppExceptionIsProvided()
    {
        ResourceNotFound exception = new ResourceNotFound("Ticket", "123");

        ResponseEntity<ProblemDetail> response =
            responseBuilder.fromAppException(exception, request);

        ProblemDetail problem = response.getBody();

        assertNotNull(problem);

        assertEquals(
            AppExceptionMap.getHttpStatus(exception),
            response.getStatusCode()
        );

        assertEquals("Resource not found.", problem.getTitle());
        assertEquals("The resource 'Ticket' with ID '123' was not found.", problem.getDetail());

        assertEquals(
            CONTEXT_PATH + "/errors/" + AppExceptionMap.getType(exception),
            problem.getType().getPath()
        );

        assertEquals(
            FIXED_INSTANT.toString(),
            problem.getProperties().get("timestamp")
        );

        assertNull(problem.getProperties().get("extensions"));
    }

    @Test
    void should_IncludeExtensions_When_ExceptionHasExtensions()
    {
        class TestException extends AppException
        {
            public TestException()
            {
                super(
                    new ExceptionDefinition(
                        "title",
                        "description",
                        Set.of("cause"),
                        Set.of("solution")
                    ),
                    Map.of("key", "value")
                );
            }
        }

        TestException exception = new TestException();

        ResponseEntity<ProblemDetail> response = responseBuilder.fromAppException(exception, request);

        ProblemDetail problem = response.getBody();

        assertNotNull(problem);

        assertEquals(
            exception.getExtensions(),
            problem.getProperties().get("extensions")
        );
    }

    @Test
    void should_NotIncludeExtensions_When_ExceptionHasEmptyExtensions()
    {
        ResourceNotFound exception = mock(ResourceNotFound.class);

        when(exception.getTitle())
            .thenReturn("Resource not found");

        when(exception.getMessage())
            .thenReturn("Ticket was not found.");

        when(exception.getExtensions())
            .thenReturn(Map.of());

        ResponseEntity<ProblemDetail> response =
            responseBuilder.fromAppException(exception, request);

        ProblemDetail problem = response.getBody();

        assertNotNull(problem);

        assertNull(problem.getProperties().get("extensions"));
    }

    @Test
    void should_WriteResponse_When_AppExceptionIsProvided() throws Exception
    {
        ResourceNotFound exception = new ResourceNotFound("Ticket", "123");

        MockHttpServletResponse response = new MockHttpServletResponse();

        responseBuilder.writeResponse(
            exception,
            request,
            response
        );

        assertEquals(
            AppExceptionMap.getHttpStatus(exception).value(),
            response.getStatus()
        );

        assertEquals(
            MediaType.APPLICATION_PROBLEM_JSON_VALUE,
            response.getContentType()
        );

        verify(objectMapper).writeValue(
            any(OutputStream.class),
            any(ProblemDetail.class)
        );
    }
}
