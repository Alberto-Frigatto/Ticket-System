package com.ticketSystem.application.usecase.ticket.inactivate;

import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.user.User;

public record InactivateTicketInput(
    User authenticatedUser,
    String ticketId,
    Status status
) {

}
