package com.ticketSystem.infra.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ticketSystem.application.port.data.user.UserRepository;
import com.ticketSystem.application.port.id.IdGenerator;
import com.ticketSystem.application.port.data.ticket.CommentRepository;
import com.ticketSystem.application.port.data.ticket.TicketRepository;
import com.ticketSystem.application.port.data.transaction.TransactionExecutor;
import com.ticketSystem.application.port.data.user.UserCredentialsRepository;
import com.ticketSystem.application.port.security.PasswordManager;
import com.ticketSystem.application.usecase.auth.login.LoginUseCase;
import com.ticketSystem.application.usecase.ticket.assign.AssignTechnicianUseCase;
import com.ticketSystem.application.usecase.ticket.comment.add.AddCommentUseCase;
import com.ticketSystem.application.usecase.ticket.create.CreateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.get.GetTicketUseCase;
import com.ticketSystem.application.usecase.ticket.inactivate.InactivateTicketUseCase;
import com.ticketSystem.application.usecase.ticket.inactivate.TicketInactivationStrategyResolver;
import com.ticketSystem.application.usecase.ticket.reopen.ReopenTicketUseCase;
import com.ticketSystem.application.usecase.user.create.CreateUserUseCase;

@Configuration
public class UseCaseConfig
{
    @Bean
    public CreateUserUseCase createUserUseCase(
        IdGenerator idGenerator,
        UserRepository userRepository,
        UserCredentialsRepository userCredentialsRepository,
        PasswordManager passwordManager,
        TransactionExecutor transactionExecutor
    ) {
        return new CreateUserUseCase(
            idGenerator,
            userRepository,
            userCredentialsRepository,
            passwordManager,
            transactionExecutor
        );
    }

    @Bean
    public LoginUseCase loginUseCase(
        UserRepository userRepository,
        UserCredentialsRepository userCredentialsRepository,
        PasswordManager passwordManager
    ) {
        return new LoginUseCase(
            userRepository,
            userCredentialsRepository,
            passwordManager
        );
    }

    @Bean
    public CreateTicketUseCase createTicketUseCase(
        IdGenerator idGenerator,
        TicketRepository ticketRepository,
        Clock clock
    ) {
        return new CreateTicketUseCase(
            idGenerator,
            ticketRepository,
            clock
        );
    }

    @Bean
    public GetTicketUseCase getTicketUseCase(
        TicketRepository ticketRepository
    ) {
        return new GetTicketUseCase(
            ticketRepository
        );
    }

    @Bean
    public AddCommentUseCase addCommentUseCase(
        TicketRepository ticketRepository,
        CommentRepository commentRepository,
        IdGenerator idGenerator,
        Clock clock
    ) {
        return new AddCommentUseCase(
            ticketRepository,
            commentRepository,
            idGenerator,
            clock
        );
    }

    @Bean
    public AssignTechnicianUseCase assignTechnicianUseCase(
        TicketRepository ticketRepository
    ) {
        return new AssignTechnicianUseCase(ticketRepository);
    }

    @Bean
    public InactivateTicketUseCase inactivateTicketUseCase(
        TicketRepository ticketRepository,
        TicketInactivationStrategyResolver ticketInactivationStrategyResolver
    ) {
        return new InactivateTicketUseCase(
            ticketRepository,
            ticketInactivationStrategyResolver
        );
    }

    @Bean
    public ReopenTicketUseCase reopenTicketUseCase(
        TicketRepository ticketRepository
    ) {
        return new ReopenTicketUseCase(ticketRepository);
    }
}
