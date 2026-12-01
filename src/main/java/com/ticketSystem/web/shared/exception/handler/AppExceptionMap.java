package com.ticketSystem.web.shared.exception.handler;

import java.util.Map;

import org.springframework.http.HttpStatus;

import com.ticketSystem.application.usecase.auth.login.exception.InvalidCredentials;
import com.ticketSystem.application.usecase.user.create.exception.AdminAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.EmailAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.UnauthorizedUserCreation;
import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.web.shared.exception.AccessTokenExpired;
import com.ticketSystem.web.shared.exception.AuthenticationRequired;
import com.ticketSystem.web.shared.exception.AuthorizationDenied;
import com.ticketSystem.web.shared.exception.HttpMethodNotAllowed;
import com.ticketSystem.web.shared.exception.InternalServerError;
import com.ticketSystem.web.shared.exception.InvalidRequestBody;
import com.ticketSystem.web.shared.exception.InvalidRequestData;

public final class AppExceptionMap
{
    private static final Map<Class<? extends AppException>, HttpStatus> exceptionMap = Map.ofEntries(
        Map.entry(InvalidCredentials.class, HttpStatus.UNAUTHORIZED),
        Map.entry(ResourceNotFound.class, HttpStatus.NOT_FOUND),
        Map.entry(AdminAlreadyExists.class, HttpStatus.CONFLICT),
        Map.entry(EmailAlreadyExists.class, HttpStatus.CONFLICT),
        Map.entry(UnauthorizedUserCreation.class, HttpStatus.FORBIDDEN),
        Map.entry(InvalidRequestBody.class, HttpStatus.BAD_REQUEST),
        Map.entry(InvalidRequestData.class, HttpStatus.BAD_REQUEST),
        Map.entry(InternalServerError.class, HttpStatus.INTERNAL_SERVER_ERROR),
        Map.entry(AuthorizationDenied.class, HttpStatus.FORBIDDEN),
        Map.entry(AccessTokenExpired.class, HttpStatus.UNAUTHORIZED),
        Map.entry(AuthenticationRequired.class, HttpStatus.UNAUTHORIZED),
        Map.entry(HttpMethodNotAllowed.class, HttpStatus.METHOD_NOT_ALLOWED)
    );

    public static HttpStatus getHttpStatus(AppException exception)
    {
        return exceptionMap.getOrDefault(exception.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static String getType(AppException exception)
    {
        return toKebabCase(exception.getClass().getSimpleName());
    }

    private static String toKebabCase(String exceptionName)
    {
        return exceptionName
            .replaceAll("([a-z0-9])([A-Z])", "$1-$2")
            .toLowerCase();
    }
}
