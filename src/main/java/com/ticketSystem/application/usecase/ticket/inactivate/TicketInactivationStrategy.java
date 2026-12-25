package com.ticketSystem.application.usecase.ticket.inactivate;

import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;

public interface TicketInactivationStrategy
{
    Status getTargetStatus();
    void ensureAuthorized(User user);
    void inactivate(Ticket ticket);
}
