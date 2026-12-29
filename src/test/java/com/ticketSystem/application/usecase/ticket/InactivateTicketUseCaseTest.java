package com.ticketSystem.application.usecase.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketInput;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategy;
import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategyResolver;
import com.ticketSystem.application.usecase.ticket.inactivate.exception.UserCannotResolveTicket;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.shared.exception.ResourceNotFound;

class InactivateTicketUseCaseTest
{
    static final String TICKET_ID = "ticket-id";
    static final String REQUESTER_ID = "requester-id";
    static final String TECHNICIAN_ID = "technician-id";

    @Mock TicketRepository ticketRepository;
    @Mock TicketInactivationStrategyResolver strategyResolver;
    @Mock TicketInactivationStrategy strategy;
    @Mock Ticket ticket;
    @Mock User requester;
    @Mock User technician;

    InactivateTicketUseCase useCase;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
        useCase = new InactivateTicketUseCase(
            ticketRepository,
            strategyResolver
        );
    }

    @Test
    void should_InactivateTicket_When_RequesterOwnsTicket()
    {
        when(requester.getId()).thenReturn(REQUESTER_ID);
        when(requester.getRole()).thenReturn(Role.REQUESTER);
        when(ticket.getRequester()).thenReturn(requester);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));
        when(strategyResolver.resolve(Status.RESOLVED)).thenReturn(strategy);

        InactivateTicketInput input = new InactivateTicketInput(
            requester,
            TICKET_ID,
            Status.RESOLVED
        );

        Ticket result = useCase.execute(input);

        assertThat(result).isSameAs(ticket);

        verify(strategyResolver).resolve(Status.RESOLVED);
        verify(strategy).ensureAuthorized(requester);
        verify(strategy).inactivate(ticket);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void should_InactivateTicket_When_UserIsAdmin()
    {
        User admin = mock(User.class);

        when(admin.getRole()).thenReturn(Role.ADMIN);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));
        when(strategyResolver.resolve(Status.CLOSED)).thenReturn(strategy);

        InactivateTicketInput input = new InactivateTicketInput(
            admin,
            TICKET_ID,
            Status.CLOSED
        );

        Ticket result = useCase.execute(input);

        assertThat(result).isSameAs(ticket);

        verify(strategy).ensureAuthorized(admin);
        verify(strategy).inactivate(ticket);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void should_ThrowResourceNotFound_When_TicketDoesNotExist()
    {
        when(requester.getRole()).thenReturn(Role.REQUESTER);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.empty());

        InactivateTicketInput input = new InactivateTicketInput(
            requester,
            TICKET_ID,
            Status.RESOLVED
        );

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository, never()).save(ticket);
        verifyNoInteractions(strategyResolver);
        verifyNoInteractions(strategy);
    }

    @Test
    void should_ThrowResourceNotFound_When_RequesterDoesNotOwnTicket()
    {
        when(requester.getId()).thenReturn(REQUESTER_ID);
        when(requester.getRole()).thenReturn(Role.REQUESTER);

        User anotherRequester = mock(User.class);

        when(anotherRequester.getId()).thenReturn("another-requester-id");
        when(ticket.getRequester()).thenReturn(anotherRequester);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        InactivateTicketInput input = new InactivateTicketInput(
            requester,
            TICKET_ID,
            Status.RESOLVED
        );

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository, never()).save(ticket);
        verifyNoInteractions(strategyResolver);
        verifyNoInteractions(strategy);
    }

    @Test
    void should_ThrowResourceNotFound_When_TechnicianIsNotAssignedToTicket()
    {
        when(technician.getId()).thenReturn(TECHNICIAN_ID);
        when(technician.getRole()).thenReturn(Role.TECHNICIAN);
        when(ticket.getAssignee()).thenReturn(null);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        InactivateTicketInput input = new InactivateTicketInput(
            technician,
            TICKET_ID,
            Status.RESOLVED
        );

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository, never()).save(ticket);
        verifyNoInteractions(strategyResolver);
        verifyNoInteractions(strategy);
    }

    @Test
    void should_NotInactivateTicket_When_UserIsNotAuthorizedByStrategy()
    {
        when(requester.getId()).thenReturn(REQUESTER_ID);
        when(requester.getRole()).thenReturn(Role.REQUESTER);
        when(ticket.getRequester()).thenReturn(requester);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));
        when(strategyResolver.resolve(Status.RESOLVED)).thenReturn(strategy);

        doThrow(new UserCannotResolveTicket(REQUESTER_ID))
            .when(strategy)
            .ensureAuthorized(requester);

        InactivateTicketInput input = new InactivateTicketInput(
            requester,
            TICKET_ID,
            Status.RESOLVED
        );

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(UserCannotResolveTicket.class);

        verify(strategy).ensureAuthorized(requester);
        verify(strategy, never()).inactivate(ticket);
        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void should_NotSaveTicket_When_StrategyCannotBeResolved()
    {
        when(requester.getId()).thenReturn(REQUESTER_ID);
        when(requester.getRole()).thenReturn(Role.REQUESTER);
        when(ticket.getRequester()).thenReturn(requester);
        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        when(strategyResolver.resolve(Status.RESOLVED))
            .thenThrow(new IllegalArgumentException("No strategy defined"));

        InactivateTicketInput input = new InactivateTicketInput(
            requester,
            TICKET_ID,
            Status.RESOLVED
        );

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("No strategy defined");

        verify(ticketRepository, never()).save(ticket);
        verifyNoInteractions(strategy);
    }
}
