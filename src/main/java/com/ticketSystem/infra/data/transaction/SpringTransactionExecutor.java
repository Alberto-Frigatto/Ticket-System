package com.ticketSystem.infra.data.transaction;

import java.util.function.Supplier;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.ticketSystem.application.port.data.transaction.TransactionExecutor;

@Component
public final class SpringTransactionExecutor implements TransactionExecutor
{
    private final TransactionTemplate transactionTemplate;

    public SpringTransactionExecutor(TransactionTemplate transactionTemplate)
    {
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public <T> T execute(Supplier<T> operation)
    {
        return transactionTemplate.execute(
            status -> operation.get()
        );
    }
}
