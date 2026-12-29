package com.ticketSystem.application.usecase.ticket;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    @Mock TicketRepository ticketRepository;
    @Mock Ticket ticket;
    @Mock User authenticatedUser;

    AssignTechnicianUseCase useCase;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);

        useCase = new AssignTechnicianUseCase(ticketRepository);
    }

    @Test
    void should_AssignTechnicianAndSaveTicket_When_TicketExists()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            authenticatedUser
        );

        when(ticketRepository.findById(ticketId))
            .thenReturn(Optional.of(ticket));

        Ticket result = useCase.execute(input);

        assertSame(ticket, result);

        verify(ticket).assignTo(authenticatedUser);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void should_ThrowResourceNotFound_When_TicketDoesNotExist()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            authenticatedUser
        );

        when(ticketRepository.findById(ticketId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository).findById(ticketId);
        verifyNoInteractions(ticket, authenticatedUser);
    }

    @Test
    void should_NotSaveTicket_When_TicketDoesNotExist()
    {
        String ticketId = "01M87T4YVXQQ24W444NZHE87PZ";

        AssignTechnicianInput input = new AssignTechnicianInput(
            ticketId,
            authenticatedUser
        );

        when(ticketRepository.findById(ticketId))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository).findById(ticketId);
    }
}
