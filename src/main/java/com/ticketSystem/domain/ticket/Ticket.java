package com.ticketSystem.domain.ticket;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
import com.ticketSystem.domain.ticket.exception.TicketCannotBeReopen;
import com.ticketSystem.domain.ticket.exception.TicketIsNotAssignedToAnyone;
import com.ticketSystem.domain.user.Role;
import com.ticketSystem.domain.user.User;

public final class Ticket
{
    private final String id;
    private final User requester;
    private final Category category;
    private final LocalDateTime createdAt;
    private final List<Comment> comments;

    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private User assignee;
    private LocalDateTime closedAt;

    protected Ticket(
        String id,
        String title,
        String description,
        Status status,
        Priority priority,
        User assignee,
        LocalDateTime closedAt,
        User requester,
        Category category,
        LocalDateTime createdAt,
        List<Comment> comments
    ) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
        this.status = Objects.requireNonNull(status);
        this.priority = Objects.requireNonNull(priority);
        this.assignee = assignee;
        this.closedAt = closedAt;
        this.requester = Objects.requireNonNull(requester);
        this.category = Objects.requireNonNull(category);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.comments = new ArrayList<>(Objects.requireNonNull(comments));

        this.checkInvariants();
    }

    private void checkInvariants()
    {
        if (this.status.isInactive() && this.closedAt == null)
            throw new ClosedTicketMustHaveClosedAt();

        if (!this.status.isInactive() && this.closedAt != null)
            throw new OpenTicketCannotHaveClosedAt();

        if ((this.status == Status.CLOSED || this.status == Status.RESOLVED) && this.assignee == null)
            throw new ClosedTicketMustHaveAssignee();

        if (this.closedAt != null && this.closedAt.isBefore(createdAt))
            throw new ClosedAtCannotBeBeforeCreatedAt();
    }

    public void assignTo(User assignee)
    {
        if (this.status.isInactive())
            throw new CannotAssignInactiveTicket();

        if (assignee.getRole() != Role.TECHNICIAN &&
            assignee.getRole() != Role.ADMIN)
            throw new AssigneeMustBeTechnicianOrAdmin(assignee.getId());

        this.assignee = Objects.requireNonNull(assignee);
    }

    public void unassign()
    {
        if (this.status.isInactive())
            throw new CannotUnassignInactiveTicket();

        if (this.assignee == null)
            throw new TicketIsNotAssignedToAnyone();

        this.assignee = null;
    }

    public void close(Clock clock)
    {
        this.ensureActive();

        if (this.assignee == null)
            throw new CannotCloseTicketWithoutAssignee();

        LocalDateTime now = LocalDateTime.now(clock);

        if (now.isBefore(this.createdAt))
            throw new ClosedAtCannotBeBeforeCreatedAt();

        this.status = Status.CLOSED;
        this.closedAt = now;
    }

    public void cancel(Clock clock)
    {
        this.ensureActive();

        LocalDateTime now = LocalDateTime.now(clock);

        if (now.isBefore(this.createdAt))
            throw new ClosedAtCannotBeBeforeCreatedAt();

        this.status = Status.CANCELED;
        this.closedAt = now;
    }

    public void resolve(Clock clock)
    {
        this.ensureActive();

        if (this.assignee == null)
            throw new CannotResolveTicketWithoutAssignee();

        LocalDateTime now = LocalDateTime.now(clock);

        if (now.isBefore(this.createdAt))
            throw new ClosedAtCannotBeBeforeCreatedAt();

        this.status = Status.RESOLVED;
        this.closedAt = now;
    }

    public void reopen()
    {
        if (!this.status.isReopenable())
            throw new TicketCannotBeReopen();

        this.status = Status.OPEN;
        this.closedAt = null;
    }

    public LocalDateTime getDeadline()
    {
        return this.createdAt.plus(this.priority.getDuration());
    }

    public void addComment(Comment comment)
    {
        this.ensureActive();

        this.comments.add(Objects.requireNonNull(comment));
    }

    private void ensureActive()
    {
        if (this.status.isInactive())
            throw new TicketAlreadyInactive();
    }

    public String getId()
    {
        return this.id;
    }

    public String getTitle()
    {
        return this.title;
    }

    public String getDescription()
    {
        return this.description;
    }

    public Status getStatus()
    {
        return this.status;
    }

    public Priority getPriority()
    {
        return this.priority;
    }

    public User getAssignee()
    {
        return this.assignee;
    }

    public LocalDateTime getClosedAt()
    {
        return this.closedAt;
    }

    public User getRequester()
    {
        return this.requester;
    }

    public Category getCategory()
    {
        return this.category;
    }

    public LocalDateTime getCreatedAt()
    {
        return this.createdAt;
    }

    public List<Comment> getComments()
    {
        return List.copyOf(this.comments);
    }
}
