package com.ticketSystem.domain.ticket;

public enum Status
{
    OPEN,
    RESOLVED,
    CLOSED,
    CANCELED;

    public boolean isInactive()
    {
        return this != OPEN;
    }

    public boolean isReopenable()
    {
        return this == CLOSED || this == CANCELED;
    }
}
