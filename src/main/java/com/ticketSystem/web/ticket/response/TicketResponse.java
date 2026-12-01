package com.ticketSystem.web.ticket.response;

import java.time.LocalDateTime;
import java.util.List;

import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Comment;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;

public record TicketResponse(
    String id,
    User requester,
    Category category,
    LocalDateTime createdAt,
    List<Comment> comments,
    String title,
    String description,
    Status status,
    Priority priority,
    User assignee,
    LocalDateTime closedAt,
    LocalDateTime deadline
) {
    public static TicketResponse fromEntity(Ticket ticket)
    {
        return new TicketResponse(
            ticket.getId(),
            ticket.getRequester(),
            ticket.getCategory(),
            ticket.getCreatedAt(),
            ticket.getComments(),
            ticket.getTitle(),
            ticket.getDescription(),
            ticket.getStatus(),
            ticket.getPriority(),
            ticket.getAssignee(),
            ticket.getClosedAt(),
            ticket.getDeadline()
        );
    }
}
