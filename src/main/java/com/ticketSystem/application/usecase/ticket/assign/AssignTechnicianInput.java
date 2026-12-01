package com.ticketSystem.application.usecase.ticket.assign;

import com.ticketSystem.domain.user.User;

public record AssignTechnicianInput(
    String ticketId,
    User authenticatedUser
) {

}
