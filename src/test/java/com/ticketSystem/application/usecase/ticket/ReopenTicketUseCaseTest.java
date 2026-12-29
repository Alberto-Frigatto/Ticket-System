package com.ticketSystem.application.usecase.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketInput;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketUseCase;
import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.ticket.TicketBuilder;
import com.ticketSystem.domain.ticket.exception.TicketCannotBeReopen;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;
import com.ticketSystem.shared.exception.ResourceNotFound;

class ReopenTicketUseCaseTest
{
    static final String TICKET_ID = "ticket-123";
    static final LocalDateTime CLOSED_AT = LocalDateTime.parse("2026-09-17T21:00:00");

    @Mock TicketRepository ticketRepository;

    ReopenTicketUseCase useCase;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
        useCase = new ReopenTicketUseCase(ticketRepository);
    }

    User buildRequester(String id)
    {
        return UserBuilder.of()
            .id(id)
            .name("John Doe")
            .email("john.doe@example.com")
            .role(Role.REQUESTER)
            .department(Department.IT)
            .build();
    }

    Ticket buildTicket(User requester, Status status)
    {
        return TicketBuilder.of()
            .id(TICKET_ID)
            .title("Computer does not start")
            .description("The computer does not turn on.")
            .priority(Priority.HIGH)
            .category(Category.HARDWARE)
            .requester(requester)
            .assignee(buildTechnician())
            .status(status)
            .closedAt(CLOSED_AT)
            .createdAt(CLOSED_AT.minusDays(1))
            .comments(List.of())
            .build();
    }

    User buildTechnician()
    {
        return UserBuilder.of()
            .id("technician-123")
            .name("Jane Smith")
            .email("jane.smith@example.com")
            .role(Role.TECHNICIAN)
            .department(Department.IT)
            .build();
    }

    @Test
    void should_ReopenAndSaveTicket_When_RequesterOwnsTicket()
    {
        User requester = buildRequester("requester-123");
        Ticket ticket = buildTicket(requester, Status.CLOSED);
        ReopenTicketInput input = new ReopenTicketInput(TICKET_ID, requester);

        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        Ticket result = useCase.execute(input);

        assertThat(result).isSameAs(ticket);
        assertThat(result.getStatus()).isEqualTo(Status.OPEN);
        assertThat(result.getClosedAt()).isNull();
        verify(ticketRepository).findById(TICKET_ID);
        verify(ticketRepository).save(ticket);
    }

    @Test
    void should_ThrowResourceNotFound_When_TicketDoesNotExist()
    {
        User requester = buildRequester("requester-123");
        ReopenTicketInput input = new ReopenTicketInput(TICKET_ID, requester);

        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        verify(ticketRepository).findById(TICKET_ID);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void should_ThrowResourceNotFound_When_RequesterDoesNotOwnTicket()
    {
        User requester = buildRequester("requester-123");
        Ticket ticket = buildTicket(buildRequester("another-requester"), Status.CLOSED);
        ReopenTicketInput input = new ReopenTicketInput(TICKET_ID, requester);

        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(ResourceNotFound.class);

        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(ticket.getClosedAt()).isEqualTo(CLOSED_AT);
        verify(ticketRepository, never()).save(ticket);
    }

    @Test
    void should_NotSaveTicket_When_TicketIsNotReopenable()
    {
        User requester = buildRequester("requester-123");
        Ticket ticket = buildTicket(requester, Status.RESOLVED);
        ReopenTicketInput input = new ReopenTicketInput(TICKET_ID, requester);

        when(ticketRepository.findById(TICKET_ID)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> useCase.execute(input))
            .isInstanceOf(TicketCannotBeReopen.class);

        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        verify(ticketRepository, never()).save(ticket);
    }
}
