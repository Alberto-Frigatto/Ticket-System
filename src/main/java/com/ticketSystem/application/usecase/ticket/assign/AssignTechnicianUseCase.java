package com.ticketSystem.application.usecase.ticket.assign;

import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.core.UseCase;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.shared.exception.ResourceNotFound;

public final class AssignTechnicianUseCase implements UseCase<AssignTechnicianInput, Ticket>
{
    private final TicketRepository ticketRepository;

    public AssignTechnicianUseCase(TicketRepository ticketRepository)
    {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public Ticket execute(AssignTechnicianInput input)
    {
        Ticket ticket = this.findTicket(input.ticketId());

        ticket.assignTo(input.authenticatedUser());

        this.ticketRepository.save(ticket);

        return ticket;
    }

    private Ticket findTicket(String ticketId)
    {
        return this.ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFound("Ticket", ticketId));
    }
}
