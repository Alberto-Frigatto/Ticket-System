package com.ticketSystem.application.usecase.ticket.reopen;

import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.core.UseCase;
import com.ticketSystem.application.usecase.ticket.access.TicketAccessStrategy;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.shared.exception.ResourceNotFound;

public class ReopenTicketUseCase implements UseCase<ReopenTicketInput, Ticket>
{
    private final TicketRepository ticketRepository;

    public ReopenTicketUseCase(TicketRepository ticketRepository)
    {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public Ticket execute(ReopenTicketInput input)
    {
        Ticket ticket = this.findTicket(input.ticketId(), input.authenticatedUser());

        ticket.reopen();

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
