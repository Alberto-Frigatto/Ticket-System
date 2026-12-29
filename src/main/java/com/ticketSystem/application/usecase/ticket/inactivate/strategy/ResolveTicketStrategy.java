package com.ticketSystem.application.usecase.ticket.inactivate.strategy;

import java.time.Clock;

import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotResolveTicket;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;

public final class ResolveTicketStrategy implements TicketInactivationStrategy
{
    private final Clock clock;

    public ResolveTicketStrategy(Clock clock)
    {
        this.clock = clock;
    }

    @Override
    public Status getTargetStatus()
    {
        return Status.RESOLVED;
    }

    @Override
    public void ensureAuthorized(User user)
    {
        Role role = user.getRole();

        if (role != Role.ADMIN && role != Role.TECHNICIAN)
            throw new UserCannotResolveTicket(user.getId());
    }

    @Override
    public void inactivate(Ticket ticket)
    {
        ticket.resolve(this.clock);
    }
}
