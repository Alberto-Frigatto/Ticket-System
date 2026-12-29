package com.ticketSystem.application.usecase.ticket.inactivate;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.List;

import com.ticketSystem.domain.ticket.Status;

public final class TicketInactivationStrategyResolver
{
    private final Map<Status, TicketInactivationStrategy> strategies;

    public TicketInactivationStrategyResolver(
        List<TicketInactivationStrategy> strategies
    ) {
        this.strategies = strategies.stream()
            .collect(Collectors.toUnmodifiableMap(
                strategy -> Objects.requireNonNull(strategy).getTargetStatus(),
                Function.identity()
            ));
    }

    public TicketInactivationStrategy resolve(Status status)
    {
        TicketInactivationStrategy strategy = this.strategies.get(status);

        if (strategy == null)
            throw new IllegalArgumentException(
                "No ticket inactivation strategy defined for status: " + status
            );

        return strategy;
    }
}
