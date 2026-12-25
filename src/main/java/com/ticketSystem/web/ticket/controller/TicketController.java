package com.ticketSystem.web.ticket.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianInput;
import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentUseCase;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.get.GetTicketInput;
import com.ticketSystem.application.usecase.ticket.get.GetTicketUseCase;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketInput;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketInput;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketUseCase;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.infra.security.auth.AuthenticatedUserProvider;
import com.ticketSystem.web.shared.LocationUri;
import com.ticketSystem.web.ticket.request.AddCommentRequest;
import com.ticketSystem.web.ticket.request.CreateTicketRequest;
import com.ticketSystem.web.ticket.response.TicketResponse;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
    private final InactivateTicketUseCase inactivateTicketUseCase;
    private final ReopenTicketUseCase reopenTicketUseCase;

    public TicketController(
        CreateTicketUseCase createTicketUseCase,
        GetTicketUseCase getTicketUseCase,
        AuthenticatedUserProvider authenticatedUserProvider,
        AddCommentUseCase addCommentUseCase,
        AssignTechnicianUseCase assignTechnicianUseCase,
        InactivateTicketUseCase inactivateTicketUseCase,
        ReopenTicketUseCase reopenTicketUseCase
    ) {
        this.createTicketUseCase = createTicketUseCase;
        this.getTicketUseCase = getTicketUseCase;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.addCommentUseCase = addCommentUseCase;
        this.assignTechnicianUseCase = assignTechnicianUseCase;
        this.inactivateTicketUseCase = inactivateTicketUseCase;
        this.reopenTicketUseCase = reopenTicketUseCase;
    }

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.createTicketUseCase.execute(request.toInput(authenticatedUser));

        URI location = LocationUri.fromCurrentRequest("/{id}", ticket.getId());

        return ResponseEntity.created(location).body(TicketResponse.fromEntity(ticket));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(path = "/{id}")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable String id)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.getTicketUseCase.execute(new GetTicketInput(id, authenticatedUser));

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }

    @SecurityRequirement(name = "bearerAuth")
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

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/assignee")
    public ResponseEntity<TicketResponse> assignTechnician(@PathVariable String id)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.assignTechnicianUseCase.execute(
            new AssignTechnicianInput(id, authenticatedUser)
        );

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/reopen")
    public ResponseEntity<TicketResponse> reopenTicket(@PathVariable String id)
    {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.reopenTicketUseCase.execute(
            new ReopenTicketInput(id, authenticatedUser)
        );

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/close")
    public ResponseEntity<TicketResponse> closeTicket(@PathVariable String id)
    {
        return this.inactivateTicket(id, Status.CLOSED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<TicketResponse> cancelTicket(@PathVariable String id)
    {
        return this.inactivateTicket(id, Status.CANCELED);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<TicketResponse> resolveTicket(@PathVariable String id)
    {
        return this.inactivateTicket(id, Status.RESOLVED);
    }

    private ResponseEntity<TicketResponse> inactivateTicket(
        String id,
        Status status
    ) {
        User authenticatedUser = this.authenticatedUserProvider.getAuthenticatedUser();

        Ticket ticket = this.inactivateTicketUseCase.execute(
            new InactivateTicketInput(authenticatedUser, id, status)
        );

        return ResponseEntity.ok(TicketResponse.fromEntity(ticket));
    }
}
