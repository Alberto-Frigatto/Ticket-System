package com.ticketSystem.web.ticket.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianInput;
import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentUseCase;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.get.GetTicketInput;
import com.ticketSystem.application.usecase.ticket.get.GetTicketUseCase;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.shared.uri.LocationUri;
import com.ticketSystem.web.ticket.request.AddCommentRequest;
import com.ticketSystem.web.ticket.request.CreateTicketRequest;
import com.ticketSystem.web.ticket.response.TicketResponse;

import jakarta.validation.Valid;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping(path = "/tickets")
public final class TicketController
{
    private final CreateTicketUseCase createTicketUseCase;
    private final GetTicketUseCase getTicketUseCase;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final AddCommentUseCase addCommentUseCase;
    private final AssignTechnicianUseCase assignTechnicianUseCase;

    public TicketController(
        CreateTicketUseCase createTicketUseCase,
        GetTicketUseCase getTicketUseCase,
        AuthenticatedUserProvider authenticatedUserProvider,
        AddCommentUseCase addCommentUseCase,
        AssignTechnicianUseCase assignTechnicianUSeCase
    ) {
        this.createTicketUseCase = createTicketUseCase;
        this.getTicketUseCase = getTicketUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.addCommentUseCase = addCommentUseCase;
        this.assignTechnicianUseCase = assignTechnicianUSeCase;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.createTicketUseCase.execute(request.toInput(authenticatedUser));

        URI location = LocationUri.fromCurrentRequest("/{id}", ticket.getId());

        return ResponseEntity.created(location).body(TicketResponse.fromEntity(ticket));
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable String id)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.getTicketUseCase.execute(new GetTicketInput(id, authenticatedUser));

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<TicketResponse> addComment(
        @PathVariable String id,
        @Valid @RequestBody AddCommentRequest request
    ) {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket commentedTicket = this.addCommentUseCase.execute(
            request.toInput(id, authenticatedUser)
        );

        return ResponseEntity.ok(TicketResponse.fromEntity(commentedTicket));
    }

    @PutMapping("/{id}/assignee")
    public ResponseEntity<TicketResponse> assignTechnician(@PathVariable String id)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.assignTechnicianUseCase.execute(
            new AssignTechnicianInput(id, authenticatedUser)
        );

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }
}
