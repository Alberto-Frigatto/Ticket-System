package com.ticketSystem.application.usecase.ticket.inactivate.strategy;

import java.time.Clock;

import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotCancelTicket;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;

public final class CancelTicketStrategy implements TicketInactivationStrategy
{
    private final Clock clock;

    public CancelTicketStrategy(Clock clock)
    {
        this.clock = clock;
    }

    @Override
    public Status getTargetStatus()
    {
        return Status.CANCELED;
    }

    @Override
    public void ensureAuthorized(User user)
    {
        Role role = user.getRole();

        if (role != Role.ADMIN && role != Role.REQUESTER)
            throw new UserCannotCancelTicket(user.getId());
    }

    @Override
    public void inactivate(Ticket ticket)
    {
        ticket.cancel(this.clock);
    }
}
