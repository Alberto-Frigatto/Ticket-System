package com.ticketSystem.web.shared.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import com.ticketSystem.web.exception.handler.GlobalExceptionHandler;
import com.ticketSystem.web.exception.response.ProblemDetailsResponseBuilder;

import tools.jackson.databind.ObjectMapper;

class GlobalExceptionHandlerTest
{
    MockHttpServletRequest request;
    GlobalExceptionHandler handler;

    @BeforeEach
    void setUp()
    {
        ProblemDetailsResponseBuilder responseBuilder = new ProblemDetailsResponseBuilder(
            Clock.systemUTC(),
            mock(ObjectMapper.class)
        );

        handler = new GlobalExceptionHandler(responseBuilder);
        request = new MockHttpServletRequest();
        request.setMethod("PATCH");
        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);
        request.setRequestURI("/tickets/123");
        request.setServletPath("/tickets/123");
    }

    @Test
    void should_ReturnMethodNotAllowed_When_RequestMethodIsNotSupported() throws Exception
    {
        ResponseEntity<ProblemDetail> response = handler.handleHttpMethodNotSupportedException(
            request,
            new HttpRequestMethodNotSupportedException("PATCH")
        );

        assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);

        ProblemDetail problem = response.getBody();

        assertThat(problem).isNotNull();

        assertThat(problem.getTitle())
            .isEqualTo("Method not allowed.");

        assertThat(problem.getDetail())
            .isEqualTo("HTTP method 'PATCH' is not supported for this resource.");
    }
}
