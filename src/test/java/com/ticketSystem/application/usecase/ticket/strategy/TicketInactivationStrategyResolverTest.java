package com.ticketSystem.application.usecase.ticket.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategyResolver;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CancelTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CloseTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.ResolveTicketStrategy;
import com.ticketSystem.domain.ticket.Status;

class TicketInactivationStrategyResolverTest
{
    Clock clock;

    TicketInactivationStrategy cancelStrategy;
    TicketInactivationStrategy closeStrategy;
    TicketInactivationStrategy resolveStrategy;

    TicketInactivationStrategyResolver resolver;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        clock = Clock.fixed(
            Instant.parse("2026-09-17T21:00:00Z"),
            ZoneOffset.UTC
        );

        cancelStrategy = new CancelTicketStrategy(clock);
        closeStrategy = new CloseTicketStrategy(clock);
        resolveStrategy = new ResolveTicketStrategy(clock);

        resolver = new TicketInactivationStrategyResolver(
            List.of(cancelStrategy, closeStrategy, resolveStrategy)
        );
    }

    @Test
    void should_ReturnCancelStrategy_When_StatusIsCanceled()
    {
        TicketInactivationStrategy result = resolver.resolve(Status.CANCELED);

        assertThat(result).isSameAs(cancelStrategy);
    }

    @Test
    void should_ReturnCloseStrategy_When_StatusIsClosed()
    {
        TicketInactivationStrategy result = resolver.resolve(Status.CLOSED);

        assertThat(result).isSameAs(closeStrategy);
    }

    @Test
    void should_ReturnResolveStrategy_When_StatusIsResolved()
    {
        TicketInactivationStrategy result = resolver.resolve(Status.RESOLVED);

        assertThat(result).isSameAs(resolveStrategy);
    }

    @Test
    void should_ThrowIllegalArgumentException_When_StatusHasNoStrategy()
    {
        assertThatThrownBy(() -> resolver.resolve(Status.OPEN))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void should_ThrowNullPointerException_When_StrategyIsNull()
    {
        assertThatThrownBy(() -> new TicketInactivationStrategyResolver(
            java.util.Arrays.asList(cancelStrategy, null)
        ))
            .isInstanceOf(NullPointerException.class);
    }
}
