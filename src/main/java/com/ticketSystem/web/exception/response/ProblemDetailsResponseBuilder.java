package com.ticketSystem.web.exception.response;

import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.ticketSystem.shared.exception.core.AppException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public final class ProblemDetailsResponseBuilder
{
    private final Clock clock;
    private final ObjectMapper objectMapper;

    public ProblemDetailsResponseBuilder(Clock clock, ObjectMapper objectMapper)
    {
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    public ResponseEntity<ProblemDetail> fromAppException(
        AppException exception,
        HttpServletRequest request
    ) {
        HttpStatus status = AppExceptionMap.getHttpStatus(exception);
        ProblemDetail problem = ProblemDetail.forStatus(status);

        URI typeUri = ServletUriComponentsBuilder
            .fromContextPath(request)
            .path("/errors/{id}")
            .buildAndExpand(AppExceptionMap.getType(exception))
            .toUri();

        problem.setTitle(exception.getTitle());
        problem.setDetail(exception.getMessage());
        problem.setType(typeUri);
        problem.setProperty("timestamp", Instant.now(this.clock).toString());

        if (exception.getExtensions() != null && !exception.getExtensions().isEmpty())
            problem.setProperty("extensions", exception.getExtensions());

        return ResponseEntity.status(status).body(problem);
    }

    public void writeResponse(
        AppException exception,
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException
    {
        ResponseEntity<ProblemDetail> entity = this.fromAppException(exception, request);

        response.setStatus(entity.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

        this.objectMapper.writeValue(response.getOutputStream(), entity.getBody());
    }
}
