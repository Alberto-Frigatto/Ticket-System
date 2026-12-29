package com.ticketSystem.application.usecase.ticket.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCancelTicket;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCloseTicket;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotResolveTicket;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CancelTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CloseTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.ResolveTicketStrategy;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;

class TicketInactivationStrategyTest
{
    static final String USER_ID = "user-id";
    static final Clock CLOCK = Clock.fixed(
        Instant.parse("2026-12-10T12:00:00Z"),
        ZoneOffset.UTC
    );

    @Mock User user;
    @Mock Ticket ticket;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
    }

    static Stream<Arguments> targetStatuses()
    {
        return Stream.of(
            Arguments.of(new CancelTicketStrategy(CLOCK), Status.CANCELED),
            Arguments.of(new CloseTicketStrategy(CLOCK), Status.CLOSED),
            Arguments.of(new ResolveTicketStrategy(CLOCK), Status.RESOLVED)
        );
    }

    static Stream<Arguments> authorizedRoles()
    {
        return Stream.of(
            Arguments.of(new CancelTicketStrategy(CLOCK), Role.REQUESTER),
            Arguments.of(new CancelTicketStrategy(CLOCK), Role.ADMIN),
            Arguments.of(new CloseTicketStrategy(CLOCK), Role.TECHNICIAN),
            Arguments.of(new CloseTicketStrategy(CLOCK), Role.ADMIN),
            Arguments.of(new ResolveTicketStrategy(CLOCK), Role.TECHNICIAN),
            Arguments.of(new ResolveTicketStrategy(CLOCK), Role.ADMIN)
        );
    }

    static Stream<Arguments> unauthorizedRoles()
    {
        return Stream.of(
            Arguments.of(
                new CancelTicketStrategy(CLOCK),
                Role.TECHNICIAN,
                UserCannotCancelTicket.class
            ),
            Arguments.of(
                new CloseTicketStrategy(CLOCK),
                Role.REQUESTER,
                UserCannotCloseTicket.class
            ),
            Arguments.of(
                new ResolveTicketStrategy(CLOCK),
                Role.REQUESTER,
                UserCannotResolveTicket.class
            )
        );
    }

    @ParameterizedTest
    @MethodSource("targetStatuses")
    void should_ReturnTargetStatus_When_GetTargetStatus(
        TicketInactivationStrategy strategy,
        Status expectedStatus
    )
    {
        assertThat(strategy.getTargetStatus()).isEqualTo(expectedStatus);
    }

    @ParameterizedTest
    @MethodSource("authorizedRoles")
    void should_AllowAuthorization_When_UserHasAllowedRole(
        TicketInactivationStrategy strategy,
        Role role
    )
    {
        when(user.getRole()).thenReturn(role);

        strategy.ensureAuthorized(user);
    }

    @ParameterizedTest
    @MethodSource("unauthorizedRoles")
    void should_ThrowException_When_UserHasUnauthorizedRole(
        TicketInactivationStrategy strategy,
        Role role,
        Class<? extends RuntimeException> expectedException
    )
    {
        when(user.getRole()).thenReturn(role);
        when(user.getId()).thenReturn(USER_ID);

        assertThatThrownBy(() -> strategy.ensureAuthorized(user))
            .isInstanceOf(expectedException);
    }

    @Test
    void should_CancelTicket_When_Inactivate()
    {
        CancelTicketStrategy strategy = new CancelTicketStrategy(CLOCK);

        strategy.inactivate(ticket);

        verify(ticket).cancel(CLOCK);
    }

    @Test
    void should_CloseTicket_When_Inactivate()
    {
        CloseTicketStrategy strategy = new CloseTicketStrategy(CLOCK);

        strategy.inactivate(ticket);

        verify(ticket).close(CLOCK);
    }

    @Test
    void should_ResolveTicket_When_Inactivate()
    {
        ResolveTicketStrategy strategy = new ResolveTicketStrategy(CLOCK);

        strategy.inactivate(ticket);

        verify(ticket).resolve(CLOCK);
    }
}
