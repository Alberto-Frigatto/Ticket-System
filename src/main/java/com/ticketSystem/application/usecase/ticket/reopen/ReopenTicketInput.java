package com.ticketSystem.application.usecase.ticket.reopen;

import com.ticketSystem.domain.user.User;

public record ReopenTicketInput(
    String ticketId,
    User authenticatedUser
) {

}
