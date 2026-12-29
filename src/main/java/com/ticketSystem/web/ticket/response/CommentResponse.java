package com.ticketSystem.web.ticket.response;

import java.time.LocalDateTime;

import com.ticketSystem.domain.ticket.Comment;
import com.ticketSystem.web.user.response.UserResponse;

public record CommentResponse(
    String id,
    UserResponse author,
    String content,
    LocalDateTime createdAt
) {
    public static CommentResponse fromEntity(Comment comment)
    {
        return new CommentResponse(
            comment.getId(),
            UserResponse.fromEntity(comment.getAuthor()),
            comment.getContent(),
            comment.getCreatedAt()
        );
    }
}
