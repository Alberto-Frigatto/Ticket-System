package com.ticketSystem.web.shared.exception.handler;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.web.shared.exception.HttpMethodNotAllowed;
import com.ticketSystem.web.shared.exception.InternalServerError;
import com.ticketSystem.web.shared.exception.InvalidRequestBody;
import com.ticketSystem.web.shared.exception.InvalidRequestData;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public final class GlobalExceptionHandler
{
    private final ExceptionResponseBuilder responseBuilder;

    public GlobalExceptionHandler(ExceptionResponseBuilder responseBuilder)
    {
        this.responseBuilder = responseBuilder;
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleHttpMethodNotSupportedException(
        HttpServletRequest request,
        HttpRequestMethodNotSupportedException exception
    ) {
        return responseBuilder.fromAppException(new HttpMethodNotAllowed(request.getMethod()), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadableException(
        HttpServletRequest request,
        HttpMessageNotReadableException exception
    ) {
        return responseBuilder.fromAppException(new InvalidRequestBody(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(
        HttpServletRequest request,
        MethodArgumentNotValidException exception
    ) {
        Map<String, ?> errors = Map.of(
            "errors", exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.groupingBy(
                error -> error.getField(),
                Collectors.mapping(
                    error -> error.getDefaultMessage(),
                    Collectors.toList()
                )
            ))
        );

        return responseBuilder.fromAppException(new InvalidRequestData(errors), request);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ProblemDetail> handleAppException(
        HttpServletRequest request,
        AppException exception
    ) {
        return responseBuilder.fromAppException(exception, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGenericException(
        HttpServletRequest request,
        Exception exception
    ) {
        return responseBuilder.fromAppException(new InternalServerError(), request);
    }
}
