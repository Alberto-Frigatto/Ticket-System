package com.ticketSystem.web.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.ticketSystem.web.exception.response.AppExceptionMap;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;

import tools.jackson.databind.ObjectMapper;

class ProblemDetailsResponseBuilderTest
{
    static final Instant FIXED_INSTANT = Instant.parse("2026-11-29T15:00:00Z");

    static final String CONTEXT_PATH = "/api";

    Clock clock;
    ObjectMapper objectMapper;
    ProblemDetailsResponseBuilder responseBuilder;
    MockHttpServletRequest request;

    @BeforeEach
    void setUp()
    {
        clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        objectMapper = mock(ObjectMapper.class);

        responseBuilder = new ProblemDetailsResponseBuilder(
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

        assertThat(problem).isNotNull();

        assertThat(response.getStatusCode())
            .isEqualTo(AppExceptionMap.getHttpStatus(exception));

        assertThat(problem.getTitle())
            .isEqualTo("Resource not found.");

        assertThat(problem.getDetail())
            .isEqualTo("The resource 'Ticket' with ID '123' was not found.");

        assertThat(problem.getType().getPath())
            .isEqualTo(CONTEXT_PATH + "/errors/" + AppExceptionMap.getType(exception));

        assertThat(problem.getProperties())
            .containsEntry("timestamp", FIXED_INSTANT.toString())
            .doesNotContainKey("extensions");
    }

    @Test
    void should_IncludeExtensions_When_ExceptionHasExtensions()
    {
        class TestException extends AppException
        {
            public TestException()
            {
                super(
                    "description",
                    new ExceptionDefinition(
                        "title",
                        Set.of("cause"),
                        Set.of("solution")
                    ),
                    Map.of("key", "value")
                );
            }
        }

        TestException exception = new TestException();

        ResponseEntity<ProblemDetail> response =
            responseBuilder.fromAppException(exception, request);

        ProblemDetail problem = response.getBody();

        assertThat(problem).isNotNull();

        assertThat(problem.getProperties())
            .containsEntry("extensions", exception.getExtensions());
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

        assertThat(problem).isNotNull();

        assertThat(problem.getProperties())
            .doesNotContainKey("extensions");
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

        assertThat(response.getStatus())
            .isEqualTo(AppExceptionMap.getHttpStatus(exception).value());

        assertThat(response.getContentType())
            .isEqualTo(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

        verify(objectMapper).writeValue(
            any(OutputStream.class),
            any(ProblemDetail.class)
        );
    }
}
