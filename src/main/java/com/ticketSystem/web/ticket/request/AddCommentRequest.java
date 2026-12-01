package com.ticketSystem.web.ticket.request;

import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentInput;
import com.ticketSystem.domain.user.User;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

public record AddCommentRequest(
    @NotBlank
    @Size(min = 10, max = 1000)
    String content
) {
    public AddCommentInput toInput(String ticketId, User authenticatedUser)
    {
        return new AddCommentInput(ticketId, content, authenticatedUser);
    }
}
