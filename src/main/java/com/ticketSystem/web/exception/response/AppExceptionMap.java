package com.ticketSystem.web.exception.response;

import java.util.Map;

import org.springframework.http.HttpStatus;

import com.ticketSystem.application.usecase.auth.login.exception.InvalidCredentials;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCancelTicket;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCloseTicket;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotResolveTicket;
import com.ticketSystem.application.usecase.user.create.exception.AdminAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.EmailAlreadyExists;
import com.ticketSystem.application.usecase.user.create.exception.UnauthorizedUserCreation;
import com.ticketSystem.domain.ticket.exception.AssigneeMustBeTechnicianOrAdmin;
import com.ticketSystem.domain.ticket.exception.CannotAssignInactiveTicket;
import com.ticketSystem.domain.ticket.exception.CannotCloseTicketWithoutAssignee;
import com.ticketSystem.domain.ticket.exception.CannotResolveTicketWithoutAssignee;
import com.ticketSystem.domain.ticket.exception.CannotUnassignInactiveTicket;
import com.ticketSystem.domain.ticket.exception.ClosedAtCannotBeBeforeCreatedAt;
import com.ticketSystem.domain.ticket.exception.ClosedTicketMustHaveAssignee;
import com.ticketSystem.domain.ticket.exception.ClosedTicketMustHaveClosedAt;
import com.ticketSystem.domain.ticket.exception.OpenTicketCannotHaveClosedAt;
import com.ticketSystem.domain.ticket.exception.TicketAlreadyInactive;
import com.ticketSystem.domain.ticket.exception.TicketCannotBeReopen;
import com.ticketSystem.domain.ticket.exception.TicketIsNotAssignedToAnyone;
import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.shared.exception.core.AppException;
import com.ticketSystem.shared.exception.core.ExceptionDefinition;
import com.ticketSystem.web.exception.AccessTokenExpired;
import com.ticketSystem.web.exception.AuthenticationRequired;
import com.ticketSystem.web.exception.AuthorizationDenied;
import com.ticketSystem.web.exception.HttpMethodNotAllowed;
import com.ticketSystem.web.exception.InternalServerError;
import com.ticketSystem.web.exception.InvalidRequestBody;
import com.ticketSystem.web.exception.InvalidRequestData;

public final class AppExceptionMap
{
    private record ExceptionMetadata(
        HttpStatus status,
        ExceptionDefinition definition
    ){};

    private static final Map<Class<? extends AppException>, ExceptionMetadata> exceptionMap = Map.ofEntries(
        Map.entry(
            InvalidCredentials.class,
            new ExceptionMetadata(HttpStatus.UNAUTHORIZED, InvalidCredentials.DEFINITION)
        ),
        Map.entry(
            ResourceNotFound.class,
            new ExceptionMetadata(HttpStatus.NOT_FOUND, ResourceNotFound.DEFINITION)
        ),
        Map.entry(
            AdminAlreadyExists.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, AdminAlreadyExists.DEFINITION)
        ),
        Map.entry(
            EmailAlreadyExists.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, EmailAlreadyExists.DEFINITION)
        ),
        Map.entry(
            UnauthorizedUserCreation.class,
            new ExceptionMetadata(HttpStatus.FORBIDDEN, UnauthorizedUserCreation.DEFINITION)
        ),
        Map.entry(
            InvalidRequestBody.class,
            new ExceptionMetadata(HttpStatus.BAD_REQUEST, InvalidRequestBody.DEFINITION)
        ),
        Map.entry(
            InvalidRequestData.class,
            new ExceptionMetadata(HttpStatus.BAD_REQUEST, InvalidRequestData.DEFINITION)
        ),
        Map.entry(
            InternalServerError.class,
            new ExceptionMetadata(HttpStatus.INTERNAL_SERVER_ERROR, InternalServerError.DEFINITION)
        ),
        Map.entry(
            AuthorizationDenied.class,
            new ExceptionMetadata(HttpStatus.FORBIDDEN, AuthorizationDenied.DEFINITION)
        ),
        Map.entry(
            AccessTokenExpired.class,
            new ExceptionMetadata(HttpStatus.UNAUTHORIZED, AccessTokenExpired.DEFINITION)
        ),
        Map.entry(
            AuthenticationRequired.class,
            new ExceptionMetadata(HttpStatus.UNAUTHORIZED, AuthenticationRequired.DEFINITION)
        ),
        Map.entry(
            HttpMethodNotAllowed.class,
            new ExceptionMetadata(HttpStatus.METHOD_NOT_ALLOWED, HttpMethodNotAllowed.DEFINITION)
        ),
        Map.entry(
            AssigneeMustBeTechnicianOrAdmin.class,
            new ExceptionMetadata(HttpStatus.UNPROCESSABLE_CONTENT, AssigneeMustBeTechnicianOrAdmin.DEFINITION)
        ),
        Map.entry(
            CannotAssignInactiveTicket.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, CannotAssignInactiveTicket.DEFINITION)
        ),
        Map.entry(
            CannotCloseTicketWithoutAssignee.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, CannotCloseTicketWithoutAssignee.DEFINITION)
        ),
        Map.entry(
            CannotResolveTicketWithoutAssignee.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, CannotResolveTicketWithoutAssignee.DEFINITION)
        ),
        Map.entry(
            CannotUnassignInactiveTicket.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, CannotUnassignInactiveTicket.DEFINITION)
        ),
        Map.entry(
            ClosedAtCannotBeBeforeCreatedAt.class,
            new ExceptionMetadata(HttpStatus.UNPROCESSABLE_CONTENT, ClosedAtCannotBeBeforeCreatedAt.DEFINITION)
        ),
        Map.entry(
            ClosedTicketMustHaveAssignee.class,
            new ExceptionMetadata(HttpStatus.UNPROCESSABLE_CONTENT, ClosedTicketMustHaveAssignee.DEFINITION)
        ),
        Map.entry(
            ClosedTicketMustHaveClosedAt.class,
            new ExceptionMetadata(HttpStatus.UNPROCESSABLE_CONTENT, ClosedTicketMustHaveClosedAt.DEFINITION)
        ),
        Map.entry(
            OpenTicketCannotHaveClosedAt.class,
            new ExceptionMetadata(HttpStatus.UNPROCESSABLE_CONTENT, OpenTicketCannotHaveClosedAt.DEFINITION)
        ),
        Map.entry(
            TicketAlreadyInactive.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, TicketAlreadyInactive.DEFINITION)
        ),
        Map.entry(
            TicketIsNotAssignedToAnyone.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, TicketIsNotAssignedToAnyone.DEFINITION)
        ),
        Map.entry(
            UserCannotCancelTicket.class,
            new ExceptionMetadata(HttpStatus.FORBIDDEN, UserCannotCancelTicket.DEFINITION)
        ),
        Map.entry(
            UserCannotCloseTicket.class,
            new ExceptionMetadata(HttpStatus.FORBIDDEN, UserCannotCloseTicket.DEFINITION)
        ),
        Map.entry(
            UserCannotResolveTicket.class,
            new ExceptionMetadata(HttpStatus.FORBIDDEN, UserCannotResolveTicket.DEFINITION)
        ),
        Map.entry(
            TicketCannotBeReopen.class,
            new ExceptionMetadata(HttpStatus.CONFLICT, TicketCannotBeReopen.DEFINITION)
        )
    );

    public static HttpStatus getHttpStatus(AppException exception)
    {
        ExceptionMetadata metadata = exceptionMap.get(exception.getClass());

        return metadata != null
            ? metadata.status()
            : HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public static ExceptionDefinition getDefinition(String type)
    {
        return exceptionMap.entrySet()
            .stream()
            .filter(entry -> toKebabCase(entry.getKey().getSimpleName()).equals(type))
            .map(entry -> entry.getValue().definition())
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "No exception definition found for type: " + type
            ));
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
