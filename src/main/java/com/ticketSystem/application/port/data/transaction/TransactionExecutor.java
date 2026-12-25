package com.ticketSystem.application.port.data.transaction;

import java.util.function.Supplier;

public interface TransactionExecutor
{
    <T> T execute(Supplier<T> operation);
}
