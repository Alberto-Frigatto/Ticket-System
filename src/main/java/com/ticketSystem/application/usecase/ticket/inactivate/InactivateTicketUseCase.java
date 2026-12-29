package com.ticketSystem.application.usecase.ticket.inactivate;


import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.core.UseCase;
import com.ticketSystem.application.usecase.ticket.access.TicketAccessStrategy;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.shared.exception.ResourceNotFound;

public final class InactivateTicketUseCase implements UseCase<InactivateTicketInput, Ticket>
{
    private final TicketRepository ticketRepository;
    private final TicketInactivationStrategyResolver strategyResolver;

    public InactivateTicketUseCase(
        TicketRepository ticketRepository,
        TicketInactivationStrategyResolver strategyResolver
    ) {
        this.ticketRepository = ticketRepository;
        this.strategyResolver = strategyResolver;
    }

    @Override
    public Ticket execute(InactivateTicketInput input)
    {
        Ticket ticket = this.findTicket(input.ticketId(), input.authenticatedUser());

        TicketInactivationStrategy strategy = this.strategyResolver.resolve(input.status());

        strategy.ensureAuthorized(input.authenticatedUser());
        strategy.inactivate(ticket);

        this.ticketRepository.save(ticket);

        return ticket;
    }

    private Ticket findTicket(String ticketId, User authenticatedUser)
    {
        return this.ticketRepository.findById(ticketId)
            .filter(TicketAccessStrategy.getStrategy(authenticatedUser))
            .orElseThrow(() -> new ResourceNotFound("Ticket", ticketId));
    }
}
