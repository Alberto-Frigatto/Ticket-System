package com.ticketSystem.web.ticket.response;

import java.time.LocalDateTime;

import com.ticketSystem.domain.ticket.Comment;
import com.ticketSystem.domain.user.User;

public record CommentResponse(
    String id,
    User author,
    String content,
    LocalDateTime createdAt
) {
    public static CommentResponse fromEntity(Comment comment)
    {
        return new CommentResponse(
            comment.getId(),
            comment.getAuthor(),
            comment.getContent(),
            comment.getCreatedAt()
        );
    }
}
