package com.ticketSystem.infra.config;

import java.time.Clock;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategyResolver;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CancelTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.CloseTicketStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.strategy.ResolveTicketStrategy;

@Configuration
public class TicketInactivationConfig
{
    @Bean
    public CloseTicketStrategy closeTicketStrategy(Clock clock)
    {
        return new CloseTicketStrategy(clock);
    }

    @Bean
    public CancelTicketStrategy cancelTicketStrategy(Clock clock)
    {
        return new CancelTicketStrategy(clock);
    }

    @Bean
    public ResolveTicketStrategy resolveTicketStrategy(Clock clock)
    {
        return new ResolveTicketStrategy(clock);
    }

    @Bean
    public TicketInactivationStrategyResolver ticketInactivationStrategyResolver(
        List<TicketInactivationStrategy> strategies
    ) {
        return new TicketInactivationStrategyResolver(strategies);
    }
}
