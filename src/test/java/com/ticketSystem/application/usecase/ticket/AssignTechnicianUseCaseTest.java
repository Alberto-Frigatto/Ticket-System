package com.ticketSystem.application.usecase.ticket;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianInput;
import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.shared.exception.ResourceNotFound;

class AssignTechnicianUseCaseTest
{
    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private Ticket ticket;

    @Mock
    private User authenticatedUser;

    private AssignTechnicianUseCase useCase;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        this.useCase = new AssignTechnicianUseCase(this.ticketRepository);
    }

    @Test
    void should_AssignTechnicianAndSaveTicket_When_TicketExists()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            this.authenticatedUser
        );

        when(this.ticketRepository.findById(ticketId))
            .thenReturn(Optional.of(this.ticket));

        Ticket result = this.useCase.execute(input);

        assertSame(this.ticket, result);

        verify(this.ticket).assignTo(this.authenticatedUser);
        verify(this.ticketRepository).save(this.ticket);
    }

    @Test
    void should_ThrowResourceNotFound_When_TicketDoesNotExist()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            this.authenticatedUser
        );

        when(this.ticketRepository.findById(ticketId))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFound.class,
            () -> this.useCase.execute(input)
        );

        verify(this.ticketRepository).findById(ticketId);
        verifyNoInteractions(this.ticket, this.authenticatedUser);
    }

    @Test
    void should_NotSaveTicket_When_TicketDoesNotExist()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            this.authenticatedUser
        );

        when(this.ticketRepository.findById(ticketId))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFound.class,
            () -> this.useCase.execute(input)
        );

        verify(this.ticketRepository).findById(ticketId);
    }
}
