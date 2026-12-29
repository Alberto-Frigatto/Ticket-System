package com.ticketSystem.web.shared.response.problem;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCancelTicket;
import com.ticketSystem.domain.ticket.exception.CannotAssignInactiveTicket;
import com.ticketSystem.domain.ticket.exception.ClosedAtCannotBeBeforeCreatedAt;
import com.ticketSystem.domain.ticket.exception.TicketAlreadyInactive;
import com.ticketSystem.domain.ticket.exception.TicketCannotBeReopen;
import com.ticketSystem.shared.exception.ResourceNotFound;
import com.ticketSystem.web.exception.InvalidRequestData;
import com.ticketSystem.web.exception.response.AppExceptionMap;

class AppExceptionMapTest
{
    @Test
    void should_MapResourceAndRequestExceptionsToAppropriateStatuses()
    {
        assertThat(AppExceptionMap.getHttpStatus(new ResourceNotFound("Ticket", "ticket-123")))
            .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(AppExceptionMap.getHttpStatus(new InvalidRequestData(Map.of())))
            .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(AppExceptionMap.getHttpStatus(new ClosedAtCannotBeBeforeCreatedAt()))
            .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void should_MapTicketStateConflictsToConflict()
    {
        assertThat(AppExceptionMap.getHttpStatus(new CannotAssignInactiveTicket()))
            .isEqualTo(HttpStatus.CONFLICT);
        assertThat(AppExceptionMap.getHttpStatus(new TicketAlreadyInactive()))
            .isEqualTo(HttpStatus.CONFLICT);
        assertThat(AppExceptionMap.getHttpStatus(new TicketCannotBeReopen()))
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void should_MapTicketAuthorizationExceptionsToForbidden()
    {
        assertThat(AppExceptionMap.getHttpStatus(new UserCannotCancelTicket("user-123")))
            .isEqualTo(HttpStatus.FORBIDDEN);
    }
}
