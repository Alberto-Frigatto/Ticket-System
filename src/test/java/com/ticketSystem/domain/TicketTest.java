package com.ticketSystem.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ticketSystem.domain.ticket.Category;
import com.ticketSystem.domain.ticket.Comment;
import com.ticketSystem.domain.ticket.Priority;
import com.ticketSystem.domain.ticket.Status;
import com.ticketSystem.domain.ticket.Ticket;
import com.ticketSystem.domain.ticket.TicketBuilder;
import com.ticketSystem.domain.ticket.exception.AssigneeMustBeTechnicianOrAdmin;
import com.ticketSystem.domain.ticket.exception.CannotAssignInactiveTicket;
import com.ticketSystem.domain.ticket.exception.CannotCloseTicketWithoutAssignee;
import com.ticketSystem.domain.ticket.exception.CannotResolveTicketWithoutAssignee;
import com.ticketSystem.domain.ticket.exception.CannotUnassignInactiveTicket;
import com.ticketSystem.domain.ticket.exception.ClosedAtCannotBeBeforeCreatedAt;
import com.ticketSystem.domain.ticket.exception.ClosedTicketMustHaveAssignee;
import com.ticketSystem.domain.ticket.exception.ClosedTicketMustHaveClosedAt;
import com.ticketSystem.domain.ticket.exception.OpenTicketCannotHaveClosedAt;
import com.ticketSystem.domain.ticket.exception.TicketAlreadyInactive;
import com.ticketSystem.domain.ticket.exception.TicketIsNotAssignedToAnyone;
import com.ticketSystem.domain.user.Department;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;
import com.ticketSystem.domain.user.UserBuilder;

class TicketTest
{
    User createRequester()
    {
        return UserBuilder.of()
            .id("user-123")
            .name("John Doe")
            .email("john.doe@example.com")
            .role(Role.REQUESTER)
            .department(Department.IT)
            .build();
    }

    User createTechnician()
    {
        return UserBuilder.of()
            .id("user-123")
            .name("John Doe")
            .email("john.doe@example.com")
            .role(Role.TECHNICIAN)
            .department(Department.IT)
            .build();
    }

    Ticket createTicket(
        User requester,
        User assignee,
        Status status,
        LocalDateTime closedAt,
        LocalDateTime createdAt
    ) {
        return TicketBuilder.of()
            .id("123")
            .title("Computer does not start")
            .description("The computer does not turn on.")
            .status(status)
            .priority(Priority.HIGH)
            .assignee(assignee)
            .closedAt(closedAt)
            .requester(requester)
            .category(Category.HARDWARE)
            .createdAt(createdAt)
            .comments(List.of())
            .build();
    }

    Ticket createClosedTicket()
    {
        return createTicket(
            createRequester(),
            createRequester(),
            Status.CLOSED,
            CREATED_AT.plusHours(1),
            CREATED_AT
        );
    }

    final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 8, 24, 10, 0);

    final Clock CLOCK = Clock.fixed(
        CREATED_AT.plusHours(1).toInstant(ZoneOffset.UTC),
        ZoneOffset.UTC
    );

    @Test
    void should_CreateTicket_When_ValidDataIsProvided()
    {
        User requester = createRequester();
        User assignee = createRequester();

        Ticket ticket = createTicket(
            requester,
            assignee,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThat(ticket).isNotNull();
        assertThat(ticket.getId()).isEqualTo("123");
        assertThat(ticket.getTitle()).isEqualTo("Computer does not start");
        assertThat(ticket.getDescription()).isEqualTo("The computer does not turn on.");
        assertThat(ticket.getStatus()).isEqualTo(Status.OPEN);
        assertThat(ticket.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(ticket.getAssignee()).isEqualTo(assignee);
        assertThat(ticket.getClosedAt()).isNull();
        assertThat(ticket.getRequester()).isEqualTo(requester);
        assertThat(ticket.getCategory()).isEqualTo(Category.HARDWARE);
        assertThat(ticket.getCreatedAt()).isEqualTo(CREATED_AT);
    }

    @Test
    void should_Throw_When_IdIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id(null)
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_TitleIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title(null)
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_DescriptionIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description(null)
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_StatusIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(null)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_PriorityIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(null)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_RequesterIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(null)
                .category(Category.HARDWARE)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_CategoryIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(null)
                .createdAt(CREATED_AT)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_CreatedAtIsNull()
    {
        assertThatThrownBy(() ->
            TicketBuilder.of()
                .id("123")
                .title("Computer does not start")
                .description("The computer does not turn on.")
                .status(Status.OPEN)
                .priority(Priority.HIGH)
                .requester(createRequester())
                .category(Category.HARDWARE)
                .createdAt(null)
                .build()
        ).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_ClosedTicketHasNoClosedAt()
    {
        assertThatThrownBy(() ->
            createTicket(
                createRequester(),
                createRequester(),
                Status.CLOSED,
                null,
                CREATED_AT
            )
        ).isInstanceOf(ClosedTicketMustHaveClosedAt.class);
    }

    @Test
    void should_Throw_When_OpenTicketHasClosedAt()
    {
        assertThatThrownBy(() ->
            createTicket(
                createRequester(),
                createRequester(),
                Status.OPEN,
                CREATED_AT.plusHours(1),
                CREATED_AT
            )
        ).isInstanceOf(OpenTicketCannotHaveClosedAt.class);
    }

    @Test
    void should_Throw_When_ClosedTicketHasNoAssignee()
    {
        assertThatThrownBy(() ->
            createTicket(
                createRequester(),
                null,
                Status.CLOSED,
                CREATED_AT.plusHours(1),
                CREATED_AT
            )
        ).isInstanceOf(ClosedTicketMustHaveAssignee.class);
    }

    @Test
    void should_Throw_When_ClosedAtIsBeforeCreatedAt()
    {
        assertThatThrownBy(() ->
            createTicket(
                createRequester(),
                createRequester(),
                Status.CLOSED,
                CREATED_AT.minusHours(1),
                CREATED_AT
            )
        ).isInstanceOf(ClosedAtCannotBeBeforeCreatedAt.class);
    }

    @Test
    void should_AssignTicket_When_TicketIsOpen()
    {
        User requester = createRequester();
        User assignee = createTechnician();

        Ticket ticket = createTicket(
            requester,
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.assignTo(assignee);

        assertThat(ticket.getAssignee()).isEqualTo(assignee);
    }

    @Test
    void should_Throw_When_AssigningNullUser()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.assignTo(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_Throw_When_AssigningInactiveTicket()
    {
        Ticket ticket = createClosedTicket();

        assertThatThrownBy(() -> ticket.assignTo(createRequester()))
            .isInstanceOf(CannotAssignInactiveTicket.class);
    }

    @Test
    void should_Throw_When_AssigningRequesterUser()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.assignTo(createRequester()))
            .isInstanceOf(AssigneeMustBeTechnicianOrAdmin.class);
    }

    @Test
    void should_UnassignTicket_When_TicketIsAssigned()
    {
        User assignee = createRequester();

        Ticket ticket = createTicket(
            createRequester(),
            assignee,
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.unassign();

        assertThat(ticket.getAssignee()).isNull();
    }

    @Test
    void should_Throw_When_UnassigningUnassignedTicket()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(ticket::unassign)
            .isInstanceOf(TicketIsNotAssignedToAnyone.class);
    }

    @Test
    void should_Throw_When_UnassigningClosedTicket()
    {
        Ticket ticket = createClosedTicket();

        assertThatThrownBy(ticket::unassign)
            .isInstanceOf(CannotUnassignInactiveTicket.class);
    }

    @Test
    void should_CloseTicket_When_TicketIsAssigned()
    {
        Ticket ticket = createTicket(
            createRequester(),
            createRequester(),
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.close(CLOCK);

        assertThat(ticket.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(ticket.getClosedAt()).isEqualTo(CREATED_AT.plusHours(1));
    }

    @Test
    void should_Throw_When_ClosingUnassignedTicket()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.close(CLOCK))
            .isInstanceOf(CannotCloseTicketWithoutAssignee.class);
    }

    @Test
    void should_Throw_When_ClosingAlreadyClosedTicket()
    {
        Ticket ticket = createClosedTicket();

        assertThatThrownBy(() -> ticket.close(CLOCK))
            .isInstanceOf(TicketAlreadyInactive.class);
    }

    @Test
    void should_Throw_When_ClosingWithClockBeforeCreation()
    {
        Clock clock = Clock.fixed(
            CREATED_AT.minusHours(1).toInstant(ZoneOffset.UTC),
            ZoneOffset.UTC
        );

        Ticket ticket = createTicket(
            createRequester(),
            createRequester(),
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.close(clock))
            .isInstanceOf(ClosedAtCannotBeBeforeCreatedAt.class);
    }

    @Test
    void should_ReturnDeadline_BasedOnPriorityAndCreationDate()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThat(ticket.getDeadline())
            .isEqualTo(CREATED_AT.plus(ticket.getPriority().getDuration()));
    }

    @Test
    void should_addComment_When_ValidCommentIsProvided()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        Comment comment = new Comment(
            "123",
            createRequester(),
            "This is a comment.",
            LocalDateTime.now(CLOCK)
        );

        ticket.addComment(comment);

        assertThat(ticket.getComments()).containsExactly(comment);
    }

    @Test
    void should_CancelTicket_When_TicketIsOpen()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.cancel(CLOCK);

        assertThat(ticket.getStatus()).isEqualTo(Status.CANCELED);
        assertThat(ticket.getClosedAt()).isEqualTo(CREATED_AT.plusHours(1));
    }

    @Test
    void should_Throw_When_CancelingAlreadyCanceledTicket()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.cancel(CLOCK);

        assertThatThrownBy(() -> ticket.cancel(CLOCK))
            .isInstanceOf(TicketAlreadyInactive.class);
    }

    @Test
    void should_Throw_When_CancelingWithClockBeforeCreation()
    {
        Clock clock = Clock.fixed(
            CREATED_AT.minusHours(1).toInstant(ZoneOffset.UTC),
            ZoneOffset.UTC
        );

        Ticket ticket = createTicket(
            createRequester(),
            createRequester(),
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.cancel(clock))
            .isInstanceOf(ClosedAtCannotBeBeforeCreatedAt.class);
    }

    @Test
    void should_ResolveTicket_When_TicketIsAssigned()
    {
        Ticket ticket = createTicket(
            createRequester(),
            createRequester(),
            Status.OPEN,
            null,
            CREATED_AT
        );

        ticket.resolve(CLOCK);

        assertThat(ticket.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(ticket.getClosedAt()).isEqualTo(CREATED_AT.plusHours(1));
    }

    @Test
    void should_Throw_When_ResolvingUnassignedTicket()
    {
        Ticket ticket = createTicket(
            createRequester(),
            null,
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.resolve(CLOCK))
            .isInstanceOf(CannotResolveTicketWithoutAssignee.class);
    }

    @Test
    void should_Throw_When_ResolvingAlreadyClosedTicket()
    {
        Ticket ticket = createClosedTicket();

        assertThatThrownBy(() -> ticket.resolve(CLOCK))
            .isInstanceOf(TicketAlreadyInactive.class);
    }

    @Test
    void should_Throw_When_ResolvingWithClockBeforeCreation()
    {
        Clock clock = Clock.fixed(
            CREATED_AT.minusHours(1).toInstant(ZoneOffset.UTC),
            ZoneOffset.UTC
        );

        Ticket ticket = createTicket(
            createRequester(),
            createRequester(),
            Status.OPEN,
            null,
            CREATED_AT
        );

        assertThatThrownBy(() -> ticket.resolve(clock))
            .isInstanceOf(ClosedAtCannotBeBeforeCreatedAt.class);
    }
}
