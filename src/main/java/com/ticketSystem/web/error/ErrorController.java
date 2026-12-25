package com.ticketSystem.web.error;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketSystem.shared.exception.core.ExceptionDefinition;
import com.ticketSystem.web.exception.response.AppExceptionMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("errors")
public final class ErrorController
{
    @GetMapping("/{type}")
    public ResponseEntity<ExceptionDefinitionResponse> getExceptionDefinition(@PathVariable String type)
    {
        ExceptionDefinition definition = AppExceptionMap.getDefinition(type);

        return ResponseEntity.ok(
            ExceptionDefinitionResponse.fromExceptionDefinition(definition)
        );
    }
}
