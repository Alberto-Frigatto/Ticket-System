package com.ticketSystem.web.ticket.response;

import java.time.LocalDateTime;
import java.util.List;

import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.web.user.response.UserResponse;

public record TicketResponse(
    String id,
    UserResponse requester,
    Category category,
    LocalDateTime createdAt,
    List<CommentResponse> comments,
    String title,
    String description,
    Status status,
    Priority priority,
    UserResponse assignee,
    LocalDateTime closedAt,
    LocalDateTime deadline
) {
    public static TicketResponse fromEntity(Ticket ticket)
    {
        return new TicketResponse(
            ticket.getId(),
            UserResponse.fromEntity(ticket.getRequester()),
            ticket.getCategory(),
            ticket.getCreatedAt(),
            ticket.getComments().stream().map(CommentResponse::fromEntity).toList(),
            ticket.getTitle(),
            ticket.getDescription(),
            ticket.getStatus(),
            ticket.getPriority(),
            ticket.getAssignee() != null ? UserResponse.fromEntity(ticket.getAssignee()) : null,
            ticket.getClosedAt(),
            ticket.getDeadline()
        );
    }
}
